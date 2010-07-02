package jp.colopl;

import java.net.URL;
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
import android.widget.EditText;

/**
 * 機種変更Activity
 */
public class ChangeDeviceActivity extends ColoplActivity {
	private String ticket;
	private String platformId;

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.change_device);

		// 送信ボタン押下時
		final EditText input = (EditText)this.findViewById(R.id.url);
		// TODO: @tmp
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String url = input.getText().toString();
				if (!url.startsWith(Config.url.isValidTicket)) {
					alert(getString(R.string.error), getString(R.string.invalid_change_device_url)+" (Code 0-1)");
				} else {
					ticket     = getParameter(url, "t");
					platformId = getParameter(url, "p");
					if (ticket == null || platformId == null) {
						alert(getString(R.string.error), getString(R.string.invalid_change_device_url)+" (Code 0-2)");
					} else {
						List<NameValuePair> postData = new ArrayList<NameValuePair>(2);
						postData.add(new BasicNameValuePair("ticket", ticket));
						postData.add(new BasicNameValuePair("id", platformId));

						try {
							JSONObject json = new JSONObject(HTTP.post(url, postData));
							if (json == null) {
								alert(getString(R.string.error), getString(R.string.server_connection_error)+" (Code 0-3)");
							} else if (!json.getString("ticket").equals("valid")) {
								alert(getString(R.string.error), getString(R.string.invalid_change_device_url)+" (Code 0-4)");
							} else {
								if (json.getString("password").equals("set")) {
									confirmPassword();
								} else {
									editAccountSettings();
								}
							}
						} catch(JSONException e) {
							alert(getString(R.string.error), getString(R.string.server_connection_error)+" (Code 0-5)");
						}
					}
				}
			}
		});
	}

	// パスワードの確認
	private void confirmPassword() {
		setContentView(R.layout.confirm_password);
		final EditText _password = (EditText)this.findViewById(R.id.password);
		
		// 送信ボタン押下時
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String password = _password.getText().toString();

				Validator validator = new Validator(ChangeDeviceActivity.this);
				validator.validates_presence_of(password, getString(R.string.password));
				validator.validates_format_of(password, Validator.ALNUM, getString(R.string.password));
				validator.validates_length_of(password, 5, 16, getString(R.string.password));

				if (validator.countErrors() > 0) {
					alert(getString(R.string.error), validator.getErrorMessages()+" (Code 0-6)");
				} else {
					List<NameValuePair> postData = new ArrayList<NameValuePair>(3);
					postData.add(new BasicNameValuePair("ticket",   ticket));
					postData.add(new BasicNameValuePair("id",       platformId));
					postData.add(new BasicNameValuePair("password", password));
					handleServerResponse(HTTP.post(Config.url.changeDeviceWithoutSettings, postData));
				}
			}
		});
	}

	// ユーザー名、アカウント、秘密の質問の設定
	private void editAccountSettings() {
		setContentView(R.layout.edit_account);
		final EditText _username  = (EditText)this.findViewById(R.id.username);
		final EditText _password  = (EditText)this.findViewById(R.id.password);
		final EditText _password2 = (EditText)this.findViewById(R.id.password_confirm);
		final EditText _question  = (EditText)this.findViewById(R.id.question);
		final EditText _answer    = (EditText)this.findViewById(R.id.answer);

		// 送信ボタン押下時
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String username  = _username.getText().toString();
				String password  = _password.getText().toString();
				String password2 = _password2.getText().toString();
				String question  = _question.getText().toString();
				String answer    =   _answer.getText().toString();

				Validator validator = new Validator(ChangeDeviceActivity.this);
				validator.validates_presence_of(username,  getString(R.string.username));
				validator.validates_presence_of(password,  getString(R.string.password));
				validator.validates_presence_of(password2, getString(R.string.password_confirm));
				validator.validates_presence_of(question,  getString(R.string.question));
				validator.validates_presence_of(answer,    getString(R.string.answer));
				validator.validates_format_of(username, Validator.ALNUM, getString(R.string.username));
				validator.validates_format_of(password, Validator.ALNUM, getString(R.string.password));
				validator.validates_length_of(username, 5, 16, getString(R.string.username));
				validator.validates_length_of(password, 5, 16, getString(R.string.password));
				validator.validates_max_length_of(question, 64, getString(R.string.question));
				validator.validates_max_length_of(answer,   64, getString(R.string.answer));
				validator.validates_confirmation_of(password, password2, getString(R.string.password));

				if (validator.countErrors() > 0) {
					alert(getString(R.string.error), validator.getErrorMessages()+" (Code 0-7)");
				} else {
					List<NameValuePair> postData = new ArrayList<NameValuePair>(6);
					postData.add(new BasicNameValuePair("ticket",   ticket));
					postData.add(new BasicNameValuePair("id",       platformId));
					postData.add(new BasicNameValuePair("username", username));
					postData.add(new BasicNameValuePair("password", password));
					postData.add(new BasicNameValuePair("question", question));
					postData.add(new BasicNameValuePair("answer",   answer));
					handleServerResponse(HTTP.post(Config.url.changeDeviceWithSettings, postData));
				}
			}
		});
	}

	/**
	 * 引数のURLからnameに該当するパラメーターの値を返す
	 *   
	 * @param url URL
	 * @param name パラメーター名
	 * @return パラメーターの値
	 */
	private static String getParameter(String url, String name) {
		try {
			String query = new URL(url).getQuery();
			for (String param : query.split("&")) {
				if (param.startsWith(name+"=")) {
					return param.substring(name.length()+1); 
				}
			}
		} catch (Exception e) {
		}
		return null;
	}

	/**
	 * 機種変更リクエストをサーバーに送信後、リスポンスに応じた処理を行う
	 *   
	 * @param response サーバーリスポンス
	 */
	public void handleServerResponse(String response) {
		Boolean succeed = false;
		String errorMsgs = "";
		String cookie = null;
		try {
			JSONObject json = new JSONObject(response);
			cookie   =  json.getString("cookie");
			succeed  = (json.getString("result").equals("ok") && cookie != null);
			if (!succeed) {
				String msgs = json.getString("msgs");
				for (String m : msgs.substring(1, msgs.length()-1).split(",")) {
					m = m.trim();
					errorMsgs += m.substring(1, m.length()-1)+"\n";
				}
			}
		} catch(JSONException e) {
			// ignore
		}

		if (succeed != true) {
			if (errorMsgs == null) { errorMsgs = getString(R.string.system_error_occurred)+" (Code 0-8)"; }
			alert(getString(R.string.error), errorMsgs);
		} else {
			User user = User.getInstance();
			user.setCookie(cookie);
			try {
				if (!user.setColony()) {
					alert(getString(R.string.error), getString(R.string.system_error_occurred)+" (Code 0-9)");
				} else {
					alert(getString(R.string.signed_up), getString(R.string.welcome_to_colopl)+" (Code 0-10)");
					finish();
					Intent intent = new Intent(ChangeDeviceActivity.this, MainActivity.class);
					intent.putExtra("url", String.format(Config.url.home, user.getId(), user.getUid()));
					startActivity(intent); 
				}
			} catch (ServerException e) {
				alert(getString(R.string.error), getString(R.string.system_error_occurred)+" (Code 0-11)");
			}
		}
	}
}
