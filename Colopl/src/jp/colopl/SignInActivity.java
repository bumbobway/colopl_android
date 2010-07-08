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

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.sign_in);
		user = User.getInstance();

		// ログインボタン押下時
		final EditText username = (EditText)this.findViewById(R.id.username);
		final EditText password = (EditText)this.findViewById(R.id.password);
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String name = username.getText().toString();
				String pass = password.getText().toString();

				Validator validator = new Validator(SignInActivity.this);
				validator.validatesUsername(name);
				validator.validatesPassword(pass);
				if (validator.countErrors() > 0) {
					toast(validator.getErrorMessages());
				} else {
					try {
						if (!setCookie(name, pass) || !user.setColony()) {
							toast(getString(R.string.system_error_occurred));
						} else {
							Intent intent = new Intent(SignInActivity.this, MainActivity.class);
							intent.putExtra("url", String.format(Config.url.home, user.getId(), user.getUid()));
							startActivity(intent); 
							finish();
						}
					} catch (ServerException e) {
						toast(getString(R.string.server_connection_error));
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
		// ログイン情報をpost
		CookieSyncManager.createInstance(this);
		CookieManager.getInstance().removeAllCookie();
		List<NameValuePair> postData = new ArrayList<NameValuePair>(4);
		postData.add(new BasicNameValuePair("username", username));
		postData.add(new BasicNameValuePair("password", password));
		String contents = HTTP.post(Config.url.signIn, postData);

		// 認証結果取得
		try {
			JSONObject json = new JSONObject(contents);
			if (json != null && json.getString("result").equals("ok")) {
				String cookie = json.getString("token");
				if (cookie != null) {
					return cookie;
				} else {
					toast(getString(R.string.server_connection_error));
				}
			} else {
				toast(json.getString("msg").trim());
			}
		} catch(JSONException e) {
			toast(getString(R.string.system_error_occurred));
		}
		return null;
	}
}
