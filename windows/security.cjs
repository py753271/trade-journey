'use strict';
const https=require('node:https');
const ROUTER='https://openrouter.ai/api/v1/chat/completions';
const isObject=v=>!!v&&typeof v==='object'&&!Array.isArray(v);
const keysAre=(obj,list)=>isObject(obj)&&Object.keys(obj).every(k=>list.includes(k));
function validKey(s){return typeof s==='string'&&s.length>=20&&s.length<=512&&!/\s/.test(s)}
function validContent(content){
 if(typeof content==='string')return content.length<=2400000;
 return Array.isArray(content)&&content.length>=1&&content.length<=5&&content.every(c=>(
  keysAre(c,['type','text'])&&c.type==='text'&&typeof c.text==='string'
 )||(
  keysAre(c,['type','image_url'])&&c.type==='image_url'&&keysAre(c.image_url,['url'])&&typeof c.image_url.url==='string'&&/^data:image\/(?:png|jpeg|webp);base64,[A-Za-z0-9+/=]+$/.test(c.image_url.url)
 ))
}
function validateRequest(body){
 if(typeof body!=='string'||body.length>2500000)throw Error('Invalid request');
 const v=JSON.parse(body);
 if(!keysAre(v,['model','messages','temperature','max_tokens','stream','provider','response_format','reasoning'])||v.model!=='openrouter/free'||v.stream!==false||!Number.isInteger(v.max_tokens)||v.max_tokens<100||v.max_tokens>3000||typeof v.temperature!=='number'||v.temperature<0||v.temperature>1)throw Error('Invalid free request');
 if(!keysAre(v.provider,['max_price'])||!keysAre(v.provider.max_price,['prompt','completion'])||v.provider.max_price.prompt!==0||v.provider.max_price.completion!==0)throw Error('No zero-cost limit');
 if(!Array.isArray(v.messages)||v.messages.length<2||v.messages.length>16||v.messages[0]?.role!=='system'||v.messages.slice(1).some(m=>m?.role==='system')||!v.messages.every(m=>keysAre(m,['role','content'])&&['system','user','assistant'].includes(m.role)&&validContent(m.content)))throw Error('Invalid messages');
 if(v.response_format!==undefined&&(!keysAre(v.response_format,['type'])||v.response_format.type!=='json_object'))throw Error('Invalid format');
 if(v.reasoning!==undefined&&(!keysAre(v.reasoning,['enabled'])||v.reasoning.enabled!==false))throw Error('Invalid reasoning setting');return v;
}
function callRouter(body,token,{request=https.request}={}){
 let fast=false;try{fast=validateRequest(body).reasoning?.enabled===false;if(!validKey(token))return Promise.resolve({status:400,body:''})}catch{return Promise.resolve({status:400,body:''})}
 return new Promise(resolve=>{
  let settled=false,deadline;const finish=(status,body='')=>{if(settled)return;settled=true;clearTimeout(deadline);resolve({status,body})};
  try{
   const r=request(ROUTER,{method:'POST',headers:{'Content-Type':'application/json','Accept':'application/json','Authorization':'Bearer '+token,'Content-Length':Buffer.byteLength(body)},timeout:fast?32000:75000},res=>{
    if(res.statusCode!==200){res.resume();finish(res.statusCode||503);return}
    let size=0;const chunks=[];
    res.on('data',chunk=>{size+=chunk.length;if(size>2000000){res.destroy();r.destroy();finish(503)}else chunks.push(chunk)});
    res.on('end',()=>finish(200,Buffer.concat(chunks).toString('utf8')));
    res.on('error',()=>finish(503));
   });
   deadline=setTimeout(()=>{r.destroy();finish(408)},fast?38000:90000);
   r.on('timeout',()=>{r.destroy();finish(408)});r.on('error',()=>finish(503));r.end(body);
  }catch{finish(503)}
 });
}
const NEWS=Object.freeze({US30:'https://www.federalreserve.gov/feeds/press_monetary.xml',NAS100:'https://www.federalreserve.gov/feeds/press_monetary.xml',US500:'https://www.federalreserve.gov/feeds/press_monetary.xml',GER40:'https://www.ecb.europa.eu/rss/press.html',UK100:'https://www.bankofengland.co.uk/rss/news'});
function callNews(index,{request=https.request}={}){if(typeof index!=='string'||!Object.hasOwn(NEWS,index))return Promise.resolve({status:400,body:''});return new Promise(resolve=>{let done=false,deadline;const finish=(status,body='')=>{if(done)return;done=true;clearTimeout(deadline);resolve({status,body})};try{const r=request(NEWS[index],{method:'GET',headers:{Accept:'application/rss+xml, application/xml, text/xml'},timeout:12000},res=>{if(res.statusCode!==200){res.resume();finish(res.statusCode||503);return}let size=0;const chunks=[];res.on('data',chunk=>{size+=chunk.length;if(size>160000){res.destroy();r.destroy();finish(503)}else chunks.push(chunk)});res.on('end',()=>finish(200,Buffer.concat(chunks).toString('utf8')));res.on('error',()=>finish(503))});deadline=setTimeout(()=>{r.destroy();finish(503)},15000);r.on('timeout',()=>{r.destroy();finish(503)});r.on('error',()=>finish(503));r.end()}catch{finish(503)}});}
function safeFilename(name,fallback,extension){let s=typeof name==='string'&&name.length<=128?name.replace(/[^A-Za-z0-9._-]/g,'_'):fallback;if(!s.toLowerCase().endsWith('.'+extension)||s.startsWith('.'))s=fallback;return s}
module.exports={ROUTER,validKey,validateRequest,callRouter,callNews,safeFilename};
