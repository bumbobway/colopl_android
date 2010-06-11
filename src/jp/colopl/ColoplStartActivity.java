package jp.colopl;

import org.json.JSONObject;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * アプリ起動時に実行するActivity
 */
public class ColoplStartActivity extends Activity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		// 設定情報の取得
		JSONObject settings = null;
		for (int i=1; i<=5; i++) {
			settings = ColoplUtil.getSettings();
			if (settings == null) {
				if (i != 5) { try { Thread.sleep(100); } catch (Exception e) {} }
			} else {
				break;
			}
		}

		// 設定取得失敗
		if (settings == null || !ColoplConfig.setConfig(settings)) {
			setContentView(R.layout.webview);
			ColoplUtil.alert(this, getString(R.string.error), getString(R.string.server_connection_error)+" (Code 4-1)");
			return;
		}

		// 認証
		ColoplUser.createInstance(this);
		ColoplUser user = ColoplUser.getInstance();
		if (user.isSignedIn()) {
			Intent intent = new Intent(ColoplStartActivity.this, ColoplMainActivity.class);
			intent.putExtra("url", String.format(ColoplConfig.url.home, user.getId(), user.getUid()));
			startActivity(intent); 
		} else {
			startActivity(new Intent(this, ColoplAuthActivity.class));
		}

		finish();
	}
}
