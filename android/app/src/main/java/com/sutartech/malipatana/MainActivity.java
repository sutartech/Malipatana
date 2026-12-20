package com.sutartech.malipatana;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintManager;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import android.webkit.*;

public final class MainActivity extends Activity {
    private static final String BASE="https://sutartech.github.io/Malipatana/";
    private static final int GREEN=0xff0f5a4e, BG=0xfff4f8f5, PICK=701;
    private WebView web;
    private ProgressBar progress;
    private LinearLayout errorPanel;
    private TextView errorText;
    private ValueCallback<Uri[]> picker;
    private String retryUrl=BASE;
    private boolean failed=false;
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private boolean internal(Uri uri){
        if(uri==null || !"https".equalsIgnoreCase(uri.getScheme()) ||
            !"sutartech.github.io".equalsIgnoreCase(uri.getHost()) ||
            (uri.getPort()!=-1 && uri.getPort()!=443) || uri.getUserInfo()!=null)return false;
        String path=uri.getPath();
        return path!=null && path.startsWith("/Malipatana/") &&
              !path.contains("..") && !path.contains("\\");
    }
    private boolean external(Uri uri){
        String scheme=uri.getScheme();
        if(!"https".equalsIgnoreCase(scheme) && !"mailto".equalsIgnoreCase(scheme)
            && !"tel".equalsIgnoreCase(scheme) && !"upi".equalsIgnoreCase(scheme)
            && !"whatsapp".equalsIgnoreCase(scheme)){
            Toast.makeText(this,"Unsupported link",Toast.LENGTH_SHORT).show();return true;
        }
        try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}
        catch(Exception ignored){Toast.makeText(this,"No compatible app is available",Toast.LENGTH_LONG).show();}
        return true;
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(GREEN);
        getWindow().setNavigationBarColor(GREEN);\n        if(android.os.Build.VERSION.SDK_INT>=30){\n            android.view.WindowInsetsController bars=getWindow().getInsetsController();\n            if(bars!=null)bars.setSystemBarsAppearance(android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);\n            getWindow().setNavigationBarColor(BG);\n        }
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);
        if(android.os.Build.VERSION.SDK_INT>=35){
            root.setOnApplyWindowInsetsListener((view,insets)->{
                android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                view.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
            });
        }
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setBackgroundColor(GREEN);
        TextView title=new TextView(this);title.setText("ମାଳିପାଟଣା  ·  Malipatana");title.setTextSize(17);
        title.setTextColor(Color.WHITE);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);title.setPadding(dp(14),0,0,0);
        header.addView(title,new LinearLayout.LayoutParams(0,dp(48),1));title.setGravity(Gravity.CENTER_VERTICAL);
        TextView menu=new TextView(this);menu.setText("⋮");menu.setTextSize(27);menu.setTextColor(Color.WHITE);
        menu.setGravity(Gravity.CENTER);menu.setContentDescription("App menu");menu.setFocusable(true);
        header.addView(menu,new LinearLayout.LayoutParams(dp(52),dp(48)));menu.setOnClickListener(v->showMenu(menu));
        root.addView(header);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
        FrameLayout frame=new FrameLayout(this);root.addView(frame,new LinearLayout.LayoutParams(-1,0,1));
        web=new WebView(this);web.setBackgroundColor(BG);frame.addView(web,new FrameLayout.LayoutParams(-1,-1));
        errorPanel=new LinearLayout(this);errorPanel.setOrientation(LinearLayout.VERTICAL);errorPanel.setGravity(Gravity.CENTER);
        errorPanel.setPadding(dp(28),dp(24),dp(28),dp(24));errorPanel.setBackgroundColor(BG);
        errorText=new TextView(this);errorText.setTextColor(GREEN);errorText.setTextSize(19);errorText.setGravity(Gravity.CENTER);
        errorPanel.addView(errorText,new LinearLayout.LayoutParams(-1,-2));
        Button retry=new Button(this);retry.setText("Retry connection");retry.setOnClickListener(v->load(retryUrl));
        errorPanel.addView(retry);Button browser=new Button(this);browser.setText("Open in browser");
        browser.setOnClickListener(v->external(Uri.parse(retryUrl)));errorPanel.addView(browser);
        frame.addView(errorPanel,new FrameLayout.LayoutParams(-1,-1));errorPanel.setVisibility(View.GONE);
        WebSettings settings=web.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);settings.setAllowContentAccess(true);settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportMultipleWindows(false);settings.setJavaScriptCanOpenWindowsAutomatically(false);settings.setSafeBrowsingEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);settings.setMediaPlaybackRequiresUserGesture(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
                if(!request.isForMainFrame())return false;
                Uri uri=request.getUrl();return !internal(uri)&&external(uri);
            }
            @Override public void onPageStarted(WebView view,String url,android.graphics.Bitmap icon){
                if(internal(Uri.parse(url))){retryUrl=url;failed=false;errorPanel.setVisibility(View.GONE);}
                else{view.stopLoading();external(Uri.parse(url));}
            }
            @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){
                if(request.isForMainFrame())showError("Connection unavailable. Check your internet and try again.");
            }
            @Override public void onReceivedHttpError(WebView view,WebResourceRequest request,WebResourceResponse response){
                if(request.isForMainFrame())showError("The village portal is temporarily unavailable.");
            }
            @Override public void onReceivedSslError(WebView view,SslErrorHandler handler,android.net.http.SslError error){
                handler.cancel();
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView view,int value){progress.setProgress(value);progress.setVisibility(value==100||failed?View.GONE:View.VISIBLE);}
            @Override public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> callback,FileChooserParams params){
                if(picker!=null)picker.onReceiveValue(null);picker=callback;
                try{startActivityForResult(params.createIntent(),PICK);}
                catch(Exception e){picker.onReceiveValue(null);picker=null;Toast.makeText(MainActivity.this,"File picker unavailable",Toast.LENGTH_SHORT).show();}
                return true;
            }
        });
        web.setDownloadListener((url,ua,disposition,mime,length)->{
            Uri uri=Uri.parse(url);
            if("blob".equalsIgnoreCase(uri.getScheme())||"data".equalsIgnoreCase(uri.getScheme()))
                Toast.makeText(this,"Use Print / Save PDF or open the portal in your browser for this download.",Toast.LENGTH_LONG).show();
            else external(uri);
        });
        setContentView(root);root.requestApplyInsets();
        if(android.os.Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,this::handleBack);
        load(BASE);
    }
    private void load(String url){if(!internal(Uri.parse(url)))return;failed=false;errorPanel.setVisibility(View.GONE);web.loadUrl(url);}
    private void showError(String message){failed=true;errorText.setText(message);errorPanel.setVisibility(View.VISIBLE);progress.setVisibility(View.GONE);}
    private void showMenu(View anchor){
        PopupMenu menu=new PopupMenu(this,anchor);
        String[] labels={"Dashboard / Sign in","Public accounts","Family registration","Village suggestions","Refresh page","Print / Save PDF","Open in browser","Share village portal"};
        for(int i=0;i<labels.length;i++)menu.getMenu().add(0,i,0,labels[i]);
        menu.setOnMenuItemClickListener(item->{
            switch(item.getItemId()){
                case 0: confirmNavigate(BASE);break;
                case 1: confirmNavigate(BASE+"public.html");break;
                case 2: confirmNavigate(BASE+"register.html");break;
                case 3: confirmNavigate(BASE+"suggestions.html");break;
                case 4: confirmNavigate(retryUrl);break;
                case 5: if(!failed){PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);pm.print("Malipatana",web.createPrintDocumentAdapter("Malipatana"),null);}break;
                case 6: external(Uri.parse(retryUrl));break;
                case 7: startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,BASE),"Share Malipatana"));break;
            }return true;
        });menu.show();
    }
    private void confirmNavigate(String url){
        new AlertDialog.Builder(this).setMessage("Open this page? Any unsaved form changes may be lost.")
          .setNegativeButton("Cancel",null).setPositiveButton("Continue",(dialog,which)->load(url)).show();
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==PICK&&picker!=null){picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));picker=null;}
    }
    // Android 13+ uses the registered OnBackInvokedCallback; this fallback is for Android 8–12 only.\n    @android.annotation.SuppressLint("GestureBackNavigation")\n    @Override public void onBackPressed(){\n        if(android.os.Build.VERSION.SDK_INT<33)handleBack();\n        else super.onBackPressed();\n    }
    private void handleBack(){
        if(web.canGoBack()){errorPanel.setVisibility(View.GONE);web.goBack();}
        else new AlertDialog.Builder(this).setMessage("Close Malipatana?").setNegativeButton("Stay",null).setPositiveButton("Close",(d,w)->finish()).show();
    }
    @Override protected void onDestroy(){if(picker!=null)picker.onReceiveValue(null);if(web!=null){web.stopLoading();web.destroy();}super.onDestroy();}
}
