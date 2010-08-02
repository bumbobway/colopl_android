package jp.colopl;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.widget.Toast;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.app.ProgressDialog;

/**
 * アプリ共通の抽象化Activityクラス (全てのActivityで継承)
 */
abstract class ColoplActivity extends Activity {
	protected Context self;
	protected Handler handler = new Handler();
	protected ProgressDialog progressDialog;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		self = this.getApplicationContext();
	}

	@Override
	public void onResume() {
		super.onResume();
		// resume時にrequest timeを指定しないと、アイドル状態からの
		// 復帰時にrequest timeがexpireすることがある
		if (Config.cookie.domain != null) {
			setCookie(Config.cookie.domain, Config.token.name, Config.token.generate());
		}
	}

	/**
	 * Toastの表示
	 * 
	 * @param message メッセージ
	 */
	public void toast(final String message) {
		handler.post(new Runnable() {
			@Override
			public void run() {
				Toast.makeText(self, message, Toast.LENGTH_LONG).show();
			}
		});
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
			String cookie = cookies[i].trim();
			if (cookie.startsWith(name+"=")) {
				return cookie.substring(name.length()+1);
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
		String cookieString = name+"="+value+"; path=/;";
		CookieSyncManager.createInstance(self);
		cookieManager.setCookie(domain, cookieString); 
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

	/**
	 * デバイスがエミュレーターかどうかを判定
	 * 
	 * @return true if the current device is an emulator and false otherwise
	 */
	public static boolean isEmulator() {
		return (Build.PRODUCT.equals("sdk") || Build.PRODUCT.equals("google_sdk"));
	}

	/**
	 * JSON配列形式のエラーメッセージを文字列に整形して返す
	 * before: ["msg1", "msg2", "msg3"]
	 * after : "msg1\nmsg2\nmsg3"
	 * 
	 * @param msgs JSON配列形式のエラーメッセージ
	 * @return 文字列として整形したエラーメッセージ
	 */
	public String getMessages(String msgs) {
		int len = msgs.length();
		if (len <= 4) return null;

		if (!msgs.substring(0, 2).equals("[\"") || !msgs.substring(len-2, len).equals("\"]")) {
			return null;
		}

		 String messages = "";
		 for (String m : msgs.substring(1, msgs.length()-1).split(",")) {
			 m = m.trim();
			 messages += m.substring(1, m.length()-1)+"\n";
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
}
