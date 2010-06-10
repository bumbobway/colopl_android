package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONObject;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.widget.EditText;

/**
 * ログインActivity
 */
public class ColoplSignInActivity extends Activity {
	private SharedPreferences preferences;

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		preferences = getSharedPreferences("colopl", MODE_PRIVATE);
		setContentView(R.layout.sign_in);

		// ログインボタン押下時
		final EditText username = (EditText)this.findViewById(R.id.user_name);
		final EditText password = (EditText)this.findViewById(R.id.password);
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (setCookie(username.getText().toString(), password.getText().toString()) && setColony()) {
					Intent intent = new Intent(ColoplSignInActivity.this, ColoplMainActivity.class);
					intent.putExtra("url", String.format(ColoplConfig.url.home, ColoplConfig.user.id, ColoplConfig.user.uid));
					startActivity(intent); 
					finish();
				}
			}
		});

		// キャンセルボタン押下時
		this.findViewById(R.id.cancel).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				finish();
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
		if (preferences.getString("cookie", null) != null && ColoplUtil.getResult(ColoplConfig.url.isValidCookie)) {
			return true; // 既にvalidなcookieがセット済み
		}

		String cookie = getCookie(username, password);
		// 失敗
		if (cookie == null) {
			return false;
		// 成功
		} else {
			// クッキーをファイルに書き込んで永続化
			SharedPreferences.Editor editor = preferences.edit();
			editor.putString("cookie", cookie);
			editor.commit();

			// クッキーをセット
			CookieManager cookieManager = CookieManager.getInstance();
			String cookieString = ColoplConfig.cookie.name+"="+cookie+"; domain="+ColoplConfig.cookie.domain;
			cookieManager.setCookie(ColoplConfig.cookie.domain, cookieString); 
			CookieSyncManager.createInstance(this);
			CookieSyncManager.getInstance().sync();
			ColoplConfig.user.cookie = cookie;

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
	private String getCookie(String username, String password) {
		// Platform認証: ワンタイム・トークンの取得
		ColoplToken token = new ColoplToken(ColoplConfig.url.signInToken);
		if (token.getId() == null || token.getEncryptedToken() == null) { // 取得失敗
			ColoplUtil.alert(ColoplSignInActivity.this, getString(R.string.error),
							 getString(R.string.server_connection_error)+" (Code 2-1)");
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
		String contents = ColoplUtil.httpPost(ColoplConfig.url.signIn, postData);

		// Platform認証: 結果取得
		try {
			JSONObject obj = new JSONObject(contents);
			if (obj != null && obj.getString("result").equals("ok")) {
				String cookie = obj.getString("token");
				if (token != null) {
					return cookie;
				} else {
					ColoplUtil.alert(ColoplSignInActivity.this, getString(R.string.error),
									 getString(R.string.server_connection_error)+" (Code 2-2)");
				}
			} else {
				ColoplUtil.alert(ColoplSignInActivity.this,
								 getString(R.string.error), obj.getString("msg"));
			}
		} catch(Exception e) {
			ColoplUtil.alert(ColoplSignInActivity.this, getString(R.string.error),
							 getString(R.string.system_error_occurred)+" (Code 2-3)");
		}
		return null;
	}

	/**
	 * colony情報をサーバーから取得して、id, uidをセット
	 * 
	 * @return 結果
	 */
	private boolean setColony() {
		String cookie = ColoplConfig.cookie.name+"="+ColoplConfig.user.cookie;
		String contents = ColoplUtil.getContentsHttp(ColoplConfig.url.getColony, cookie);
		if (contents == null) {
			ColoplUtil.alert(ColoplSignInActivity.this, getString(R.string.error),
							 getString(R.string.server_connection_error)+" (Code 2-4)");
			return false;
		}

		try {
			JSONObject obj = new JSONObject(contents);
			if (obj != null && obj.getString("result").equals("ok")) {
				int id = obj.getInt("id");
				String uid = obj.getString("uid");
				if (id != 0 && uid != null) {
					SharedPreferences.Editor editor = preferences.edit();
					editor.putString("id",  String.valueOf(id));
					editor.putString("uid", uid);
					editor.commit();
					ColoplConfig.user.id  = id;
					ColoplConfig.user.uid = uid;
					return true;
				}
			} else {
				ColoplUtil.alert(ColoplSignInActivity.this, getString(R.string.error),
								 getString(R.string.system_error_occurred)+" (Code 2-5)");
			}
		} catch(Exception e) {
			ColoplUtil.alert(ColoplSignInActivity.this, getString(R.string.error),
							 getString(R.string.system_error_occurred)+" (Code 2-6)");
		}
		return false;
	}
}
