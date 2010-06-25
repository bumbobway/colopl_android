package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONException;
import org.json.JSONObject;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.widget.EditText;

/**
 * ログインActivity
 */
public class SignInActivity extends ColoplActivity {

	User user;

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.sign_in);
		user = User.getInstance();

		// ログインボタン押下時
		final EditText username = (EditText)this.findViewById(R.id.user_name);
		final EditText password = (EditText)this.findViewById(R.id.password);
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String name = username.getText().toString();
				String pass = password.getText().toString();

				if (name.length() == 0) {           // ユーザー名が未入力
					alert(getString(R.string.error), getString(R.string.username_cannot_be_empty));
					return;
				} else if (pass.length() == 0) {    // パスワードが未入力
					alert(getString(R.string.error), getString(R.string.password_cannot_be_empty));
					return;
				} else if (setCookie(name, pass)) { // サーバーにログイン情報の送信
					try {
						if (!user.setColony()) {
							alert(getString(R.string.error), getString(R.string.system_error_occurred)+" (Code 2-1)");
						} else {
							Intent intent = new Intent(SignInActivity.this, MainActivity.class);
							intent.putExtra("url", String.format(Config.url.home, user.getId(), user.getUid()));
							startActivity(intent); 
							finish();
						}
					} catch (ServerException e) {
						alert(getString(R.string.error), getString(R.string.server_connection_error)+" (Code 2-2)");
					}
				}
			}
		});
	}

	/**
	 * validなcookieをセットして、結果を返す
	 * 
	 * @param  username ユーザー名
	 * @param  password パスワード
	 * @return 結果
	 */
	private boolean setCookie(String username, String password) {
		if (user.getCookie() != null) {
			try {
				JSONObject obj = new JSONObject(HTTP.get(Config.url.isValidCookie, null));
				if (obj != null && obj.getString("result").equals("ok")) {
					return true; // 既にvalidなcookieがセット済み
				}
			} catch(JSONException e) {
			}
		}

		String cookie = getCookie(username, password);
		// 失敗
		if (cookie == null) {
			return false;
		// 成功
		} else {
			user.setCookie(cookie);
			super.setCookie(Config.cookie.domain, Config.cookie.name, cookie);
			return true;
		}
	}

	/**
	 * 引数のusernameとpasswordでPlatform認証を行い、成功時にログインクッキーの値を返す
	 * 
	 * @param  username ユーザー名
	 * @param  password パスワード
	 * @return ログインクッキーの値
	 */
	public String getCookie(String username, String password) {
		// Platform認証: ワンタイム・トークンの取得
		Token token = new Token(Config.url.signInToken);
		if (token.getId() == null || token.getEncryptedToken() == null) { // 取得失敗
			alert(getString(R.string.error), getString(R.string.server_connection_error)+" (Code 2-3)");
			return null;
		}

		// Platform認証: ログイン情報をpost
		CookieSyncManager.createInstance(this);
		CookieManager.getInstance().removeAllCookie();
		List<NameValuePair> postData = new ArrayList<NameValuePair>(4);
		postData.add(new BasicNameValuePair("username", username));
		postData.add(new BasicNameValuePair("password", password));
		postData.add(new BasicNameValuePair("encrypted", token.getEncryptedToken()));
		postData.add(new BasicNameValuePair("tokenId",  token.getId()));
		String contents = HTTP.post(Config.url.signIn, postData);

		// Platform認証: 結果取得
		try {
			JSONObject obj = new JSONObject(contents);
			if (obj != null && obj.getString("result").equals("ok")) {
				String cookie = obj.getString("token");
				if (token != null) {
					return cookie;
				} else {
					alert(getString(R.string.error), getString(R.string.server_connection_error)+" (Code 2-4)");
				}
			} else {
				alert(getString(R.string.error), obj.getString("msg"));
			}
		} catch(JSONException e) {
			alert(getString(R.string.error), getString(R.string.system_error_occurred)+" (Code 2-5)");
		}
		return null;
	}
}
