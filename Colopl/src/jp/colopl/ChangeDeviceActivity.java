package jp.colopl;

import java.net.URL;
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
import android.widget.EditText;

/**
 * 機種変更Activity
 */
public class ChangeDeviceActivity extends ColoplActivity {
	private String ticket;
	private String platformId;
	private String username;
	private String question;
	private String answer;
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
				if (url == null || !url.startsWith(getConfig().getUrlOfChangeDeviceStartsWith())) {
					toast(errorCode("2-1")+getString(R.string.invalid_change_device_url));
				} else {
					ticket     = getParameter(url, "t");
					platformId = getParameter(url, "p");

					if (!networkIsConnected()) {
						toast(errorCode("2-2")+getString(R.string.network_error_occurred));
					} else if (ticket == null || platformId == null) {
						toast(errorCode("2-3")+getString(R.string.invalid_change_device_url));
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
			String response = HTTP.post(getConfig().getUrlOfIsValidTicket(), postData, null);
			
			try {
				JSONObject json = new JSONObject(response);
				if (!json.getString("ticket").equals("valid")) {
					toast(errorCode("2-5")+getString(R.string.invalid_change_device_url));
				} else {
					final String password = json.getString("password");
					try { username = json.getString("username"); } catch(Exception e) {}
					try { question = json.getString("question"); } catch(Exception e) {}
					try { answer   = json.getString("answer");   } catch(Exception e) {}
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
				sendError(response, e);
				toast(errorCode("2-6")+getString(R.string.server_connection_error_occurred));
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
				String password = _password.getText().toString().trim();

				Validator validator = new Validator(ChangeDeviceActivity.this);
				validator.validatesPassword(password);
				if (!networkIsConnected()) {
					toast(errorCode("2-7")+getString(R.string.network_error_occurred));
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
							handleServerResponse(HTTP.post(getConfig().getUrlOfChangeDeviceWithoutSettings(), postData, null));
						}
					}).start();
				}
			}
		});
	}

	// ユーザー名、アカウント、秘密の質問の設定
	private void editAccountSettings() {
		final Boolean updateUsername = (username == null || username.indexOf(':') != -1);
		final Boolean updateQuestion =
			(question == null || answer == null || question.length() == 0 || answer.length() == 0);

		setContentView(R.layout.edit_account);
		final EditText _username = (EditText)findViewById(R.id.username);
		if (!updateUsername) _username.setText(username);
		_username.setEnabled(updateUsername);
		final EditText _password  = (EditText)findViewById(R.id.password);
		final EditText _password2 = (EditText)findViewById(R.id.password_confirm);
		final EditText _question  = (EditText)findViewById(R.id.question);
		final EditText _answer    = (EditText)findViewById(R.id.answer);
		int questionVisibility = updateQuestion ? View.VISIBLE : View.GONE;
		findViewById(R.id.question_label).setVisibility(questionVisibility);
		findViewById(R.id.answer_label).setVisibility(questionVisibility);
		_question.setVisibility(questionVisibility);
		_answer.setVisibility(questionVisibility);

		// 送信ボタン押下時
		findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (updateUsername) {
					username = _username.getText().toString().trim();
				}
				String password  = _password.getText().toString().trim();
				String password2 = _password2.getText().toString().trim();
				if (updateQuestion) {
					question = _question.getText().toString();
					answer   =  _answer.getText().toString();
				}

				Validator validator = new Validator(ChangeDeviceActivity.this);
				if (updateUsername) {
					validator.validatesUsername(username);
				}
				validator.validatesPassword(password);
				if (updateQuestion) {
					validator.validatesPresenceOf(question,  getString(R.string.question));
					validator.validatesPresenceOf(answer,    getString(R.string.answer));
					validator.validatesMaxLengthOf(question, 64, getString(R.string.question));
					validator.validatesMaxLengthOf(answer,   64, getString(R.string.answer));
				}
				validator.validatesConfirmationOf(password, password2, getString(R.string.password));

				if (!networkIsConnected()) {
					toast(errorCode("2-8")+getString(R.string.network_error_occurred));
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
							handleServerResponse(HTTP.post(getConfig().getUrlOfChangeDeviceWithSettings(), postData, null));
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
			toast((errorMsgs == null) ? errorCode("2-9")+getString(R.string.system_error_occurred) : errorMsgs);
		} else {
			getConfig().getSession().setSid(sid);
			setCookie(getConfig().getCookieDomain(), getConfig().getSession().getName(), sid);
			try {
				if (!requestToGetColony()) {
					toast(errorCode("2-10")+getString(R.string.system_error_occurred));
				} else {
					Intent intent = new Intent(this, MainActivity.class);
					intent.putExtra("url", getConfig().getUrlOfTop());
					startActivity(intent); 
					setResult(RESULT_OK, new Intent());
					finish();
				}
			} catch (ServerException e) {
				toast(errorCode("2-11")+getString(R.string.system_error_occurred));
			}
		}
	}
}
