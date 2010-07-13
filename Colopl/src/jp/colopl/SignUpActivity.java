package jp.colopl;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONException;
import org.json.JSONObject;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageView;

/**
 * 新規登録Activity
 */
public class SignUpActivity extends ColoplActivity {

	/* コロプラトップページのURL */
	private String topUrl;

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
		Validator validator = new Validator(this);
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

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		topUrl = Config.url.home.split("\\?")[0];
		setContentView(R.layout.sign_up);

		// キャプチャ画像
		ImageView imgView = (ImageView)findViewById(R.id.captcha_image);
		try {
			InputStream stream = (InputStream)new URL(Config.url.captcha).getContent();
			imgView.setImageDrawable(Drawable.createFromStream(stream, "src"));
		} catch (Exception e) {
			toast(getString(R.string.system_error_occurred));
			return;
		}

		final EditText _username  = (EditText)this.findViewById(R.id.username);
		final EditText _password  = (EditText)this.findViewById(R.id.password);
		final EditText _password2 = (EditText)this.findViewById(R.id.password_confirm);
		final EditText _question  = (EditText)this.findViewById(R.id.question);
		final EditText _answer    = (EditText)this.findViewById(R.id.answer);
		final EditText _captcha   = (EditText)this.findViewById(R.id.captcha);

		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				hideSoftInput(_captcha);
				String username  = _username.getText().toString();
				String password  = _password.getText().toString();
				String password2 = _password2.getText().toString();
				String question  = _question.getText().toString();
				String answer    = _answer.getText().toString();
				String captcha   = _captcha.getText().toString();
				Validator validator = getValidator(username, password, password2, question, answer, captcha);
				if (validator.countErrors() > 0) {
					toast(validator.getErrorMessages());
				} else {
					List<NameValuePair> postData = new ArrayList<NameValuePair>(5);
					postData.add(new BasicNameValuePair("username", username));
					postData.add(new BasicNameValuePair("password", password));
					postData.add(new BasicNameValuePair("question", question));
					postData.add(new BasicNameValuePair("answer",   answer));
					postData.add(new BasicNameValuePair("captcha",  captcha));
					handleServerResponse(HTTP.post(Config.url.signUp, postData));
				}
			}
		});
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
				String msgs = json.getString("msgs");
				for (String m : msgs.substring(1, msgs.length()-1).split(",")) {
					m = m.trim();
					errorMsgs += m.substring(1, m.length()-1)+"\n";
				}
			} else {
				String sid = json.getString("token");
				User user = User.getInstance();
				user.setSid(sid);
				setCookie(Config.cookie.domain, Config.cookie.name, sid);
			}
		} catch(Exception e) {
			succeed = false;
		}

		if (succeed != true) {
			toast((errorMsgs == null) ? getString(R.string.system_error_occurred) :  errorMsgs.trim());
		} else {
			// コロニー作成
			setContentView(R.layout.webview);
			WebView webView = (WebView)findViewById(R.id.webview);
			webView.clearCache(true);
			webView.setWebViewClient(new webViewClient());
			webView.getSettings().setJavaScriptEnabled(true);
			webView.loadUrl(Config.token.add(Config.url.join));
		}
	}

	// コロニー作成完了時の処理をアプリから監視するwebViewClient
	private class webViewClient extends WebViewClient {
		// ログイン
		private void signIn(String cookie) {
			try {
				final User user = User.getInstance();
				user.setSid(cookie);
				if (!user.setColony()) {
					// システムエラー
					toast(getString(R.string.system_error_occurred));
				} else {
					// ログイン完了
					finish();
					Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
					intent.putExtra("url", String.format(Config.url.home, user.getId(), user.getUid()));
					startActivity(intent); 
				}
			// ログイン失敗
			} catch(ServerException e) {
				toast(getString(R.string.server_connection_error));
			}
		}

		// webViewのページ読み込みをOverride
		// NOTE: このメソッドは、ユーザーが能動的にページ移動した場合にのみ実行されます。
        //       WebView.loadUrl()や、フォームの送信、リダイレクト等では実行されません
		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)  {  
			if (url.startsWith(topUrl)) {
				String cookie = getCookie(Config.cookie.domain, Config.cookie.name);
				if (cookie == null) {
					toast(getString(R.string.server_connection_error));
				} else {
					signIn(cookie);
				}
				return true;
			}
			return false;
		}
	}
}
