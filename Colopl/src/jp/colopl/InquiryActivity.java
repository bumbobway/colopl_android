package jp.colopl;

import jp.colopl.StartActivity.AppState;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

public class InquiryActivity extends ColoplActivity {
	private WebView webView;
	private String version;
	private String product;
	private String model;
	private int versionCode;
	private String versionName;
	private boolean isDoCoMo;
	private boolean isGPSLocationEnabled;
	private boolean isNetworkLocationEnabled;
	
	private String subjectList[] = {
		"[android]アプリに関するお問い合わせ",
		"[android]位置登録に関するお問い合わせ"
	};
	
	public void onCreate(Bundle savedInstanceState) {  
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name)+":"+getString(R.string.menu_inquiry));
		
		version = Build.VERSION.RELEASE;
		product = Build.PRODUCT;
		model = Build.MODEL;
		versionCode = ((ColoplApplication)getApplication()).getVersionCode();
		versionName = ((ColoplApplication)getApplication()).getVersionName();
        
		isDoCoMo = getApplicationContext().isCarrierDoCoMo();
		isGPSLocationEnabled = getApplicationContext().isGPSLocationEnabled();
		isNetworkLocationEnabled = getApplicationContext().isNetworkLocationEnabled();
		
		
		webView = new WebView(this);
		webView.getSettings().setJavaScriptEnabled(true);
		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new WebChromeClient());
		webView.addJavascriptInterface(new JavascriptInterface(), "android");
		webView.loadUrl("file:///android_asset/inquiry.html");
		setContentView(webView);  

	}  

	// キー押下時
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			if (webView.canGoBack()) {
				webView.goBack();
				return true;
			}
		}
		return super.onKeyDown(keyCode, event);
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
		public boolean isDoCoMo() {
			return InquiryActivity.this.isDoCoMo;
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
			+ "appver: " + versionName + "(" + versionCode + ")\n"
			+ "gps:" + (isGPSLocationEnabled ? 1 : 0) + ", nw:" + (isNetworkLocationEnabled ? 1 : 0) + "\n"; 
	}
	
}
