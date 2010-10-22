package jp.colopl;

import java.util.ArrayList;
import java.util.List;

import jp.colopl.config.Validator;
import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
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

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.sign_in);

		// ログインボタン押下時
		final EditText username = (EditText)findViewById(R.id.username);
		final EditText password = (EditText)findViewById(R.id.password);
		findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String name = username.getText().toString().replaceAll(" ", ""); // 文字列中の全空白文字を置換したいので、trimでは不十分
				String pass = password.getText().toString().trim();

				Validator validator = new Validator(SignInActivity.this);
				validator.validatesUsername(name);
				validator.validatesPassword(pass);
				if (!networkIsConnected()) {
					toast(errorCode("5-1")+getString(R.string.network_error_occurred));
				} else if (validator.countErrors() > 0) {
					toast(validator.getErrorMessages());
				} else {
					showProgressDialog(getString(R.string.signing_in));
					new Thread(new SignInTask(name, pass)).start();
				}
			}
		});
		findViewById(R.id.forwordPassword).setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				startActivity(new Intent(SignInActivity.this, ContactUsActivity.class));
			}
		});
	}

	/**
	 * ログイン実行
	 */
	private class SignInTask implements Runnable {
		private String username, password;

		SignInTask(String username, String password) {
			this.username = username;
			this.password = password;
		}

		public void run() {
			try {
				if (!setValidSid(username, password)) {
					// setValidSid()内でエラーメッセージの表示まで行う為、ここでは何もしない
				} else if (!requestToGetColony()) {
					toast(errorCode("5-2")+getString(R.string.system_error_occurred));
				} else {
					Intent intent = new Intent(SignInActivity.this, MainActivity.class);
					intent.putExtra("url", getConfig().getUrlOfTop());
					startActivity(intent);
					setResult(RESULT_OK, new Intent());
					finish();
				}
			} catch (ServerException e) {
				toast(errorCode("5-3")+getString(R.string.server_connection_error_occurred));
			} finally {
				dismissProgressDialog();
			}
		}
	}

	/**
	 * validなSession IDをセットして、認証結果を返す
	 * 
	 * @param  username ユーザー名
	 * @param  password パスワード
	 * @return 結果
	 */
	private boolean setValidSid(String username, String password) {
		String sid = this.getSid(username, password);

		if (sid == null) {
			return false;
		} else {
			getConfig().getSession().setSid(sid);
			setCookie(getConfig().getCookieDomain(), getConfig().getSession().getName(), sid);
			return true;
		}
	}

	/**
	 * 引数のusernameとpasswordでPlatform認証を行い、成功時にSession IDを返す
	 * 
	 * @param  username ユーザー名
	 * @param  password パスワード
	 * @return Session ID
	 */
	public String getSid(String username, String password) {
		// ログイン情報をpost
		CookieSyncManager.createInstance(SignInActivity.this);
		CookieManager.getInstance().removeAllCookie();
		List<NameValuePair> postData = new ArrayList<NameValuePair>(4);
		postData.add(new BasicNameValuePair("username", username));
		postData.add(new BasicNameValuePair("password", password));
		String response = HTTP.post(getConfig().getUrlOfSignIn(), postData, null);

		// 認証結果取得
		try {
			JSONObject json = new JSONObject(response);
			if (json.getString("result").equals("ok")) {
				String sid = json.getString("token");
				if (sid != null) {
					return sid;
				} else {
					toast(errorCode("5-4")+getString(R.string.system_error_occurred));
				}
			} else {
				toast(json.getString("msg").trim());
			}
		} catch(Exception e) {
			sendError(response, e);
			toast(errorCode("5-5")+getString(R.string.system_error_occurred));
		}
		return null;
	}
}
