package org.tradejournal.community;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.View;
import android.webkit.*;
import android.widget.Toast;
import org.json.JSONObject;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.Map;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {
 private static final String HOST="appassets.androidplatform.net", HOME="https://"+HOST+"/assets/index.html";
 private final AtomicBoolean requestPending=new AtomicBoolean(false),newsPending=new AtomicBoolean(false);
 private static final String ROUTER="https://openrouter.ai/api/v1/chat/completions";
 private static final String CSP="default-src 'none'; script-src 'self' 'wasm-unsafe-eval' 'sha256-CG6yZzvp3EndIXtEDz3AxHjGxlPsock8hILarwE4hDo=' 'sha256-s6WBd5rLteIIjkwVpUIwQiICXCRroUMMHf4nUb0SQIY=' 'sha256-+BNvWynTKDijVq5XVIeshXsHNrRM2FNod86xltfZuuQ=' ; style-src 'self' 'unsafe-inline'; img-src 'self' data: blob:; connect-src 'self' data: blob:; worker-src 'self' blob:; font-src 'self'; manifest-src 'self'; object-src 'none'; frame-src 'none'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'";
 private static final int PICK=410,SAVE=411;
 private WebView web;private ValueCallback<Uri[]> picker;private byte[] pendingExport;
 private final Handler main=new Handler(Looper.getMainLooper());private final ExecutorService network=Executors.newSingleThreadExecutor();
 @Override public void onCreate(Bundle saved){
  super.onCreate(saved);getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  getWindow().setStatusBarColor(0xffffffff);getWindow().setNavigationBarColor(0xffffffff);
  if(Build.VERSION.SDK_INT>=23){int flags=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;if(Build.VERSION.SDK_INT>=26)flags|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;getWindow().getDecorView().setSystemUiVisibility(flags);}
  web=new WebView(this);web.setBackgroundColor(0xffffffff);
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);
  s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setDefaultTextEncodingName("UTF-8");s.setMediaPlaybackRequiresUserGesture(true);if(Build.VERSION.SDK_INT>=26)s.setSafeBrowsingEnabled(true);
  WebView.setWebContentsDebuggingEnabled(false);web.addJavascriptInterface(new LocalBridge(),"AndroidJournal");
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !r.isForMainFrame()||!HOME.equals(r.getUrl().toString());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,String u){return !HOME.equals(u);}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();if("data".equals(u.getScheme())||"blob".equals(u.getScheme()))return null;return local(u)&&"GET".equals(r.getMethod())?asset(u):blocked();}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,String s){Uri u=Uri.parse(s);if("data".equals(u.getScheme())||"blob".equals(u.getScheme()))return null;return local(u)?asset(u):blocked();}
   @Override public void onReceivedSslError(WebView v,SslErrorHandler h,android.net.http.SslError e){h.cancel();}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){
    if(picker!=null)picker.onReceiveValue(null);picker=cb;
    try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);String[] accept=params.getAcceptTypes();String type=accept!=null&&accept.length>0&&accept[0].startsWith("image/")?"image/*":"*/*";i.setType(type);
     i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivityForResult(i,PICK);return true;
    }catch(Exception e){picker=null;cb.onReceiveValue(null);return false;}
   }
  });
  setContentView(web);web.loadUrl(HOME);
 }
 private boolean local(Uri u){return u!=null&&"https".equals(u.getScheme())&&HOST.equals(u.getHost())&&(u.getPort()==-1||u.getPort()==443)&&u.getUserInfo()==null&&u.getPath()!=null&&u.getPath().startsWith("/assets/")&&!u.getPath().contains("..")&&!u.getPath().contains("\\")&&u.getPath().indexOf(0)<0;}
 private WebResourceResponse blocked(){return new WebResourceResponse("text/plain","UTF-8",403,"Blocked",new HashMap<>(),new ByteArrayInputStream(new byte[0]));}
 private String mime(String p){
  if(p.endsWith(".html"))return "text/html";if(p.endsWith(".js"))return "application/javascript";if(p.endsWith(".css"))return "text/css";if(p.endsWith(".wasm"))return "application/wasm";if(p.endsWith(".gz"))return "application/gzip";
  if(p.endsWith(".png"))return "image/png";if(p.endsWith(".svg"))return "image/svg+xml";if(p.endsWith(".json")||p.endsWith(".webmanifest"))return "application/json";return "application/octet-stream";
 }
 private WebResourceResponse asset(Uri u){try{String path=u.getPath().substring("/assets/".length());InputStream in=getAssets().open(path);Map<String,String> headers=new HashMap<>();headers.put("Cache-Control","no-store");headers.put("X-Content-Type-Options","nosniff");headers.put("Content-Security-Policy",CSP);headers.put("Cross-Origin-Resource-Policy","same-origin");return new WebResourceResponse(mime(path),mime(path).startsWith("text/")||path.endsWith(".js")?"UTF-8":null,200,"OK",headers,in);}catch(Exception e){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",new HashMap<>(),new ByteArrayInputStream(new byte[0]));}}
 private void notifyUser(String m){main.post(()->Toast.makeText(this,m,Toast.LENGTH_SHORT).show());}
 private void exportBytes(byte[] data,String name,String type){
  main.post(()->{if(pendingExport!=null){notifyUser("Finish the current download first.");return;}pendingExport=data;try{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(type);i.putExtra(Intent.EXTRA_TITLE,name);startActivityForResult(i,SAVE);}catch(Exception e){pendingExport=null;notifyUser("Could not open file save dialog.");}});
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==PICK){ValueCallback<Uri[]> cb=picker;picker=null;if(cb!=null)cb.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);}
  if(request==SAVE){byte[] bytes=pendingExport;pendingExport=null;if(result!=RESULT_OK||data==null||data.getData()==null||bytes==null)return;Uri target=data.getData();new Thread(()->{try(OutputStream out=getContentResolver().openOutputStream(target,"w")){if(out==null)throw new IOException();out.write(bytes);notifyUser("Saved successfully.");}catch(Exception e){notifyUser("Could not save the file.");}}).start();}
 }
 private static final String KEY_ALIAS="trade-journal-community-openrouter-v1";
 private SecretKey storageKey() throws Exception {
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  if(!ks.containsAlias(KEY_ALIAS)){
   KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
   generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
    .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());generator.generateKey();
  }
  return (SecretKey)ks.getKey(KEY_ALIAS,null);
 }
 private synchronized boolean saveRouterKey(String token){
  if(token==null||token.length()<20||token.length()>512||token.matches(".*\\s.*"))return false;
  try{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,storageKey());
   String value=Base64.encodeToString(c.getIV(),Base64.NO_WRAP)+":"+Base64.encodeToString(c.doFinal(token.getBytes(StandardCharsets.UTF_8)),Base64.NO_WRAP);
   return getSharedPreferences("private_api",MODE_PRIVATE).edit().putString("router",value).commit();
  }catch(Exception e){return false;}
 }
 private synchronized String readRouterKey(){
  try{String value=getSharedPreferences("private_api",MODE_PRIVATE).getString("router","");
   if(value==null||value.isEmpty())return "";String[] parts=value.split(":",2);if(parts.length!=2)return "";
   Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,storageKey(),new GCMParameterSpec(128,Base64.decode(parts[0],Base64.NO_WRAP)));
   return new String(c.doFinal(Base64.decode(parts[1],Base64.NO_WRAP)),StandardCharsets.UTF_8);
  }catch(Exception e){return "";}
 }
 private synchronized void forgetRouterKey(){getSharedPreferences("private_api",MODE_PRIVATE).edit().remove("router").commit();}
 private class LocalBridge {
  @JavascriptInterface public boolean hasOpenRouterKey(){return !readRouterKey().isEmpty();}
  @JavascriptInterface public boolean storeOpenRouterKey(String token){return saveRouterKey(token);}
  @JavascriptInterface public void removeOpenRouterKey(){forgetRouterKey();}

  @JavascriptInterface public void saveBackup(String json,String name){if(json==null||json.length()>90000000){notifyUser("Backup is too large.");return;}exportBytes(json.getBytes(StandardCharsets.UTF_8),safeName(name,"trade-journal-backup.json"),"application/json");}
  @JavascriptInterface public void saveExport(String base64,String name,String type){if(base64==null||base64.length()>90000000){notifyUser("Export is too large. Select a shorter date range.");return;}if(!"application/zip".equals(type)&&!"text/csv".equals(type)&&!"text/html".equals(type)){notifyUser("Unsupported export type.");return;}try{byte[] bytes=Base64.decode(base64,Base64.DEFAULT);exportBytes(bytes,safeName(name,"trade-journal-export.zip"),type);}catch(Exception e){notifyUser("Could not prepare export.");}}
  @JavascriptInterface public void requestNews(String id,String index){
   if(id==null||!id.matches("[0-9]{1,12}")||index==null){newsReply(id,400,"");return;}
   final String url;switch(index){case "US30":case "NAS100":case "US500":url="https://www.federalreserve.gov/feeds/press_monetary.xml";break;case "GER40":url="https://www.ecb.europa.eu/rss/press.html";break;case "UK100":url="https://www.bankofengland.co.uk/rss/news";break;default:newsReply(id,400,"");return;}
   if(!newsPending.compareAndSet(false,true)){newsReply(id,429,"");return;}
   try{network.execute(()->{HttpsURLConnection conn=null;try{conn=(HttpsURLConnection)new URL(url).openConnection();conn.setRequestMethod("GET");conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(8000);conn.setReadTimeout(12000);conn.setRequestProperty("Accept","application/rss+xml, application/xml, text/xml");int status=conn.getResponseCode();if(status!=200){newsReply(id,status,"");return;}ByteArrayOutputStream output=new ByteArrayOutputStream();try(InputStream in=conn.getInputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(output.size()+n>160000)throw new IOException("Large feed");output.write(buf,0,n);}}newsReply(id,200,output.toString("UTF-8"));}catch(Exception e){newsReply(id,503,"");}finally{if(conn!=null)conn.disconnect();newsPending.set(false);}});}catch(java.util.concurrent.RejectedExecutionException e){newsPending.set(false);newsReply(id,503,"");}
  }
  @JavascriptInterface public void requestOpenRouter(String id,String body,String token){
   if(id==null||!id.matches("[0-9]{1,12}")||!RouterRequestValidator.valid(body)){reply(id,400,"");return;}
   final boolean fast=body.contains("\"reasoning\":{\"enabled\":false}");
   final String requestToken=readRouterKey();
   if(requestToken.length()<20||requestToken.length()>512||requestToken.matches(".*\\s.*")){reply(id,400,"");return;}
   if(!requestPending.compareAndSet(false,true)){reply(id,429,"");return;}
   try{network.execute(()->{HttpsURLConnection conn=null;try{
    conn=(HttpsURLConnection)new URL(ROUTER).openConnection();conn.setRequestMethod("POST");conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(fast?8000:15000);conn.setReadTimeout(fast?32000:75000);conn.setDoOutput(true);conn.setRequestProperty("Content-Type","application/json");conn.setRequestProperty("Authorization","Bearer "+requestToken);conn.setRequestProperty("Accept","application/json");
    byte[] payload=body.getBytes(StandardCharsets.UTF_8);conn.setFixedLengthStreamingMode(payload.length);try(OutputStream out=conn.getOutputStream()){out.write(payload);}
    int status=conn.getResponseCode();if(status!=200){reply(id,status,"");return;}
    ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=conn.getInputStream()){byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){if(bytes.size()+n>2000000)throw new IOException("Large response");bytes.write(buffer,0,n);}}
    reply(id,200,bytes.toString("UTF-8"));
   }catch(java.net.SocketTimeoutException e){reply(id,408,"");}catch(Exception e){reply(id,503,"");}finally{if(conn!=null)conn.disconnect();requestPending.set(false);}});}catch(java.util.concurrent.RejectedExecutionException e){requestPending.set(false);reply(id,503,"");}
  }
 }
 private String safeName(String name,String fallback){if(name==null||name.length()>128)return fallback;return name.replaceAll("[^A-Za-z0-9._-]","_");}
 private void reply(String id,int status,String body){if(id==null)return;main.post(()->{if(web!=null)web.evaluateJavascript("window.__journalAiResult && window.__journalAiResult("+JSONObject.quote(id)+","+status+","+JSONObject.quote(body)+");",null);});}
 private void newsReply(String id,int status,String body){if(id==null||!id.matches("[0-9]{1,12}"))return;main.post(()->{if(web!=null)web.evaluateJavascript("window.__journalNewsResult && window.__journalNewsResult("+JSONObject.quote(id)+","+status+","+JSONObject.quote(body)+");",null);});}
 @Override protected void onDestroy(){network.shutdownNow();if(web!=null){web.removeJavascriptInterface("AndroidJournal");web.destroy();web=null;}super.onDestroy();}
}
