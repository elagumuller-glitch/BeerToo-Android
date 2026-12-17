package com.mercadobeertoo.app;
import android.app.*;import android.os.*;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.webkit.*;import android.view.*;import android.widget.*;import com.google.firebase.messaging.FirebaseMessaging;
public class MainActivity extends Activity {
 String pendingChat=null,pendingRecipient=null; WebView web; ValueCallback<Uri[]> files; GeolocationPermissions.Callback geo; String origin;
 PermissionRequest mediaRequest;
 SmartUpdate updater;
 static final int MEDIA_PERMISSION=14;
 static final String HOME="https://mercadobeertoo.com/";
 static boolean trusted(Uri u){return u!=null && (u.getPort()==-1||u.getPort()==443) && "https".equals(u.getScheme()) && ("mercadobeertoo.com".equals(u.getHost())||"www.mercadobeertoo.com".equals(u.getHost()));}
 String mediaPermission(String resource){
  if(PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource))return android.Manifest.permission.CAMERA;
  if(PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource))return android.Manifest.permission.RECORD_AUDIO;
  return null;
 }
 boolean trustedMedia(PermissionRequest request){
  if(request==null||web==null||web.getUrl()==null||!trusted(request.getOrigin()))return false;
  Uri page=Uri.parse(web.getUrl()),requestOrigin=request.getOrigin();
  return trusted(page)&&page.getHost().equalsIgnoreCase(requestOrigin.getHost());
 }
 void finishMedia(PermissionRequest request){
  if(!trustedMedia(request)){request.deny();return;}
  java.util.ArrayList<String> allowed=new java.util.ArrayList<>();
  for(String resource:request.getResources()){
   String permission=mediaPermission(resource);
   if(permission==null||checkSelfPermission(permission)!=PackageManager.PERMISSION_GRANTED){request.deny();return;}
   allowed.add(resource);
  }
  if(allowed.isEmpty())request.deny();else request.grant(allowed.toArray(new String[0]));
 }
 @Override public void onCreate(Bundle b){super.onCreate(b); PushService.channel(this); getWindow().setStatusBarColor(0xff25313c);getWindow().setNavigationBarColor(0xff25313c);
 web=new WebView(this);setContentView(web); WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setGeolocationEnabled(true);
 web.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView v,String url){super.onPageFinished(v,url);deliver();}@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(trusted(u))return false;if(r.isForMainFrame()&&"intent".equals(u.getScheme())){try{Intent parsed=Intent.parseUri(u.toString(),Intent.URI_INTENT_SCHEME);Uri target=parsed.getData();if(trusted(target)&&target.getPath()!=null&&target.getPath().startsWith("/vivos/")){Intent chrome=new Intent(Intent.ACTION_VIEW,target).setPackage("com.android.chrome");startActivity(chrome);}}catch(Exception e){Toast.makeText(MainActivity.this,"Copiá el enlace y abrilo en Chrome.",Toast.LENGTH_LONG).show();}return true;}if(r.isForMainFrame() && ("https".equals(u.getScheme())||"mailto".equals(u.getScheme())||"tel".equals(u.getScheme())))try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){}return true;}});
 web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams p){if(files!=null)files.onReceiveValue(null);files=cb;try{startActivityForResult(p.createIntent(),12);return true;}catch(Exception e){files=null;cb.onReceiveValue(null);return true;}}
 @Override public void onPermissionRequest(PermissionRequest request){runOnUiThread(()->{
 if(!trustedMedia(request)||mediaRequest!=null){request.deny();return;}
 java.util.ArrayList<String> missing=new java.util.ArrayList<>();
 for(String resource:request.getResources()){
  String permission=mediaPermission(resource);
  if(permission==null){request.deny();return;}
  if(checkSelfPermission(permission)!=PackageManager.PERMISSION_GRANTED&&!missing.contains(permission))missing.add(permission);
 }
 if(missing.isEmpty()){finishMedia(request);return;}
 mediaRequest=request;
 try{requestPermissions(missing.toArray(new String[0]),MEDIA_PERMISSION);}catch(Exception e){mediaRequest=null;request.deny();}
 });}
 @Override public void onPermissionRequestCanceled(PermissionRequest request){runOnUiThread(()->{if(mediaRequest==request)mediaRequest=null;});}
 @Override public void onGeolocationPermissionsShowPrompt(String o,GeolocationPermissions.Callback c){if(!trusted(Uri.parse(o))){c.invoke(o,false,false);return;} if(checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED){c.invoke(o,true,false);return;}geo=c;origin=o;requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION},13);}});
 updater=new SmartUpdate(this);
 readPush(getIntent());web.loadUrl(HOME);if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},11);
 FirebaseMessaging.getInstance().getToken().addOnSuccessListener(t->{getSharedPreferences("push",0).edit().putString("token",t).apply();deliver();});
 }
 void readPush(Intent i){if(i==null)return;String r=i.getStringExtra("recipient"),c=i.getStringExtra("chat");if(r!=null&&r.matches("[0-9]{1,20}")&&c!=null&&c.matches("[a-zA-Z0-9_:-]{1,100}")){pendingRecipient=r;pendingChat=c;}}
 void deliver(){if(web==null||web.getUrl()==null||!trusted(Uri.parse(web.getUrl())))return;String t=getSharedPreferences("push",0).getString("token","");if(!t.isEmpty())web.evaluateJavascript("window.bt740NativeToken&&window.bt740NativeToken("+org.json.JSONObject.quote(t)+")",null);if(pendingRecipient!=null){String js="window.bt740Open?(window.bt740Open("+org.json.JSONObject.quote(pendingChat)+","+org.json.JSONObject.quote(pendingRecipient)+"),true):false";web.evaluateJavascript(js,result->{if("true".equals(result)){pendingRecipient=null;pendingChat=null;}});}}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);readPush(i);deliver();}
 @Override protected void onResume(){super.onResume();if(updater!=null)updater.resume();if(web!=null)FirebaseMessaging.getInstance().getToken().addOnSuccessListener(t->{getSharedPreferences("push",0).edit().putString("token",t).apply();deliver();});}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==MEDIA_PERMISSION){PermissionRequest request=mediaRequest;if(request!=null&&web!=null){web.postDelayed(()->{if(mediaRequest==request){mediaRequest=null;finishMedia(request);}},350);}else mediaRequest=null;return;}if(r==13&&geo!=null){geo.invoke(origin,checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED,false);geo=null;}}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==12&&files!=null){files.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));files=null;}}
 @Override protected void onDestroy(){
  if(mediaRequest!=null){try{mediaRequest.deny();}catch(Exception ignored){}mediaRequest=null;}
  if(updater!=null)updater.close();
  if(files!=null){files.onReceiveValue(null);files=null;}
  if(geo!=null){geo.invoke(origin,false,false);geo=null;}
  if(web!=null){WebView old=web;web=null;old.stopLoading();if(old.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)old.getParent()).removeView(old);old.removeAllViews();old.destroy();}
  super.onDestroy();
 }
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
