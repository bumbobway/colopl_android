package jp.colopl;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * 新規登録Activity
 */
public class ColoplSignUpActivity extends Activity {

	// コロプラトップページのURL
	private String topUrl;

	// 新規登録完了時の処理をアプリから管理するwebViewClient
	private class webViewClient extends WebViewClient {
		// サーバーエラーダイアログを表示
		private void displayServerErrorDialog(String errorCode) {
			new AlertDialog.Builder(ColoplSignUpActivity.this)
				.setTitle(getString(R.string.error))
				.setMessage(getString(R.string.server_connection_error)+errorCode)
				.setCancelable(true)
				.setNeutralButton(android.R.string.ok,
				  new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton){
						finish();
					}
				}
			).show();
		}

		// ログイン
		private void signIn(String cookie) {
			try {
				final ColoplUser user = ColoplUser.getInstance();
				user.setCookie(cookie);
				if (!user.setColony()) {
					// システムエラー
					ColoplUtil.alert(ColoplSignUpActivity.this, getString(R.string.error),
									 getString(R.string.system_error_occurred)+" (Code 3-1)");
				} else {
					// ログイン完了
					new AlertDialog.Builder(ColoplSignUpActivity.this)
						.setTitle(getString(R.string.signed_up))
						.setMessage(getString(R.string.welcome_to_colopl))
						.setCancelable(true)
						.setNeutralButton(android.R.string.ok,
						  new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int whichButton){
								Intent intent = new Intent(ColoplSignUpActivity.this, ColoplMainActivity.class);
								intent.putExtra("url", String.format(ColoplConfig.url.home, user.getId(), user.getUid()));
								startActivity(intent); 
							}
						}
					).show();
				}
			// ログイン失敗
			} catch(ColoplServerException e) {
				displayServerErrorDialog(" (Code 3-2)");
			}
		}

		// webViewのページ読み込みをOverride
		// NOTE: このメソッドは、ユーザーが能動的にページ移動した場合にのみ実行されます。
        //       WebView.loadUrl()や、フォームの送信、リダイレクト等では実行されません
		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)  {  
			if (url.startsWith(topUrl)) {
				String cookie = ColoplUtil.getCookie(ColoplConfig.cookie.domain, ColoplConfig.cookie.name);
				if (cookie == null) {
					displayServerErrorDialog(" (Code 3-3)");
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
		topUrl = ColoplConfig.url.home.split("\\?")[0];

		// ワンタイム・トークンの取得
		ColoplToken token = new ColoplToken(ColoplConfig.url.signUpToken);
		if (token.getId() == null || token.getEncryptedToken() == null) { // 取得失敗
			ColoplUtil.alert(ColoplSignUpActivity.this, getString(R.string.error),
							 getString(R.string.server_connection_error)+" (Code 3-4)");
			return;
		}

		// 新規登録画面を表示
		setContentView(R.layout.webview);
		WebView webView = (WebView)findViewById(R.id.webview);
		webView.clearCache(true);
		webView.setWebViewClient(new webViewClient());
		webView.getSettings().setJavaScriptEnabled(true);
		webView.loadUrl(ColoplConfig.url.signUp+"?tokenId="+token.getId()+"&token="+token.getEncryptedToken());
	}
}
