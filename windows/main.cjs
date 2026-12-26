'use strict';
const {app,BrowserWindow,Menu,protocol,session,ipcMain,safeStorage,dialog}=require('electron');
const fs=require('node:fs'),fsp=fs.promises,path=require('node:path');
const {validKey,callRouter,callNews,safeFilename}=require('./security.cjs');
const SCHEME='journal', HOST='local', HOME=SCHEME+'://'+HOST+'/index.html';
const root=path.resolve(__dirname,'assets');
const csp="default-src 'none'; script-src 'self' 'wasm-unsafe-eval' 'sha256-CG6yZzvp3EndIXtEDz3AxHjGxlPsock8hILarwE4hDo=' 'sha256-s6WBd5rLteIIjkwVpUIwQiICXCRroUMMHf4nUb0SQIY=' 'sha256-+BNvWynTKDijVq5XVIeshXsHNrRM2FNod86xltfZuuQ=' ; style-src 'self' 'unsafe-inline'; img-src 'self' data: blob:; connect-src 'self' data: blob:; worker-src 'self' blob:; font-src 'self'; manifest-src 'self'; object-src 'none'; frame-src 'none'; base-uri 'none'; form-action 'none'";
const mime={'.html':'text/html; charset=utf-8','.js':'application/javascript; charset=utf-8','.png':'image/png','.svg':'image/svg+xml','.webmanifest':'application/manifest+json','.wasm':'application/wasm','.gz':'application/gzip','.txt':'text/plain; charset=utf-8','.md':'text/plain; charset=utf-8'};
protocol.registerSchemesAsPrivileged([{scheme:SCHEME,privileges:{standard:true,secure:true,supportFetchAPI:true,corsEnabled:true,allowServiceWorkers:false,codeCache:true}}]);
app.setName('Trade Journey');
app.setPath('userData',path.join(app.getPath('appData'),'Trade Journal Community'));
let win=null,savePending=false,requestPending=false,newsPending=false;
const userDir=()=>app.getPath('userData'),keyFile=()=>path.join(userDir(),'openrouter-key.enc');
function encryptedAvailable(){return safeStorage.isEncryptionAvailable()&&(process.platform!=='linux'||safeStorage.getSelectedStorageBackend()!=='basic_text')}
function getKey(){try{if(!encryptedAvailable())return '';let bytes=fs.readFileSync(keyFile());if(bytes.length>8192)return '';let key=safeStorage.decryptString(bytes);return validKey(key)?key:''}catch{return ''}}
function storeKey(key){try{if(!validKey(key)||!encryptedAvailable())return false;fs.mkdirSync(userDir(),{recursive:true});let tmp=keyFile()+'.tmp';fs.writeFileSync(tmp,safeStorage.encryptString(key),{mode:0o600});fs.renameSync(tmp,keyFile());return true}catch{return false}}
function removeKey(){try{fs.rmSync(keyFile(),{force:true});fs.rmSync(keyFile()+'.tmp',{force:true});return true}catch{return false}}
function trusted(e){return !!win&&!win.isDestroyed()&&e.sender===win.webContents&&e.senderFrame===win.webContents.mainFrame&&e.senderFrame.url===HOME}
function sync(name,fn){ipcMain.on(name,(e,...args)=>{try{e.returnValue=trusted(e)?fn(...args):false}catch{e.returnValue=false}})}
sync('journal:key-present',()=>!!getKey());sync('journal:key-store',storeKey);sync('journal:key-remove',removeKey);
ipcMain.handle('journal:review',async(e,id,body)=>{
 if(!trusted(e)||requestPending||typeof id!=='string'||!/^\d{1,12}$/.test(id))return{status:400,body:''};
 requestPending=true;try{return await callRouter(body,getKey())}finally{requestPending=false}
});
ipcMain.handle('journal:news',async(e,id,index)=>{if(!trusted(e)||newsPending||typeof id!=='string'||!/^\d{1,12}$/.test(id))return {status:400,body:''};newsPending=true;try{return await callNews(index)}finally{newsPending=false}});
async function saveWithDialog(e,bytes,fileName,filter){
 if(!trusted(e)||savePending)return false;savePending=true;
 try{const result=await dialog.showSaveDialog(win,{title:'Save Trade Journey file',defaultPath:fileName,filters:[filter]});if(result.canceled||!result.filePath)return false;await fsp.writeFile(result.filePath,bytes);return true}
 catch{dialog.showErrorBox('Could not save','Check the selected folder and available storage.');return false}finally{savePending=false}
}
ipcMain.handle('journal:backup',(e,json,name)=>{
 if(!trusted(e)||typeof json!=='string'||json.length>90000000)return false;
 try{const obj=JSON.parse(json);if(!obj||obj.version!==1||!Array.isArray(obj.trades)||!Array.isArray(obj.rules)||!obj.notes)return false}catch{return false}
 return saveWithDialog(e,Buffer.from(json,'utf8'),safeFilename(name,'trade-journal-backup.json','json'),{name:'Journal backup',extensions:['json']})
});
ipcMain.handle('journal:export',(e,base64,name,type)=>{
 if(!trusted(e)||typeof base64!=='string'||base64.length>90000000||!/^([A-Za-z0-9+/]*={0,2})$/.test(base64))return false;
 const ext={'application/zip':'zip','text/csv':'csv','text/html':'html'}[type];if(!ext)return false;
 return saveWithDialog(e,Buffer.from(base64,'base64'),safeFilename(name,'trade-journal-export.'+ext,ext),{name:'Trade export',extensions:[ext]})
});
function sameApp(url){try{const u=new URL(url);return u.protocol===SCHEME+':'&&u.hostname===HOST&&u.port===''&&!u.username&&!u.password}catch{return false}}
function installProtocol(){
 protocol.handle(SCHEME,async req=>{
  try{const u=new URL(req.url);if(!sameApp(req.url)||req.method!=='GET')return new Response('Forbidden',{status:403});
   const slug=decodeURIComponent(u.pathname);if(slug.includes('\\')||slug.includes('\0'))return new Response('Forbidden',{status:403});
   const p=path.resolve(root,'.'+(slug==='/'?'/index.html':slug));if(!p.startsWith(root+path.sep)||!Object.hasOwn(mime,path.extname(p)))return new Response('Not found',{status:404});
   const bytes=await fsp.readFile(p);return new Response(bytes,{headers:{'Content-Type':mime[path.extname(p)],'Content-Security-Policy':csp,'X-Content-Type-Options':'nosniff','Cache-Control':'no-store','Cross-Origin-Resource-Policy':'same-origin'}});
  }catch{return new Response('Not found',{status:404})}
 });
 const ses=session.defaultSession;
 ses.setPermissionRequestHandler((_wc,_perm,cb)=>cb(false));ses.setPermissionCheckHandler(()=>false);
 ses.webRequest.onBeforeRequest((details,cb)=>{const u=details.url;cb({cancel:!(sameApp(u)||u.startsWith('data:')||u.startsWith('blob:'+SCHEME+'://'+HOST+'/'))})});
 ses.on('will-download',(event,item)=>{event.preventDefault();}); // Native save dialogs only.
}
function createWindow(){
 win=new BrowserWindow({width:1180,height:850,minWidth:480,minHeight:420,show:false,autoHideMenuBar:true,backgroundColor:'#f6f6f6',title:'Trade Journey',icon:path.join(root,'icons','journal-512.png'),webPreferences:{preload:path.join(__dirname,'preload.cjs'),contextIsolation:true,sandbox:true,nodeIntegration:false,webSecurity:true,allowRunningInsecureContent:false,webviewTag:false,devTools:false,spellcheck:false}});
 win.webContents.setWindowOpenHandler(()=>({action:'deny'}));
 win.webContents.on('will-navigate',(e,url)=>{if(url!==HOME)e.preventDefault()});win.webContents.on('will-frame-navigate',(e,details)=>{if(details.url!==HOME)e.preventDefault()});
 win.webContents.on('will-attach-webview',e=>e.preventDefault());
 win.once('ready-to-show',()=>{win.maximize();win.show()});win.on('closed',()=>{win=null});
 win.loadURL(HOME).catch(()=>dialog.showErrorBox('Trade Journey','Unable to open the local application.'));
}
if(!app.requestSingleInstanceLock()){app.quit()}else{
 app.on('second-instance',()=>{if(win){if(win.isMinimized())win.restore();win.focus()}});
 app.whenReady().then(()=>{Menu.setApplicationMenu(null);installProtocol();createWindow()});
 app.on('window-all-closed',()=>app.quit());
}
