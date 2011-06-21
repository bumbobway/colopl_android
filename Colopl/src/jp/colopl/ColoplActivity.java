package jp.colopl;

import jp.colopl.config.AppConfig;
import jp.colopl.config.Config;
import android.app.Activity;
import android.app.ProgressDialog;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;

/**
 * アプリ共通の抽象化Activityクラス (全てのActivityで継承)
 */
abstract class ColoplActivity extends Activity {
	protected Handler handler = new Handler();
	protected ProgressDialog progressDialog;
	private Config config;
	private AppConfig appConfig;

	protected Config getConfig() {
		return config;
	}

	public AppConfig getAppConfig() {
		return appConfig;
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		// 必ずgetApplicationContextの戻り値を渡すことメモリリークやマルチスレッド環境でのヌルポ防止のため
		config = new Config(this.getApplicationContext());
		appConfig = new AppConfig(this.getApplicationContext());
	}

	/**
	 * 引数のurlとクッキーの名前から、該当するクッキーを返す
	 * 
	 * @param url
	 *            クッキードメインURL
	 * @param name
	 *            クッキー名
	 * @return クッキーの値
	 */
	public String getCookie(String url, String name) {
		CookieManager cookieManager = CookieManager.getInstance();
		String[] cookies = cookieManager.getCookie(url).split(";");
		for (int i = 0; i < cookies.length; i++) {
			String cookie = cookies[i].trim();
			if (cookie.startsWith(name + "=")) {
				return cookie.substring(name.length() + 1);
			}
		}
		return null;
	}
	
	/**
	 * クッキーをセット
	 * 
	 * @param domain
	 *            クッキーのドメイン
	 * @param name
	 *            クッキーの名前
	 * @param value
	 *            クッキーの値
	 */
	public void setCookie(String domain, String name, String value) {
		CookieManager cookieManager = CookieManager.getInstance();
		String cookieString = name + "=" + value + "; path=/;";
		CookieSyncManager.createInstance(this);
		cookieManager.setCookie(domain, cookieString);
		CookieSyncManager.getInstance().sync();
	}
	
	/**
	 * Progress dialogの表示
	 * 
	 * @param メッセージ
	 */
	protected void showProgressDialog(String message) {
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);
		progressDialog.setMessage(message);
		progressDialog.show();
	}

	/**
	 * Progress dialogを消す
	 */
	protected void dismissProgressDialog() {
		handler.post(new Runnable() {
			@Override
			public void run() {
				if (progressDialog != null && progressDialog.isShowing()) {
					progressDialog.dismiss();
				}
			}
		});
	}
	
	public ColoplApplication getApplicationContext(){
		return (ColoplApplication) super.getApplicationContext();
	}
	
	public Uri theImage;
	public void setImageUri(Uri image) {
		theImage = image;
	}
}
