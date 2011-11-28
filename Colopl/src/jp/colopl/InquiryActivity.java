package jp.colopl;

import jp.colopl.config.AppConfig;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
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
	private int connectivityType;
	private String platformId;
	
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
		versionCode = getConfig().getVersionCode();
		versionName = getConfig().getVersionName();
		connectivityType = getConnectivityType();
        
		isDoCoMo = getApplicationContext().isCarrierDoCoMo();
		isGPSLocationEnabled = getApplicationContext().isGPSLocationEnabled();
		isNetworkLocationEnabled = getApplicationContext().isNetworkLocationEnabled();
		
		AppConfig appConfig = getApplicationContext().getAppConfig();
		if( appConfig != null ){
			platformId = appConfig.getPlatformId();
		}
		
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
	
	
	private int getConnectivityType(){
		ConnectivityManager cm = (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
		NetworkInfo ni = cm.getActiveNetworkInfo();
		return ni.getType();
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
		return String.format("%s 製品名: %s\nモデル名: %s\nversion: %s\nappver: %s(%d)\ngps: %d, nw: %d\ncnType: %d\nパスポート番号: %s\n",
				getText(R.string.inquiry_body_template),
				product,
				model,
				version,
				versionName,
				versionCode,
				(isGPSLocationEnabled ? 1 : 0),
				(isNetworkLocationEnabled ? 1 : 0),
				connectivityType,
				platformId != null ? "P"+platformId : "");
	}
	
}
