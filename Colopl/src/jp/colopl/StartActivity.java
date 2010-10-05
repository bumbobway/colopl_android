package jp.colopl;

import org.apache.http.client.methods.HttpPost;
import org.json.JSONObject;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.os.Bundle;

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
			if (settings != null && Config.set(this, settings)) {
				break;
			} else if (i == times-1) {
				dismissProgressDialog();
				finishAfterAlert(getString(R.string.server_connection_error),
								 getString(R.string.server_connection_error_occurred));
				return;
			}
			try { Thread.sleep(500); } catch(Exception e) {}
		}

		// バージョンチェック
		try {
			String packegeName = getPackageName();
			versionCode = getPackageManager().getPackageInfo(packegeName, PackageManager.GET_META_DATA).versionCode;
			if (Config.getMinimumVersion(this) > versionCode) {
				finishAfterAlert(getString(R.string.version_error), getString(R.string.version_error_occurred));
				return;
			}
		} catch (NameNotFoundException e) {
			finishAfterAlert(getString(R.string.error), getString(R.string.system_error_occurred));
			return;
		}

		// 認証（確実に永続化する為、ファイルに保存したクッキーの値を常に利用）
		User.createInstance(this);
		User user = User.getInstance();
		String cookie = user.getSid();
		boolean signedIn = false;
		if (cookie != null) {
			setCookie(Config.getCookieDomain(this), Config.getSessionName(this), cookie);
			boolean exceptionOccurred = false;
			for (int i=0; i<3; i++) {
				try {
					signedIn = user.setColony("time="+String.valueOf(i));
					if (signedIn) break;
					try { Thread.sleep(500); } catch(Exception e) {}
				} catch(ServerException e) {
					exceptionOccurred = true;
				}
			}
			if (!signedIn && exceptionOccurred) {
				finishAfterAlert(getString(R.string.server_connection_error),
								 getString(R.string.server_connection_error_occurred));
				return;
			}
		}

		// 認証結果で分岐
		dismissProgressDialog();
		if (signedIn) { // ログイン済み
			Intent intent = new Intent(this, MainActivity.class);
			intent.putExtra("url", user.addParameters(Config.url.top));
			startActivity(intent); 
		} else {        // ログインしていない
			user.signOut(); // 念の為、不要なユーザー情報を全てクリア
			startActivity(new Intent(this, AuthActivity.class));
		}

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
		String settings = HTTP.get(Config.url.settings+"?ver="+versionCode, null);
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
