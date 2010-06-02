package jp.colopl;

import android.app.Activity;
import android.os.Bundle;

/**
 * 新規登録Activity
 */
public class ColoplSignUpActivity extends Activity {

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		// ワンタイム・トークンの取得
		ColoplToken token = new ColoplToken(ColoplConfig.url.signUpToken);
		if (token.getId() == null || token.getEncryptedToken() == null) { // 取得失敗
			ColoplUtil.alert(ColoplSignUpActivity.this, getString(R.string.error), getString(R.string.server_connection_error)+" (Code 4-1)");
			return;
		}

		// 新規登録画面を表示
		Thread.sleep(100); // memcashの反映を少し待つ
		String url = ColoplConfig.url.signUp+"?id="+token.getId()+"&token="+token.getEncryptedToken();
		ColoplUtil.loadWebView(ColoplSignUpActivity.this, url);
	}
}
