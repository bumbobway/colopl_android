package jp.colopl;

import org.json.JSONException;
import org.json.JSONObject;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;

/**
 * アプリ起動時に実行するActivity
 */
public class StartActivity extends ColoplActivity implements Runnable {
	ProgressDialog progressDialog;
	private Handler handler = new Handler();

    @Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.webview);

		Thread thread = new Thread(this);
		thread.start();
	}

	public void run() {
		// プログレスバーの表示
		handler.post(new Runnable() {
			@Override
			public void run() {
				progressDialog = new ProgressDialog(StartActivity.this);
				progressDialog.setIndeterminate(true);
				progressDialog.setMessage(getString(R.string.waiting_for_network));
				progressDialog.show();
			}
		});

		// ネットワークの接続確認 （アイドル状態の場合、ネット接続が切断され、復帰に時間がかかる為、6秒待つ）
		NetworkInfo net;
		ConnectivityManager con = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
		int times = 6;
		for (int i=0; i<times; i++) {
			net = con.getActiveNetworkInfo();
			if (net != null && net.isConnected()) {
				break;
			} else if (i == times-1) {
				dismissProgressDialog();
				handler.post(new Runnable() {
					@Override
					public void run() {
						new AlertDialog.Builder(StartActivity.this)
							.setTitle(getString(R.string.error))
							.setMessage(getString(R.string.network_error))
							.setCancelable(true)
							.setNeutralButton(R.string.retry,
							  new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog, int whichButton){
									StartActivity.this.run();
								}
							})
							.setNegativeButton(R.string.quit_app,
							  new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog, int whichButton){
									finish();
								}
							}
						).show();
					}
				});
				return;
			}
			try { Thread.sleep(1000); } catch(Exception e) {} 
		}

		// サーバーから設定情報の取得
		JSONObject settings = null;
		times = 3;
		for (int i=0; i<times; i++) {
			settings = getSettings();
			if (settings != null && Config.setConfig(settings)) {
				break;
			} else if (i == times-1) {
				dismissProgressDialog();
				handler.post(new Runnable() {
					@Override
					public void run() {
						new AlertDialog.Builder(StartActivity.this)
							.setTitle(getString(R.string.error))
							.setMessage(getString(R.string.server_connection_error))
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
				return;
			}
			try { Thread.sleep(500); } catch(Exception e) {}
		}

		// クッキーのセット（確実に永続化する為、ファイルに保存したクッキーの値を常に利用）
		User.createInstance(this);
		User user = User.getInstance();
		String cookie = user.getCookie();
		if (cookie != null) {
			setCookie(Config.cookie.domain, Config.cookie.name, cookie);
		}

		// 認証
		boolean signedIn = false;
		try { signedIn = cookie != null && user.setColony(); } catch(Exception e) {}
		dismissProgressDialog();
		if (signedIn) { // ログイン済み
			Intent intent = new Intent(StartActivity.this, MainActivity.class);
			intent.putExtra("url", String.format(Config.url.home, user.getId(), user.getUid()));
			startActivity(intent); 
		} else {        // ログインしていない
			startActivity(new Intent(this, AuthActivity.class));
		}

		finish();
	}

	/**
	 * サーバーから設定情報の取得
	 * 
	 * @return 設定情報
	 */
	private JSONObject getSettings() {
		String settings = HTTP.get(Config.url.settings, null);
		if (settings != null) {
			try {
				return new JSONObject(settings);
			} catch(JSONException e) {
				// ignore
			}
		}
		return null;
	}

	/**
	 * Progress dialogを消す
	 */
	private void dismissProgressDialog() {
		handler.post(new Runnable() {
			@Override
			public void run() {
				if (progressDialog != null && progressDialog.isShowing()) {
					progressDialog.dismiss();
				}
			}
		});
	}
}
