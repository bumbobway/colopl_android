package jp.colopl;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.json.JSONObject;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebView;

/**
 * アプリ起動時に実行するActivity
 */
public class StartActivity extends ColoplActivity implements Runnable {

	private int versionCode;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
	       
		setContentView(R.layout.start);
		new Thread(this).start();
	}

	@Override
	public void run() {
		// ネットワークの接続確認 （アイドル状態の場合、ネット接続が切断され、復帰に時間がかかる為、5秒待つ）
		int times = 5;
		for (int i=0; i<times; i++) {
			if (networkIsConnected()) {
				break;
			} else if (i == times-1) {
				dismissProgressDialog();
				handler.post(new NetworkTimeoutTask());
				return;
			}
			try { Thread.sleep(1000); } catch(Exception e) {}
		}

		// サーバーから設定情報の取得
		JSONObject settings = null;
		times = 3;
		for (int i=0; i<times; i++) {
			settings = getSettings();
			if (settings != null && getConfig().set(settings)) {
				break;
			} else if (i == times-1) {
				dismissProgressDialog();
				finishAfterAlert(getString(R.string.server_connection_error),
								 getString(R.string.server_connection_error_occurred));
				return;
			}
			try { Thread.sleep(500); } catch(Exception e) {}
		}
		
		
//		final Uri uri;
//		try {
//			uri = getIntent().getData();
//			if (uri.compareTo(Uri.EMPTY) != 0) {
//				// TODO this isn't working right now. Kubo-san and I need to
//				// work on the email registration function
//
//				 String fakeUri = "http://mail.pl.colopl.jp/?guid=ON&mkey=QOMK9L1HBfenZK0oQYNEDVSlIwZxKDfwUqruTT8k0_4";
//				 HttpResponse response = HTTP.getResponse(fakeUri, null);
//				 Header[] headers = response.getAllHeaders();
//
//				int i = 0;
//				i++;
//			}
//		} catch (Exception e) {
//			// id is required
//			e.printStackTrace();
//		}
		
		// バージョンチェック
		try {
			String packageName = getPackageName();
			versionCode = getPackageManager().getPackageInfo(packageName, PackageManager.GET_META_DATA).versionCode;
			if (getConfig().getMinimumVersion() > versionCode) {
				finishAfterAlert(getString(R.string.version_error), getString(R.string.version_error_occurred));
				return;
			}
		} catch (NameNotFoundException e) {
			finishAfterAlert(getString(R.string.error), getString(R.string.system_error_occurred));
			return;
		}

		// 認証（確実に永続化する為、ファイルに保存したクッキーの値を常に利用）
//		String cookie = getConfig().getSession().getSid();
//		boolean signedIn = false;
//		if (cookie != null) {
//			//setCookie(getConfig().getCookieDomain(), getConfig().getSession().getName(), cookie);
//			boolean exceptionOccurred = false;
//			for (int i=0; i<3; i++) {
//				try {
//					signedIn = requestToGetColony();
//					if (signedIn) break;
//					try { Thread.sleep(500); } catch(Exception e) {}
//				} catch(ServerException e) {
//					exceptionOccurred = true;
//				}
//			}
//			if (!signedIn && exceptionOccurred) {
//				finishAfterAlert(getString(R.string.server_connection_error),
//								 getString(R.string.server_connection_error_occurred));
//				return;
//			}
//		}
		
		String oauthToken = getConfig().getOauthToken();
		
		// if there is no stored oauth token and there is a cookie, use this to upgrade old users
		if (oauthToken == null)
		{
			String sessionName = getConfig().getSession().getName(); 
			String sid = getConfig().getSession().getSid();
			String cookie = sessionName + "=" + getConfig().getSession().getSid();
			
			oauthToken = cookie;
		}
		
		if (oauthToken != null)
		{
			Intent intent = new Intent(this, MainActivity.class);
			String mainPage = getConfig().getStartUrl();
			intent.putExtra("url", mainPage);
			startActivity(intent);
		}
		else
		{
			startActivity(new Intent(this, StartPageActivity.class));
		}

		// 認証結果で分岐
		dismissProgressDialog();
//		if (signedIn) { // ログイン済み
//			Intent intent = new Intent(this, MainActivity.class);
//			intent.putExtra("url", getConfig().getUrlOfTop());
//			startActivity(intent); 
//		} else {        // ログインしていない
//			startActivity(new Intent(this, AuthActivity.class));
//		}

		finish();
	}

	/**
	 * ネットワークタイムアウトが発生した場合に実行するタスク
	 */
	private class NetworkTimeoutTask implements Runnable {
		@Override
		public void run() {
			new AlertDialog.Builder(StartActivity.this)
				.setTitle(getString(R.string.network_error))
				.setMessage(getString(R.string.network_error_occurred))
				.setCancelable(true)
				// 再試行
				.setNeutralButton(R.string.retry,
				  new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton){
						showProgressDialog(getString(R.string.waiting_for_network));
						new Thread(StartActivity.this).start();
					}
				})
				// アプリ終了
				.setNegativeButton(R.string.quit_app,
				  new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton){
						finish();
					}
				}
			).show();
		}
	}

	/**
	 * サーバーから設定情報の取得
	 * 
	 * @return 設定情報
	 */
	private JSONObject getSettings() {
		String settings = HTTP.get(Config.URL_SETTINGS, null);
		if (settings != null) {
			try {
				return new JSONObject(settings);
			} catch(Exception e) {
				// ignore
			}
		}
		return null;
	}

	/**
	 * AlertDialogを表示して、「アプリ終了」ボタン押下時にアプリを終了
	 * 
	 * @param title タイトル
	 * @param message メッセージ
	 */
	private void finishAfterAlert(final String title, final String message) {
		handler.post(new Runnable() {
			@Override
			public void run() {
				new AlertDialog.Builder(StartActivity.this)
					.setTitle(title)
					.setMessage(message)
					.setCancelable(true)
					.setNeutralButton(R.string.quit_app,
					  new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int whichButton){
							finish();
						}
					}
				).show();
			}
		});
	}
}
