package org.tradejournal.community;

import java.util.Arrays;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONObject;

/** Strict local request boundary. The model never receives a callable bridge. */
final class RouterRequestValidator {
 private static boolean keys(JSONObject o,String... allowed) {
  if(o==null)return false;
  Iterator<String> it=o.keys();while(it.hasNext())if(!Arrays.asList(allowed).contains(it.next()))return false;
  return true;
 }
 private static boolean exact(JSONObject o,String... expected){return o!=null&&o.length()==expected.length&&keys(o,expected);}
 private static boolean number(Object v,double lo,double hi,boolean integer) {
  if(!(v instanceof Number))return false;
  double n=((Number)v).doubleValue();return !Double.isNaN(n)&&!Double.isInfinite(n)&&n>=lo&&n<=hi&&(!integer||n==Math.floor(n));
 }
 private static boolean content(Object v) {
  if(v instanceof String)return ((String)v).length()<=2400000;
  if(!(v instanceof JSONArray))return false;
  JSONArray a=(JSONArray)v;if(a.length()<1||a.length()>5)return false;
  for(int i=0;i<a.length();i++){
   JSONObject part=a.optJSONObject(i);if(part==null)return false;
   if("text".equals(part.optString("type"))&&exact(part,"type","text")&&part.opt("text") instanceof String)continue;
   JSONObject image=part.optJSONObject("image_url");
   if("image_url".equals(part.optString("type"))&&exact(part,"type","image_url")&&exact(image,"url")&&image.opt("url") instanceof String&&((String)image.opt("url")).matches("^data:image/(?:png|jpeg|webp);base64,[A-Za-z0-9+/=]+$"))continue;
   return false;
  }
  return true;
 }
 static boolean valid(String body) {
  if(body==null||body.length()>2500000)return false;
  try{
   JSONObject v=new JSONObject(body);
   if(!keys(v,"model","messages","temperature","max_tokens","stream","provider","response_format","reasoning")||!"openrouter/free".equals(v.optString("model"))||!Boolean.FALSE.equals(v.opt("stream"))||!number(v.opt("max_tokens"),100,3000,true)||!number(v.opt("temperature"),0,1,false))return false;
   JSONObject provider=v.optJSONObject("provider"),price=provider==null?null:provider.optJSONObject("max_price");
   if(!exact(provider,"max_price")||!exact(price,"prompt","completion")||!number(price.opt("prompt"),0,0,false)||!number(price.opt("completion"),0,0,false))return false;
   JSONArray messages=v.optJSONArray("messages");if(messages==null||messages.length()<2||messages.length()>16)return false;
   for(int i=0;i<messages.length();i++){
    JSONObject m=messages.optJSONObject(i);
    if(!exact(m,"role","content")||!content(m.opt("content")))return false;
    String role=m.optString("role");if(i==0?!"system".equals(role):!("user".equals(role)||"assistant".equals(role)))return false;
   }
   if(v.has("response_format")){JSONObject f=v.optJSONObject("response_format");if(!exact(f,"type")||!"json_object".equals(f.optString("type")))return false;}
   if(v.has("reasoning")){JSONObject r=v.optJSONObject("reasoning");if(!exact(r,"enabled")||!Boolean.FALSE.equals(r.opt("enabled")))return false;}
   return true;
  }catch(Exception e){return false;}
 }
}
