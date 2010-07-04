package jp.colopl;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * 新規登録Activity
 */
public class SignUpActivity extends ColoplActivity {

	// コロプラトップページのURL
	private String topUrl;

	// 新規登録完了時の処理をアプリから管理するwebViewClient
	private class webViewClient extends WebViewClient {
		// ログイン
		private void signIn(String cookie) {
			try {
				final User user = User.getInstance();
				user.setCookie(cookie);
				if (!user.setColony()) {
					// システムエラー
					toast(getString(R.string.system_error_occurred));
				} else {
					// ログイン完了
					new AlertDialog.Builder(SignUpActivity.this)
						.setTitle(getString(R.string.signed_up))
						.setMessage(getString(R.string.welcome_to_colopl))
						.setCancelable(true)
						.setNeutralButton(android.R.string.ok,
						  new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int whichButton){
								Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
								intent.putExtra("url", String.format(Config.url.home, user.getId(), user.getUid()));
								startActivity(intent); 
							}
						}
					).show();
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

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		topUrl = Config.url.home.split("\\?")[0];

		// ワンタイム・トークンの取得
		Token token = new Token(Config.url.signUpToken);
		if (token.getId() == null || token.getEncryptedToken() == null) { // 取得失敗
			toast(getString(R.string.server_connection_error));
			return;
		}

		// 新規登録画面を表示
		setContentView(R.layout.webview);
		WebView webView = (WebView)findViewById(R.id.webview);
		webView.clearCache(true);
		webView.setWebViewClient(new webViewClient());
		webView.getSettings().setJavaScriptEnabled(true);
		webView.loadUrl(Config.url.signUp+"?tokenId="+token.getId()+"&token="+token.getEncryptedToken());
	}
}
