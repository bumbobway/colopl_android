package jp.colopl;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

public class InquiryActivity extends ColoplActivity {
	private WebView webView;
	private String version;
	private String product;
	private String model;
	private int versionCode;
	private String versionName;
	
	private String subjectList[] = {
		"[android]アプリに関するお問い合わせ",
		"[android]位置登録に関するお問い合わせ"
	};
	
	public void onCreate(Bundle savedInstanceState) {  
		super.onCreate(savedInstanceState);
		
		version = Build.VERSION.RELEASE;
		product = Build.PRODUCT;
		model = Build.MODEL;
		versionCode = ((ColoplApplication)getApplication()).getVersionCode();
		versionName = ((ColoplApplication)getApplication()).getVersionName();
        
		webView = new WebView(this);
		webView.getSettings().setJavaScriptEnabled(true);
		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new WebChromeClient());
		webView.addJavascriptInterface(new JavascriptInterface(), "android");
		webView.loadUrl("file:///android_asset/inquiry.html");
		setContentView(webView);  
		
		if( ! getApplicationContext().isReleaseBuild() ){
			setTitle(getString(R.string.app_name)+"(d)");
		}

	}  

	private class JavascriptInterface {
		@SuppressWarnings("unused")
		public void startMailer(int type) {
			String mailto = getText(R.string.inquiry_mailto).toString();
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mailto));
			intent.putExtra(Intent.EXTRA_SUBJECT,  getSubject(type)); 
			intent.putExtra(Intent.EXTRA_TEXT, getBodyText());
			startActivity(intent);
		}
	}
	
	private String getSubject(int type){
		return subjectList[type] + ":vc=" + versionCode;
	}
	
	private String getBodyText(){
		return getText(R.string.inquiry_body_template)
			+ "製品名: " + product + "\n"
		 	+ "モデル名: " + model + "\n"
		 	+ "version: " + version + "\n"
			+ "appver: " + versionName + "(" + versionCode + ")\n"; 
	}
	
}
