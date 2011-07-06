package jp.colopl;

import jp.colopl.config.AppConfig;
import jp.colopl.config.Config;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.widget.TextView;

/**
 * アプリ共通の抽象化Activityクラス (全てのActivityで継承)
 */
abstract class ColoplActivity extends Activity {
	protected Handler handler = new Handler();
	private Config config;
	private AppConfig appConfig;

	protected Dialog dialog;
	protected TextView dialogMessage;
	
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
		this.showProgressDialog(message, true);
	}
	
	/**
	 * Progress dialogの表示
	 * 
	 * @param メッセージ
	 * @param cancelable on / off
	 */
	protected void showProgressDialog(String message, boolean cancelable) {
	    dialog = new Dialog(this, R.style.Dialog);
	    dialog.setCancelable(cancelable);
	    dialog.setContentView(R.layout.custom_progress_dialog);
        //message変更
	    dialogMessage = (TextView) dialog.findViewById(R.id.progressDialogMessage);
	    dialogMessage.setText(message);
	    dialog.show();
	}

	/**
	 * Progress dialogを消す
	 */
	protected void dismissProgressDialog() {
		handler.post(new Runnable() {
			@Override
			public void run() {
				if (dialog != null && dialog.isShowing()) {
					dialog.dismiss();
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
