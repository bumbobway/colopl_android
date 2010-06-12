package jp.colopl;

import org.json.JSONObject;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * アプリ起動時に実行するActivity
 */
public class StartActivity extends Activity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		// 設定情報の取得
		JSONObject settings = null;
		for (int i=1; i<=3; i++) {
			settings = Util.getSettings();
			if (settings == null) {
				if (i != 3) { try { Thread.sleep(500); } catch (Exception e) {} }
			} else {
				break;
			}
		}

		// 設定取得失敗
		if (settings == null || !Config.setConfig(settings)) {
			setContentView(R.layout.webview);
			String errorCode = (settings == null) ? " (Code 4-1)" : " (Code 4-2)";
			Util.alert(this, getString(R.string.error), getString(R.string.server_connection_error)+errorCode);
			return;
		}

		// クッキーのセット（確実に永続化をする為、ファイルに保存したクッキーの値を常に利用）
		User.createInstance(this);
		User user = User.getInstance();
		String cookie = user.getCookie();
		if (cookie != null) {
			Util.setCookie(this, Config.cookie.domain, Config.cookie.name, cookie);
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
