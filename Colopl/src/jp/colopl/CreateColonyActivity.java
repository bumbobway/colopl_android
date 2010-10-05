package jp.colopl;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * コロニー作成Activity
 */
public class CreateColonyActivity extends ColoplActivity {
	private WebView webView;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name_long));

		getWindow().requestFeature(Window.FEATURE_PROGRESS);
		setContentView(R.layout.webview);
		getWindow().setFeatureInt(Window.FEATURE_PROGRESS, Window.PROGRESS_VISIBILITY_ON); 

		webView = (WebView)findViewById(R.id.webview);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new webViewClient());
		webView.setWebChromeClient(new WebChromeClient() {
			public void onProgressChanged(WebView view, int progress) {
				CreateColonyActivity.this.setProgress(progress * 100);
			}
		});
		Intent intent = getIntent();
		String inviteCode = intent.getStringExtra("inviteCode");
		String params = "&fc=0";
		if (inviteCode != null && !inviteCode.equals("")) {
			int acceptSupport = intent.getIntExtra("acceptSupport", 1);
			params = "&fid="+inviteCode+"&link="+String.valueOf(acceptSupport)+"&fc=1";
		}
		webView.loadUrl(Config.addToken(this, Config.url.join)+params);
	}

	// コロニー作成完了時の処理をアプリから監視するwebViewClient
	private class webViewClient extends WebViewClient {
		// webViewのページ読み込みをOverrideして、アプリの認証処理を実行
		// NOTE: このメソッドは、ユーザーが能動的にページ移動した場合にのみ実行されます。
        //       WebView.loadUrl()や、フォームの送信、リダイレクト等では実行されません
		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)  {  
			String sid = getCookie(Config.getCookieDomain(CreateColonyActivity.this), Config.getSessionName(CreateColonyActivity.this));
			if (sid != null) {
				signIn(sid);
				return true;
			} else if (url.startsWith("mailto:")) {
				Intent intent = new Intent (Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			}
			return false;
		}

		// ログイン実行
		private void signIn(String sid) {
			try {
				final User user = User.getInstance();
				user.setSid(sid);
				if (!user.setColony(null)) {
					error(getString(R.string.error), getString(R.string.system_error_occurred));
				} else {
					// ログイン完了
					Intent intent = new Intent(CreateColonyActivity.this, MainActivity.class);
					intent.putExtra("url", user.addParameters(Config.url.top));
					startActivity(intent);
					finish();
				}
			// ログイン失敗
			} catch(ServerException e) {
				error(getString(R.string.network_error),
					  getString(R.string.network_error_occurred));
			}
		}

		// エラーを表示してOKボタン押下時にActivityを終了
		private void error(String title, String message) {
			new AlertDialog.Builder(CreateColonyActivity.this)
				.setTitle(title)
				.setMessage(message)
				.setCancelable(true)
				.setNeutralButton(R.string.ok,
				  new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton){
						finish();
					}
				}
			).show();
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		webView.clearCache(true);
		webView.destroy();
		webView = null;
	}
}
