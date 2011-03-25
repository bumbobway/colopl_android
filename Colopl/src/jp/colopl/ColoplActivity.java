package jp.colopl;

import jp.colopl.config.AppConfig;
import jp.colopl.config.Config;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.WebView;
import android.widget.Toast;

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
	 * 引数のエラーコードを表示用に整形して返す
	 * 
	 * @param errorCode
	 */
	public String errorCode(String errorCode) {
		return String.format(getString(R.string.error_code), errorCode) + "\n";
	}

	/**
	 * Toastの表示
	 * 
	 * @param message
	 *            メッセージ
	 */
	public void toast(final String message) {
		handler.post(new Runnable() {
			@Override
			public void run() {
				Toast.makeText(ColoplActivity.this, message, Toast.LENGTH_LONG)
						.show();
			}
		});
	}

	/**
	 * Alertダイアログの表示
	 * 
	 * @param title
	 *            タイトル
	 * @param message
	 *            メッセージ
	 */
	public void showAlert(final int titleId, final int messageId) {
		handler.post(new Runnable() {
			@Override
			public void run() {
				new AlertDialog.Builder(ColoplActivity.this)
						.setTitle(getString(titleId))
						.setMessage(getString(messageId))
						.setIcon(R.drawable.error_dog)
						.setCancelable(true)
						.setNeutralButton(android.R.string.ok,
								new DialogInterface.OnClickListener() {
									@Override
									public void onClick(DialogInterface dialog,
											int whichButton) {
									}
								}).show();
			}
		});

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
	 * viewにソフトウェアキーボードを表示
	 * 
	 * @param view
	 */
	public void showSoftInput(View view) {
		InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
		im.showSoftInput(view, 0);
	}

	/**
	 * ソフトウェアキーボードを画面から取り除く
	 * 
	 * @param view
	 */
	public void hideSoftInput(View view) {
		InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
		im.hideSoftInputFromWindow(view.getWindowToken(), 0);
	}

	/**
	 * デバイスがエミュレーターかどうかを判定
	 * 
	 * @return true if the current device is an emulator and false otherwise
	 */
	public static boolean isEmulator() {
		return (Build.PRODUCT.equals("sdk") || Build.PRODUCT
				.equals("google_sdk"));
	}

	/**
	 * JSON配列形式のエラーメッセージを文字列に整形して返す before: ["msg1", "msg2", "msg3"] after :
	 * "msg1\nmsg2\nmsg3"
	 * 
	 * @param msgs
	 *            JSON配列形式のエラーメッセージ
	 * @return 文字列として整形したエラーメッセージ
	 */
	public String getMessages(String msgs) {
		int len = msgs.length();
		if (len <= 4)
			return null;

		if (!msgs.substring(0, 2).equals("[\"")
				|| !msgs.substring(len - 2, len).equals("\"]")) {
			return null;
		}

		String messages = "";
		for (String m : msgs.substring(1, msgs.length() - 1).split(",")) {
			m = m.trim();
			messages += m.substring(1, m.length() - 1) + "\n";
		}
		return messages.trim();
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

	/**
	 * ネットワークに接続されているかどうかをboolで返す
	 * 
	 * @return true if network is connected and false otherwise
	 */
	protected boolean networkIsConnected() {
		ConnectivityManager con = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo net = con.getActiveNetworkInfo();
		return (net != null && net.isConnected());
	}

	/**
	 * 疑似ロケーション許可設定が有効かどうかをboolで返す
	 * 
	 * @return 疑似ロケーション許可設定が有効かどうか
	 */
	public boolean allowMockLocation() {
		return (Settings.Secure.getInt(getContentResolver(),
				Settings.Secure.ALLOW_MOCK_LOCATION, 0) == 1);
	}

	public boolean isAUDevice() {
		WebView webView = new WebView(this);
		String agentString = webView.getSettings().getUserAgentString();
		return agentString.matches(".*IS[0-9]{2}.*");
	}
	
	public int getVersionCode(){
		int versionCode = 0;
		String packegeName = getPackageName();
		try {
			versionCode = getPackageManager().getPackageInfo(packegeName, PackageManager.GET_META_DATA).versionCode;
		} catch (NameNotFoundException e) {
		}
		return versionCode;
	}

}
