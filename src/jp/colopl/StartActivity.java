package jp.colopl;

import org.json.JSONException;
import org.json.JSONObject;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;

/**
 * アプリ起動時に実行するActivity
 */
public class StartActivity extends ColoplActivity {

	/**
	 * サーバーから設定情報の取得
	 * 
	 * @return 設定情報
	 */
	private JSONObject getSettings() {
		String settings = HTTP.get(Config.url.settings, null);
		if (settings != null) {
			try {
				return new JSONObject(settings);
			} catch(JSONException e) {
				// ignore
			}
		}
		return null;
	}

	/**
	 * AlertDialogでエラーメッセージを表示し、確認ボタン押下時にアプリを終了
	 * 
	 * @param msg エラーメッセージ
	 */
	private void errorDialog(String msg) {
		new AlertDialog.Builder(this)
			.setTitle(getString(R.string.error))
			.setMessage(msg)
			.setCancelable(true)
			.setNeutralButton(R.string.quit_app,
			  new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface dialog, int whichButton){
					finish();
				}
			}
		).show();
	}

    @Override
    public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		// ネットワークの接続確認
		ConnectivityManager con = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo net = con.getActiveNetworkInfo();
		if (net == null) {
			errorDialog(getString(R.string.network_error)+" (Code 4-1)"); return;
		} else if (net.isConnected() == false) {
			errorDialog(getString(R.string.network_error)+" (Code 4-2)"); return;
		}

		// 設定情報の取得
		JSONObject settings = null;
		for (int i=1; i<=3; i++) {
			settings = getSettings();
			if (settings == null) {
				if (i != 3) { try { Thread.sleep(500); } catch (Exception e) {} }
			} else {
				break;
			}
		}

		// 設定取得失敗
		if (settings == null || !Config.setConfig(settings)) {
			setContentView(R.layout.webview);
			String errorCode = (settings == null) ? " (Code 4-3)" : " (Code 4-4)";
			errorDialog(getString(R.string.server_connection_error)+errorCode);
			return;
		}

		// クッキーのセット（確実に永続化する為、ファイルに保存したクッキーの値を常に利用）
		User.createInstance(this);
		User user = User.getInstance();
		String cookie = user.getCookie();
		if (cookie != null) {
			setCookie(Config.cookie.domain, Config.cookie.name, cookie);
		}

		// 認証
		boolean signedIn = false;
		try { signedIn = cookie != null && user.setColony(); } catch(Exception e) {}
		if (signedIn) { // ログイン済み
			Intent intent = new Intent(StartActivity.this, MainActivity.class);
			intent.putExtra("url", String.format(Config.url.home, user.getId(), user.getUid()));
			startActivity(intent); 
		} else {        // ログインしていない
			startActivity(new Intent(this, AuthActivity.class));
		}

		finish();
	}
}
