package jp.colopl;

import java.util.ArrayList;
import java.util.List;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONObject;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.widget.Toast;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.app.ProgressDialog;

/**
 * アプリ共通の抽象化Activityクラス (全てのActivityで継承)
 */
abstract class ColoplActivity extends Activity {
	protected Handler handler = new Handler();
	protected ProgressDialog progressDialog;
	private Config config;
	
	protected Config getConfig() {
		return config;
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		// 必ずgetApplicationContextの戻り値を渡すことメモリリークやマルチスレッド環境でのヌルポ防止のため
		config = new Config(this.getApplicationContext());
	}

	@Override
	public void onResume() {
		super.onResume();
		// クッキーにリクエスト時間をセット
		// （リクエスト時間を出来る限り最新に保つ念の為。）
		if (getConfig().getCookieDomain() != null) {
			setCookie(getConfig().getCookieDomain(), getConfig().getTokenName(), getConfig().generateToken());
		}
	}

	/**
	 * 引数のエラーコードを表示用に整形して返す
	 * 
	 * @param errorCode
	 */
	public String errorCode(String errorCode) {
		return String.format(getString(R.string.error_code), errorCode)+"\n";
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
				Toast.makeText(ColoplActivity.this, message, Toast.LENGTH_LONG).show();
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
		CookieSyncManager.createInstance(this);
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

	/**
	 * ネットワークに接続されているかどうかをboolで返す
	 * 
	 * @return true if network is connected and false otherwise
	 */
	protected boolean networkIsConnected() {
		ConnectivityManager con = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo net = con.getActiveNetworkInfo();
		return (net != null && net.isConnected());
	}

	/**
	 * 疑似ロケーション許可設定が有効かどうかをboolで返す
	 * 
	 * @return 疑似ロケーション許可設定が有効かどうか
	 */
	public boolean allowMockLocation() {
		return (Settings.Secure.getInt(getContentResolver(), Settings.Secure.ALLOW_MOCK_LOCATION, 0) == 1);
	}
	
	/**
	 * 発生したエラーの内容をサーバに送る
	 * @param response サーバで発生したエラー情報
	 * @param exception クライアントで発生した例外情報
	 */
	protected void sendError(String response, Exception exception) {
		List<NameValuePair> postData = new ArrayList<NameValuePair>(4);
		postData.add(new BasicNameValuePair("url", ""));
		postData.add(new BasicNameValuePair("message", response));
		postData.add(new BasicNameValuePair("exception", exception.toString()));
		postData.add(new BasicNameValuePair("version", getVersionNumber()));
		HTTP.post(Config.URL_SEND_ERROR, postData, null);
	}
	
	/**
	 * アプリのバージョン番号を取得する
	 * @return アプリのバージョン番号
	 */
	private String getVersionNumber(){
    	String versionName = "Version:";
    	PackageManager pm = this.getApplicationContext().getPackageManager();
    	try {
    		PackageInfo info = pm.getPackageInfo(this.getApplicationContext().getPackageName(), PackageManager.GET_META_DATA);
    		versionName += info.versionName;
    	} catch (NameNotFoundException e) {
    		versionName += "-1";
    	}
    	return versionName;
    }
	
	/**
	 * コロニーのセット
	 * 
	 * @param  param URLに付与するGETパラメーター
	 * @return true:成功 / false:失敗
	 */
	public boolean requestToGetColony() throws ServerException {
		String cookie = getConfig().getSession().getName() + "=" + getConfig().getSession().getSid();
		String contents = HTTP.get(getConfig().getUrlOfGetColony(), cookie);
		if (contents == null) {
			throw new ServerException();
		}

		try {
			JSONObject json = new JSONObject(contents);
			if (json != null && json.getString("result").equals("ok")) {
				int id = json.getInt("id");
				String uid = json.getString("uid");
				if (id != 0 && uid != null) {
					getConfig().getColony().setId(id);
					getConfig().getColony().setUid(uid);
					return true;
				}
			} else {
				return false; // Platformにログインしていない
			}
		} catch(Exception e) {
			throw new ServerException();
		}
		return false;
	}
}
