package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONObject;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;

/**
 * 新規登録Activity
 */
public class SignUpActivity extends ColoplActivity {

	private List<NameValuePair> postData;
	private EditText captchaText;
	private String inviteCode;
	private int acceptSupport;
	private Pattern inviteCodePattern = Pattern.compile("^[a-zA-Z0-9\\-\\_\\.]+$");

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.sign_up);

		final EditText _username   = (EditText)findViewById(R.id.username);
		final EditText _password   = (EditText)findViewById(R.id.password);
		final EditText _password2  = (EditText)findViewById(R.id.password_confirm);
		final EditText _question   = (EditText)findViewById(R.id.question);
		final EditText _answer     = (EditText)findViewById(R.id.answer);
		final EditText _inviteCode = (EditText)findViewById(R.id.invite_code);
		final CheckBox _support    = (CheckBox)findViewById(R.id.accept_support);
		final CheckBox agreeTerms  = (CheckBox)findViewById(R.id.terms);
		captchaText = (EditText)findViewById(R.id.captcha);

		// TODO: 友達招待機能リリース時に下記４行のコードを削除
		_inviteCode.setVisibility(View.GONE);
		findViewById(R.id.invite_code_label).setVisibility(View.GONE);
		findViewById(R.id.invite_code_description).setVisibility(View.GONE);
		findViewById(R.id.accept_support).setVisibility(View.GONE);

		findViewById(R.id.read_terms).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivity(new Intent(app, TermsViewerActivity.class));
			}
		});

		findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				hideSoftInput(captchaText);
				String username  = _username.getText().toString().trim();
				String password  = _password.getText().toString().trim();
				String password2 = _password2.getText().toString().trim();
				String question  = _question.getText().toString();
				String answer    = _answer.getText().toString();
				String captcha   = captchaText.getText().toString();
				inviteCode = _inviteCode.getText().toString();
				Validator validator = getValidator(username, password, password2, question, answer, captcha);
				if (!networkIsConnected()) {
					toast(errorCode("6-1")+getString(R.string.network_error_occurred));
				} else if (validator.countErrors() > 0) {
					toast(validator.getErrorMessages());
				} else if (!agreeTerms.isChecked()) {
					toast(getString(R.string.must_agree_terms));
					/* TODO: 友達招待機能リリース時にコメントアウトを解除
				} else if (inviteCode != null && inviteCode.length() > 0 && !inviteCodePattern.matcher(inviteCode).matches()) {
					toast(getString(R.string.invalid_invite_code));
					*/
				} else {
					acceptSupport = (_support.isChecked()) ? 1 : 0;
					postData = new ArrayList<NameValuePair>(5);
					postData.add(new BasicNameValuePair("username", username));
					postData.add(new BasicNameValuePair("password", password));
					postData.add(new BasicNameValuePair("question", question));
					postData.add(new BasicNameValuePair("answer",   answer));
					postData.add(new BasicNameValuePair("captcha",  captcha));
					showProgressDialog(getString(R.string.loading));
					new Thread(new Runnable() {
						@Override
						public void run() {
							handleServerResponse(HTTP.post(Config.url.signUp, postData, null));
						}
					}).start();
				}
			}
		});

		if (!networkIsConnected()) {
			new AlertDialog.Builder(SignUpActivity.this)
				.setTitle(getString(R.string.network_error))
				.setMessage(getString(R.string.network_error_occurred))
				.setCancelable(true)
				.setNegativeButton(R.string.cancel,
				  new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton){
						finish();
					}
				}
			).show();
		} else {
			// キャプチャ画像の読み込み
			showProgressDialog(getString(R.string.loading_img));
			new Thread(new LoadCaptchaImageTask()).start();
		}
	}

	/**
	 * キャプチャ画像の読み込み
	 */
	private class LoadCaptchaImageTask implements Runnable {
		Bitmap captchaImage;
		public void run() {
			try {
				for (int i=0; i<3; i++) {
					captchaImage = HTTP.image(HTTP.urlOf(Config.url.captcha));
					if (captchaImage != null) break;
					try { Thread.sleep(500); } catch(Exception e) {}
				}
				if (captchaImage == null) {
					throw new Exception();
				}

				handler.post(new Runnable() {
					@Override
					public void run() {
						ImageView imageView = (ImageView)findViewById(R.id.captcha_image);
						imageView.setImageBitmap(captchaImage);
					}
				});
			} catch (Exception e) {
				handler.post(new Runnable() {
					@Override
					public void run() {
						new AlertDialog.Builder(SignUpActivity.this)
							.setTitle(getString(R.string.server_connection_error))
							.setMessage(getString(R.string.server_connection_error_occurred))
							.setCancelable(true)
							.setNeutralButton(R.string.ok,
							  new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog, int whichButton){
									finish();
								}
							}
						).show();
					}
				});
			} finally {
				dismissProgressDialog();
			}
		}
	}

	/**
	 * 新規登録フォーム用のValidatorを返す
	 * 
	 * @param username  ユーザー名
	 * @param password  パスワード
	 * @param password2 パスワード（確認）
	 * @param question  秘密の質問
	 * @param answer    答え
	 * @param captcha   キャプチャ画像の値
	 */
	public Validator getValidator(String username, String password, String password2, String question, String answer, String captcha) {
		Validator validator = new Validator(app);
		validator.validatesUsername(username);
		validator.validatesPassword(password);
		validator.validatesPresenceOf(question,  getString(R.string.question));
		validator.validatesPresenceOf(answer,    getString(R.string.answer));
		validator.validatesMaxLengthOf(question, 64, getString(R.string.question));
		validator.validatesMaxLengthOf(answer,   64, getString(R.string.answer));
		validator.validatesConfirmationOf(password, password2, getString(R.string.password));
		validator.validatesPresenceOf(captcha,   getString(R.string.captcha_value));
		return validator;
	}

	/**
	 * 新規登録リクエストをサーバーに送信後、リスポンスに応じた処理を行う
	 *   
	 * @param response サーバーリスポンス
	 */
	public void handleServerResponse(String response) {
		Boolean succeed = false;
		String errorMsgs = "";
		try {
			JSONObject json = new JSONObject(response);
			succeed = (json.getString("result").equals("ok") && json.getString("token") != null);
			if (!succeed) {
				errorMsgs = getMessages(json.getString("msgs"));
			} else {
				String sid = json.getString("token");
				User user = User.getInstance();
				user.setSid(sid);
				setCookie(Config.cookie.domain, Config.session.name, sid);
			}
		} catch(Exception e) {
			succeed = false;
		}

		if (succeed != true) {
			Thread thread = new Thread(new LoadCaptchaImageTask());
			thread.start();
			try { thread.join(); } catch (InterruptedException e) {}
			handler.post(new Runnable() {
				@Override
				public void run() {
					captchaText.setText("");
				}
			});
			toast((errorMsgs == null) ? errorCode("6-2")+getString(R.string.system_error_occurred) : errorMsgs);
		} else {
			// コロニー作成
			dismissProgressDialog();
			handler.post(new Runnable() {
				@Override
				public void run() {
					Intent intent = new Intent(app, CreateColonyActivity.class);
					inviteCode = null; // TODO: 友達招待コードリリース時に削除
					intent.putExtra("inviteCode", inviteCode);
					intent.putExtra("acceptSupport", acceptSupport);
					startActivity(intent);
					setResult(RESULT_OK, new Intent());
					finish();
				}
			});
		}
	}
}
