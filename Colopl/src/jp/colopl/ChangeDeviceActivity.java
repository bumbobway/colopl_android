package jp.colopl;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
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
	private List<NameValuePair> postData;

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.change_device);

		// 送信ボタン押下時
		final EditText input = (EditText)findViewById(R.id.url);
		findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String url = input.getText().toString();
				if (url == null || !url.startsWith(Config.url.changeDeviceStartsWith)) {
					toast(getString(R.string.invalid_change_device_url));
				} else {
					ticket     = getParameter(url, "t");
					platformId = getParameter(url, "p");

					if (!networkIsConnected()) {
						toast(getString(R.string.network_error_occurred));
					} else if (ticket == null || platformId == null) {
						toast(getString(R.string.invalid_change_device_url));
					} else {
						showProgressDialog(getString(R.string.loading));
						new Thread(new TicketValidationTask()).start();
					}
				}
			}
		});
	}

	/**
	 * 機種変更チケットがvalidかどうかをサーバーに問い合わせるタスク
	 */
	private class TicketValidationTask implements Runnable {
		public void run() {
			List<NameValuePair> postData = new ArrayList<NameValuePair>(2);
			postData.add(new BasicNameValuePair("ticket", ticket));
			postData.add(new BasicNameValuePair("id", platformId));

			try {
				String response = HTTP.post(Config.url.isValidTicket, postData, null);
				JSONObject json = new JSONObject(response);
				if (json == null) {
					toast(getString(R.string.server_connection_error_occurred));
				} else if (!json.getString("ticket").equals("valid")) {
					toast(getString(R.string.invalid_change_device_url));
				} else {
					final String password = json.getString("password"); 
					handler.post(new Runnable() {
						@Override
						public void run() {
							if (password.equals("set")) {
								confirmPassword();
							} else {
								editAccountSettings();
							}
						}
					});
				}
			} catch(Exception e) {
				toast(getString(R.string.server_connection_error_occurred));
			} finally {
				dismissProgressDialog();
			}
		}
	}

	// パスワードの確認
	private void confirmPassword() {
		setContentView(R.layout.confirm_password);
		final EditText _password = (EditText)findViewById(R.id.password);
		
		// 送信ボタン押下時
		findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String password = _password.getText().toString();

				Validator validator = new Validator(app);
				validator.validatesPassword(password);
				if (!networkIsConnected()) {
					toast(getString(R.string.network_error_occurred));
				} else if (validator.countErrors() > 0) {
					toast(validator.getErrorMessages());
				} else {
					postData = new ArrayList<NameValuePair>(3);
					postData.add(new BasicNameValuePair("ticket",   ticket));
					postData.add(new BasicNameValuePair("id",       platformId));
					postData.add(new BasicNameValuePair("password", password));
					showProgressDialog(getString(R.string.loading));
					new Thread(new Runnable() {
						@Override
						public void run() {
							handleServerResponse(HTTP.post(Config.url.changeDeviceWithoutSettings, postData, null));
						}
					}).start();
				}
			}
		});
	}

	/**
	 * アカウント設定フォーム用のValidatorを返す
	 * 
	 * @param username  ユーザー名
	 * @param password  パスワード
	 * @param password2 パスワード（確認）
	 * @param question  秘密の質問
	 * @param answer    答え
	 */
	public Validator getValidator(String username, String password, String password2, String question, String answer) {
		Validator validator = new Validator(app);
		validator.validatesUsername(username);
		validator.validatesPassword(password);
		validator.validatesPresenceOf(question,  getString(R.string.question));
		validator.validatesPresenceOf(answer,    getString(R.string.answer));
		validator.validatesMaxLengthOf(question, 64, getString(R.string.question));
		validator.validatesMaxLengthOf(answer,   64, getString(R.string.answer));
		validator.validatesConfirmationOf(password, password2, getString(R.string.password));
		return validator;
	}

	// ユーザー名、アカウント、秘密の質問の設定
	private void editAccountSettings() {
		setContentView(R.layout.edit_account);
		final EditText _username  = (EditText)findViewById(R.id.username);
		final EditText _password  = (EditText)findViewById(R.id.password);
		final EditText _password2 = (EditText)findViewById(R.id.password_confirm);
		final EditText _question  = (EditText)findViewById(R.id.question);
		final EditText _answer    = (EditText)findViewById(R.id.answer);

		// 送信ボタン押下時
		findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String username  = _username.getText().toString();
				String password  = _password.getText().toString();
				String password2 = _password2.getText().toString();
				String question  = _question.getText().toString();
				String answer    =   _answer.getText().toString();

				Validator validator = getValidator(username, password, password2, question, answer);
				if (!networkIsConnected()) {
					toast(getString(R.string.network_error_occurred));
				} else if (validator.countErrors() > 0) {
					toast(validator.getErrorMessages());
				} else {
					postData = new ArrayList<NameValuePair>(6);
					postData.add(new BasicNameValuePair("ticket",   ticket));
					postData.add(new BasicNameValuePair("id",       platformId));
					postData.add(new BasicNameValuePair("username", username));
					postData.add(new BasicNameValuePair("password", password));
					postData.add(new BasicNameValuePair("question", question));
					postData.add(new BasicNameValuePair("answer",   answer));
					showProgressDialog(getString(R.string.loading));
					new Thread(new Runnable() {
						@Override
						public void run() {
							handleServerResponse(HTTP.post(Config.url.changeDeviceWithSettings, postData, null));
						}
					}).start();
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
			// ignore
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
		String sid = null;
		try {
			JSONObject json = new JSONObject(response);
			succeed = (json.getString("result").equals("ok") && json.getString("sid") != null);
			if (!succeed) {
				errorMsgs = getMessages(json.getString("msgs"));
			} else {
				sid = json.getString("sid");
			}
		} catch(Exception e) {
			// ignore
		} finally {
			dismissProgressDialog();
		}

		if (succeed != true) {
			toast((errorMsgs == null) ? getString(R.string.system_error_occurred) : errorMsgs);
		} else {
			User user = User.getInstance();
			user.setSid(sid);
			setCookie(Config.cookie.domain, Config.session.name, sid);
			try {
				if (!user.setColony()) {
					toast(getString(R.string.system_error_occurred));
				} else {
					Intent intent = new Intent(app, MainActivity.class);
					intent.putExtra("url", user.addParameters(Config.url.top));
					startActivity(intent); 
					setResult(RESULT_OK, new Intent());
					finish();
				}
			} catch (ServerException e) {
				toast(getString(R.string.system_error_occurred));
			}
		}
	}
}
