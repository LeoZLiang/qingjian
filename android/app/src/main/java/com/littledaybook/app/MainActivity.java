package com.littledaybook.app;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.*;
import android.media.MediaRecorder;
import android.speech.RecognizerIntent;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> chooser; PermissionRequest micRequest; byte[] pendingFile;
 MediaRecorder recorder; File audioFile; boolean recordingAfterPermission=false;
 final ExecutorService io=Executors.newSingleThreadExecutor();
 @Override public void onCreate(Bundle state){
  super.onCreate(state);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  getWindow().setStatusBarColor(Color.rgb(245,244,238));getWindow().setNavigationBarColor(Color.rgb(245,244,238));
  web=new WebView(this);setContentView(web);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setMediaPlaybackRequiresUserGesture(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  WebView.setWebContentsDebuggingEnabled((getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0);
  web.addJavascriptInterface(new Bridge(),"AndroidBridge");
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest req){Uri u=req.getUrl();if(!"daybook.local".equals(u.getHost()))return null;String path=u.getPath();if(path==null||path.equals("/"))path="/index.html";if(path.contains(".."))return empty(403,"Forbidden");try{String mime=path.endsWith(".js")?"application/javascript":path.endsWith(".css")?"text/css":path.endsWith(".html")?"text/html":path.endsWith(".svg")?"image/svg+xml":path.endsWith(".webp")?"image/webp":path.endsWith(".webmanifest")?"application/manifest+json":"application/octet-stream";return new WebResourceResponse(mime,"UTF-8",getAssets().open(path.substring(1)));}catch(Exception e){return empty(404,"Not Found");}}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if("https".equals(u.getScheme())&&"daybook.local".equals(u.getHost()))return false;if("https".equals(u.getScheme())||"http".equals(u.getScheme()))try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}return true;}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");ArrayList<String> types=new ArrayList<>();for(String t:p.getAcceptTypes())for(String x:t.split(","))if(x.contains("/"))types.add(x);if(!types.isEmpty())i.putExtra(Intent.EXTRA_MIME_TYPES,types.toArray(new String[0]));i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,p.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);try{startActivityForResult(i,101);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;error("无法打开文件管理器");}return true;}
   @Override public boolean onJsAlert(WebView v,String u,String m,JsResult r){new AlertDialog.Builder(MainActivity.this).setMessage(m).setPositiveButton("知道了",(d,w)->r.confirm()).setOnCancelListener(d->r.cancel()).show();return true;}
   @Override public boolean onJsConfirm(WebView v,String u,String m,JsResult r){new AlertDialog.Builder(MainActivity.this).setMessage(m).setPositiveButton("确定",(d,w)->r.confirm()).setNegativeButton("取消",(d,w)->r.cancel()).setOnCancelListener(d->r.cancel()).show();return true;}
   @Override public boolean onJsPrompt(WebView v,String u,String m,String value,JsPromptResult r){EditText input=new EditText(MainActivity.this);input.setText(value);input.setInputType(129);new AlertDialog.Builder(MainActivity.this).setMessage(m).setView(input).setPositiveButton("确定",(d,w)->r.confirm(input.getText().toString())).setNegativeButton("取消",(d,w)->r.cancel()).setOnCancelListener(d->r.cancel()).show();return true;}
   @Override public void onPermissionRequest(PermissionRequest r){runOnUiThread(()->{if(!"https://daybook.local".equals(r.getOrigin().toString())){r.deny();return;}micRequest=r;if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},103);});}
  });web.loadUrl("https://daybook.local/index.html");
 }
 WebResourceResponse empty(int code,String reason){return new WebResourceResponse("text/plain","UTF-8",code,reason,null,new ByteArrayInputStream(new byte[0]));}
 void js(String code){runOnUiThread(()->{if(web!=null)web.evaluateJavascript(code,null);});}
 void error(String t){js("window.nativeError&&nativeError("+JSONObject.quote(t)+")");}
 public class Bridge {
  @JavascriptInterface public void setPalette(String color,boolean dark){runOnUiThread(()->{try{int c=Color.parseColor(color);getWindow().setStatusBarColor(c);getWindow().setNavigationBarColor(c);getWindow().getDecorView().setSystemUiVisibility(dark?0:android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}catch(Exception ignored){}});}
  @JavascriptInterface public void exitApp(){runOnUiThread(()->finish());}
  @JavascriptInterface public void saveFile(String name,String mime,String data){try{byte[] bytes=Base64.decode(data,Base64.DEFAULT);if(bytes.length>180*1024*1024)throw new IOException("请分批导出");runOnUiThread(()->{if(pendingFile!=null){error("请先完成上一次保存");return;}pendingFile=bytes;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name);try{startActivityForResult(i,102);}catch(Exception e){pendingFile=null;error("无法打开保存位置");}});}catch(Exception e){error("生成文件失败："+e.getMessage());}}
  @JavascriptInterface public void dictate(){runOnUiThread(()->{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"zh-CN").putExtra(RecognizerIntent.EXTRA_PROMPT,"说说今天的小日子");try{startActivityForResult(i,104);}catch(Exception e){error("手机未安装语音识别服务，可使用键盘语音输入");}});}
  @JavascriptInterface public void startRecording(){runOnUiThread(()->{if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){recordingAfterPermission=true;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},103);}else beginAudio();});}
  @JavascriptInterface public void stopRecording(){runOnUiThread(()->finishAudio(true));}
  @JavascriptInterface public void setReminder(String time,String events){runOnUiThread(()->{getSharedPreferences("reminders",0).edit().putString("time",time).putString("events",events).apply();if(Build.VERSION.SDK_INT>=33&&!time.isEmpty()&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},105);ReminderReceiver.schedule(MainActivity.this);});}
  @JavascriptInterface public void request(String id,String address,String headers,String body){io.execute(()->{JSONObject result=new JSONObject();HttpURLConnection con=null;try{URL url=new URL(address);if(!"https".equals(url.getProtocol())||url.getHost().equals("daybook.local"))throw new IOException("仅支持外部 HTTPS 接口");con=(HttpURLConnection)url.openConnection();con.setInstanceFollowRedirects(false);con.setConnectTimeout(20000);con.setReadTimeout(60000);con.setRequestMethod("POST");con.setDoOutput(true);JSONObject hs=new JSONObject(headers);Iterator<String> keys=hs.keys();while(keys.hasNext()){String k=keys.next();if(k.equalsIgnoreCase("Authorization")||k.equalsIgnoreCase("Content-Type"))con.setRequestProperty(k,hs.getString(k));}try(OutputStream out=con.getOutputStream()){out.write(body.getBytes(StandardCharsets.UTF_8));}int status=con.getResponseCode();InputStream in=status<400?con.getInputStream():con.getErrorStream();ByteArrayOutputStream bytes=new ByteArrayOutputStream();if(in!=null)try(InputStream input=in){byte[] buf=new byte[8192];int n;while((n=input.read(buf))!=-1){if(bytes.size()+n>8*1024*1024)throw new IOException("响应过大");bytes.write(buf,0,n);}}result.put("status",status);result.put("body",bytes.toString("UTF-8"));}catch(Exception e){try{result.put("error",e.getMessage());}catch(Exception ignored){}}finally{if(con!=null)con.disconnect();}js("nativeResponse("+JSONObject.quote(id)+","+result.toString()+")");});}
 }
 void beginAudio(){try{if(recorder!=null)return;audioFile=new File(getCacheDir(),"recording.m4a");recorder=new MediaRecorder();recorder.setAudioSource(MediaRecorder.AudioSource.MIC);recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);recorder.setAudioEncodingBitRate(96000);recorder.setMaxDuration(600000);recorder.setOutputFile(audioFile.getAbsolutePath());recorder.setOnInfoListener((m,w,e)->{if(w==MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED)finishAudio(true);});recorder.prepare();recorder.start();}catch(Exception e){finishAudio(false);error("录音启动失败，请检查权限");}}
 void finishAudio(boolean insert){if(recorder==null)return;try{recorder.stop();recorder.release();recorder=null;if(insert&&audioFile.exists())js("nativeAudio("+JSONObject.quote(Base64.encodeToString(java.nio.file.Files.readAllBytes(audioFile.toPath()),Base64.NO_WRAP))+")");}catch(Exception e){error("录音太短或保存失败");}finally{if(recorder!=null){recorder.release();recorder=null;}if(audioFile!=null)audioFile.delete();}}
 @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==101&&chooser!=null){ArrayList<Uri> uris=new ArrayList<>();if(res==RESULT_OK&&data!=null){if(data.getClipData()!=null)for(int i=0;i<data.getClipData().getItemCount();i++)uris.add(data.getClipData().getItemAt(i).getUri());else if(data.getData()!=null)uris.add(data.getData());}chooser.onReceiveValue(uris.isEmpty()?null:uris.toArray(new Uri[0]));chooser=null;}else if(req==102){final byte[] bytes=pendingFile;pendingFile=null;if(res==RESULT_OK&&data!=null&&bytes!=null){Uri uri=data.getData();io.execute(()->{try(OutputStream out=getContentResolver().openOutputStream(uri)){if(out==null)throw new IOException();out.write(bytes);out.flush();error("文件已保存");}catch(Exception e){error("保存失败，请检查空间和权限");}});}else error("已取消保存文件");}else if(req==104&&res==RESULT_OK&&data!=null){ArrayList<String> results=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(results!=null&&!results.isEmpty())js("nativeSpeech("+JSONObject.quote(results.get(0))+")");}}
 @Override public void onRequestPermissionsResult(int req,String[] p,int[] r){super.onRequestPermissionsResult(req,p,r);if(req==103){boolean granted=r.length>0&&r[0]==PackageManager.PERMISSION_GRANTED;if(micRequest!=null){if(granted)micRequest.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else micRequest.deny();micRequest=null;}if(recordingAfterPermission){recordingAfterPermission=false;if(granted)beginAudio();else error("麦克风权限未开启");}}if(req==105&&!(r.length>0&&r[0]==PackageManager.PERMISSION_GRANTED))error("未允许通知，后台提醒将不会显示");}
 @Override public void onBackPressed(){js("(async()=>{if(document.querySelector('#modalShade')){closeModal();return;}if(state.page!=='home'){await saveEditing();navigate('home');return;}AndroidBridge.exitApp();})()");}
 @Override protected void onPause(){super.onPause();js("window.daybookPause&&daybookPause()");if(recorder!=null)finishAudio(true);}
 @Override protected void onDestroy(){finishAudio(false);io.shutdown();if(web!=null){web.destroy();web=null;}super.onDestroy();}
}
