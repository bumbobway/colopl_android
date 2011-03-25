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
	
	private String subject[] = {
		"[android]アプリに関するお問い合わせ",
		"[android]位置登録に関するお問い合わせ"
	};
	private String body = "コロニー番号:\nお問い合わせ内容:\n\n--- ※以下は消さないでください ---\n";
	private String mailto = "mailto:help@colopl.jp";
	
	public void onCreate(Bundle savedInstanceState) {  
		super.onCreate(savedInstanceState);
		webView = new WebView(this);
		webView.getSettings().setJavaScriptEnabled(true);
		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new WebChromeClient());
//		webView.setWebViewClient(new InquiryWebViewClient());

		String version = Build.VERSION.RELEASE;
		String product = Build.PRODUCT;
		String model = Build.MODEL;
		int versionCode = getVersionCode();
        
		webView.loadUrl("file:///android_asset/inquiry.html"
							+ "?version=" + URIEncode(version , "UTF-8")
							+ "&versionCode=" + versionCode
							+ "&product=" + URIEncode(product , "UTF-8")
							+ "&model=" + URIEncode(model , "UTF-8") );
		webView.reload();
		setContentView(webView);  
	}  

	private String URIEncode(String input, String encoding){
		String output = "";
		try {
			output = URLEncoder.encode(input , encoding);
		} catch (UnsupportedEncodingException e) {
		}
		return output;
	}

	/*
	private class InquiryWebViewClient extends WebViewClient {
		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url) {
			setCookie(getConfig().getCookieDomain(), getConfig()
					.getAndroidTokenCookieName(), getConfig().generateToken());
			if ( ! url.startsWith("mailto:") ){
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mailto));
				intent.putExtra(Intent.EXTRA_SUBJECT, "Theemail subject text"); 
				intent.putExtra(Intent.EXTRA_TEXT, "Theemail body text");
				startActivity(intent);
				return true;
			}
			return false;
		}
	}
	*/
	
}
