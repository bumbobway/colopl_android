package jp.colopl;

import java.io.IOException;

import android.content.Intent;
import android.net.MailTo;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import jp.colopl.util.HTTP;

import org.apache.http.Header;
import org.apache.http.HttpResponse;

import java.net.MalformedURLException;
import java.net.URL;

public class StartPageActivity extends ColoplActivity {
	private WebView webView;
	
	private class webViewClient extends WebViewClient {

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)	 {
			// TODO look at url here
			return false;
		}
	}
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name_long));

		getWindow().requestFeature(Window.FEATURE_PROGRESS);
		setContentView(R.layout.webview);
		getWindow().setFeatureInt(Window.FEATURE_PROGRESS, Window.PROGRESS_VISIBILITY_ON); 

		webView = (WebView)findViewById(R.id.webview);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new webViewClient());
		webView.setWebChromeClient(new WebChromeClient() {
			public void onProgressChanged(WebView view, int progress) {
				StartPageActivity.this.setProgress(progress * 100);
			}
		});
		
		String startUrl = getConfig().getStartUrl();
		String data = HTTP.get(startUrl, null);
		webView.loadDataWithBaseURL(startUrl, data, "text/html", "utf-8", null);
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			if (webView.canGoBack()) {
				webView.goBack();
			} else {
				finish();
			}
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		webView.clearCache(true);
		webView.destroy();
		webView = null;
	}

}
