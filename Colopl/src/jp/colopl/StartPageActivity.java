package jp.colopl;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;


public class StartPageActivity extends ColoplActivity {
	private WebView webView;

	private class webViewClient extends WebViewClient {
		
		// This is for storing the Oauth Token, removing for now
		
	
//		@Override
//		public void onLoadResource(WebView wv, String url){
//			
//			// This override is meant to catch things like button presses in the signup UI. 
//			// They are Url load events are not caught by shouldOverrideUrlLoading(), so I am catching it here.
//			
//			// TODO this is too generic, make it more specific to handle just signup UI events
//			if (url.contains("signup?")){
//				String data = HTTP.post(url, null, null);
//				webView.loadDataWithBaseURL(url, data, "text/html", "utf-8", url);
//				int i = 9;
//				++i;
//			}
//			
//			if (url.contains("&button=")){
//				String data = HTTP.post(url, null, null);
//				webView.loadDataWithBaseURL(url, data, "text/html", "utf-8", url);
//				int i = 9;
//				++i;
//			}
//			
//		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url) {

			setCookie(getConfig().getCookieDomain(), getConfig().getAndroidTokenCookieName(), getConfig().generateToken());
			
			// handle mail links
			if (url.startsWith("mailto:")) {
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			}
			
			
			
			// This is for storing the Oauth Token, removing for now
			
//			// TODO use getFirstHeader
//			// TODO find a better way to match the url
//			if (url.lastIndexOf("platformUsers/signup?mkey") > 0) {
//				HttpResponse response = HTTP.getResponse(url, null);
//				Header[] headers = response.getAllHeaders();
//				String headerName = getConfig().getTokenResponseHeaderName();
//				if (headerName.length() > 0 )
//				{
//					for (int i = 0; i < headers.length; ++i) {
//						if (headers[i].getName().compareTo(headerName) == 0) {
//							getConfig().setOauthToken(headers[i].getValue());
//							break;
//						}
//					}
//				}
//			}
			
			return false;
		}
		
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name_long));

		getWindow().requestFeature(Window.FEATURE_PROGRESS);
		setContentView(R.layout.webview);
		getWindow().setFeatureInt(Window.FEATURE_PROGRESS,
				Window.PROGRESS_VISIBILITY_ON);

		webView = (WebView) findViewById(R.id.webview);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new webViewClient());
		webView.setWebChromeClient(new WebChromeClient() {
			public void onProgressChanged(WebView view, int progress) {
				StartPageActivity.this.setProgress(progress * 100);
			}
		});
		
		
		String startUrl = getConfig().getUrlOfStart();
		webView.loadUrl(startUrl);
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
