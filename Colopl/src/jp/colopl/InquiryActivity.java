package jp.colopl;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class InquiryActivity extends ColoplActivity {
	private WebView webView;
	private String version;
	private String product;
	private String model;
	private int versionCode;
	
	private String subjectList[] = {
		"[android]アプリに関するお問い合わせ",
		"[android]位置登録に関するお問い合わせ"
	};
	private String bodyTemplate = "コロニー番号:\nお問い合わせ内容:\n\n--- ※以下は消さないでください ---\n";
	private String mailto = "mailto:help@colopl.jp";
	
	public void onCreate(Bundle savedInstanceState) {  
		super.onCreate(savedInstanceState);
		webView = new WebView(this);
		webView.getSettings().setJavaScriptEnabled(true);
		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new WebChromeClient());
		webView.addJavascriptInterface(new JavascriptInterface(), "android");

		version = Build.VERSION.RELEASE;
		product = Build.PRODUCT;
		model = Build.MODEL;
		versionCode = getVersionCode();
        
		webView.loadUrl("file:///android_asset/inquiry.html");
		setContentView(webView);  

	}  


	private class JavascriptInterface {
		@SuppressWarnings("unused")
		public void startMailer(int type) {
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mailto));
			String subject = subjectList[type] + ":vc=" + versionCode;
			String body = getBodyText();
			intent.putExtra(Intent.EXTRA_SUBJECT, subject); 
			intent.putExtra(Intent.EXTRA_TEXT, body);
			startActivity(intent);
		}
	}
	
	private String getBodyText(){
		return bodyTemplate
			+ "製品名: " + product + "\n"
		 	+ "モデル名: " + model + "\n"
		 	+ "version: " + version + "\n";
	}
	
}
