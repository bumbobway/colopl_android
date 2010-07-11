package jp.colopl;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

abstract class ColoplActivity extends Activity {

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
	}

	/**
	 * 共通のタイトルバーと共に、引数のlayout resourceを表示
	 * 
	 * @param layoutResID Resource ID to be inflated.
	 */
	@Override
	public void setContentView(int layoutResID) {
		getWindow().setContentView(layoutResID);
		getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE, R.layout.title);
	}

	/**
	 * 引数のURLをwebViewで表示
	 * 
	 * @param 表示するURL
	 */
	public void setWebView(String url) {
		this.setContentView(R.layout.webview);
		WebView webView = (WebView)findViewById(R.id.webview);
		webView.setWebViewClient(new WebViewClient());
		webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient(){
			@Override
			public void onLoadResource(WebView wv, String url){
				// request tokenをクッキーにセット
				setCookie(Config.cookie.domain, Config.token.name, Config.token.generate());
			}
        });

		webView.loadUrl(Config.token.add(url));
	}

	/**
	 * Toastの表示
	 * 
	 * @param message メッセージ
	 */
	public void toast(String message) {
		Toast.makeText(this, message, Toast.LENGTH_LONG).show();
	}

	/**
	 * Alertダイアログの表示
	 * 
	 * @param title	  タイトル
	 * @param message メッセージ
	 */
	public void alert(String title, String message) {
		new AlertDialog.Builder(this)
			.setTitle(title)
			.setMessage(message)
			.setCancelable(true)
			.setNeutralButton(android.R.string.ok,
			  new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface dialog, int whichButton){}
		}).show();
	}

	/**
	 * 引数のurlとクッキーの名前から、該当するクッキーを返す
	 * 
	 * @param url  クッキードメインURL
	 * @param name クッキー名
	 * @return クッキーの値
	 */
	public String getCookie(String url, String name) {
		CookieManager cookieManager = CookieManager.getInstance();
		String[] cookies = cookieManager.getCookie(url).split(";");
		for (int i=0; i<cookies.length; i++) {
			if (cookies[i].startsWith(name+"=")) {
				return cookies[i].substring(name.length()+1).trim();
			}
		}
		return null;
	}

	/**
	 * クッキーをセット
	 * 
	 * @param  domain  クッキーのドメイン
	 * @param  name    クッキーの名前
	 * @param  value   クッキーの値
	 */
	public void setCookie(String domain, String name, String value) {
		CookieManager cookieManager = CookieManager.getInstance();
		String cookieString = name+"="+value+"; domain="+domain;
		cookieManager.setCookie(domain, cookieString); 
		CookieSyncManager.createInstance(this);
		CookieSyncManager.getInstance().sync();
	}

	/**
	 * viewにソフトウェアキーボードを表示
	 * 
	 * @param  view
	 */
	public void showSoftInput(View view) {
		InputMethodManager im = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
		im.showSoftInput(view, 0);
	}

	/**
	 * ソフトウェアキーボードを画面から取り除く
	 * 
	 * @param  view
	 */
	public void hideSoftInput(View view) {
		InputMethodManager im = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
		im.hideSoftInputFromWindow(view.getWindowToken(), 0);
	}
}
