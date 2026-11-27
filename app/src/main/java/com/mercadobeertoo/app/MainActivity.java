package com.mercadobeertoo.app;
import android.app.*;import android.os.*;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.webkit.*;import android.view.*;import android.widget.*;import com.google.firebase.messaging.FirebaseMessaging;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> files; GeolocationPermissions.Callback geo; String origin;
 static final String HOME="https://mercadobeertoo.com/";
 static boolean trusted(Uri u){return "https".equals(u.getScheme()) && ("mercadobeertoo.com".equals(u.getHost())||"www.mercadobeertoo.com".equals(u.getHost()));}
 @Override public void onCreate(Bundle b){super.onCreate(b); PushService.channel(this); getWindow().setStatusBarColor(0xff25313c);getWindow().setNavigationBarColor(0xff25313c);
 web=new WebView(this);setContentView(web); WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setGeolocationEnabled(true);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(trusted(u))return false;if(r.isForMainFrame() && ("https".equals(u.getScheme())||"mailto".equals(u.getScheme())||"tel".equals(u.getScheme())))try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){}return true;}});
 web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams p){if(files!=null)files.onReceiveValue(null);files=cb;try{startActivityForResult(p.createIntent(),12);return true;}catch(Exception e){files=null;cb.onReceiveValue(null);return true;}}
 @Override public void onGeolocationPermissionsShowPrompt(String o,GeolocationPermissions.Callback c){if(!trusted(Uri.parse(o))){c.invoke(o,false,false);return;} if(checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED){c.invoke(o,true,false);return;}geo=c;origin=o;requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION},13);}});
 web.loadUrl(HOME);if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},11);
 FirebaseMessaging.getInstance().getToken().addOnSuccessListener(t->getSharedPreferences("push",0).edit().putString("token",t).apply());
 }
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==13&&geo!=null){geo.invoke(origin,checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED,false);geo=null;}}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==12&&files!=null){files.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));files=null;}}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
