package jp.colopl;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import org.json.JSONObject;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

/**
 * アプリ起動時に実行するActivity
 */
public class StartActivity extends ColoplActivity implements Runnable {

	private int versionCode;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.start);
		// AU one Marketに乗るまで表示しちゃだめ
		if (isAUDevice()) {
			ImageView img = (ImageView) findViewById(R.id.start_image);
			img.setImageResource(R.drawable.start_au);
		}
		if (Config.debuggable) {
			LayoutInflater factory = LayoutInflater.from(this);
			final View entryView = factory.inflate(R.layout.dialog, null);
			final EditText edit = (EditText) entryView
					.findViewById(R.id.dialog_text);
			edit.setText(Config.URL_SETTINGS);
			new AlertDialog.Builder(this)
					.setTitle("URL設定")
					.setIcon(R.drawable.spacedog)
					.setMessage("サーバのURLを入力してください")
					.setView(entryView)
					.setPositiveButton("OK",
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog,
										int which) {
									Config.URL_SETTINGS = edit.getText()
											.toString();
									new Thread(StartActivity.this).start();
								}
							}).show();
		} else {
			new Thread(this).start();
		}
	}

	@Override
	public void run() {
		try {
			Thread.sleep(1500);
		} catch (Exception e) {
		}
		;
		// ネットワークの接続確認 （アイドル状態の場合、ネット接続が切断され、復帰に時間がかかる為、5秒待つ）
		int times = 5;
		for (int i = 0; i < times; i++) {
			if (networkIsConnected()) {
				break;
			} else if (i == times - 1) {
				dismissProgressDialog();
				handler.post(new NetworkTimeoutTask());
				return;
			}
			try {
				Thread.sleep(1000);
			} catch (Exception e) {
			}
		}

		// サーバーから設定情報の取得
		JSONObject settings = null;
		times = 3;
		for (int i = 0; i < times; i++) {
			settings = getSettings();
			if (settings != null && getConfig().set(settings)) {
				break;
			} else if (i == times - 1) {
				dismissProgressDialog();
				finishAfterAlert(getString(R.string.server_connection_error),
						getString(R.string.server_connection_error_occurred));
				return;
			}
			try {
				Thread.sleep(500);
			} catch (Exception e) {
			}
		}

		// バージョン取得
		try {
			String packegeName = getPackageName();
			versionCode = getPackageManager().getPackageInfo(packegeName,
					PackageManager.GET_META_DATA).versionCode;
		} catch (NameNotFoundException e) {
			finishAfterAlert(getString(R.string.error),
					getString(R.string.system_error_occurred));
			return;
		}

		// 古いクッキーを削除
		setCookie(getConfig().getCookieDomain(), "androidRequestToken", "");

		// 認証（確実に永続化する為、ファイルに保存したクッキーの値を常に利用）
		String cookie = getConfig().getSession().getSid();
		if (cookie != null) {
			setCookie(getConfig().getCookieDomain(), getConfig().getSession()
					.getName(), cookie);
		}

		Intent intent = new Intent(this, MainActivity.class);
		if (getConfig().getRequiredVersion() > versionCode) {
			intent.putExtra("url", getConfig().getUrlOfUpgrade());
		} else {
			// メールから起動した時
			if (Intent.ACTION_VIEW.equals(getIntent().getAction())) {
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				intent.putExtra("url", getIntent().getDataString());
			} else {
				/*
				 * String startUrl = getConfig().getUrlOfLastVisited(); if
				 * (startUrl == null) { startUrl = getConfig().getUrlOfStart();
				 * } intent.putExtra("url", startUrl);
				 */
				if (getConfig().getSession().getSid() != null
						|| Config.debuggable) {
					intent.putExtra("url", getConfig().getUrlOfStart());
				} else {
					intent.putExtra("url",
							"http://pc.colopl.jp/pages/ld/app/index.html");
				}
			}
		}
		startActivity(intent);

		finish();
	}

	/**
	 * ネットワークタイムアウトが発生した場合に実行するタスク
	 */
	private class NetworkTimeoutTask implements Runnable {
		@Override
		public void run() {
			new AlertDialog.Builder(StartActivity.this)
					.setIcon(R.drawable.error_dog)
					.setTitle(getString(R.string.network_error))
					.setMessage(getString(R.string.network_error_occurred))
					.setCancelable(true)
					// 再試行
					.setNeutralButton(R.string.retry,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog,
										int whichButton) {
									showProgressDialog(getString(R.string.waiting_for_network));
									new Thread(StartActivity.this).start();
								}
							})
					// アプリ終了
					.setNegativeButton(R.string.quit_app,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog,
										int whichButton) {
									finish();
								}
							}).show();
		}
	}

	/**
	 * サーバーから設定情報の取得
	 * 
	 * @return 設定情報
	 */
	private JSONObject getSettings() {
		String settings = HTTP.get(Config.URL_SETTINGS + "?ver=" + versionCode,
				null);
		if (settings != null) {
			try {
				return new JSONObject(settings);
			} catch (Exception e) {
				// ignore
			}
		}
		return null;
	}

	/**
	 * AlertDialogを表示して、「アプリ終了」ボタン押下時にアプリを終了
	 * 
	 * @param title
	 *            タイトル
	 * @param message
	 *            メッセージ
	 */
	private void finishAfterAlert(final String title, final String message) {
		handler.post(new Runnable() {
			@Override
			public void run() {
				new AlertDialog.Builder(StartActivity.this)
						.setIcon(R.drawable.error_dog)
						.setTitle(title)
						.setMessage(message)
						.setCancelable(true)
						.setNeutralButton(R.string.quit_app,
								new DialogInterface.OnClickListener() {
									@Override
									public void onClick(DialogInterface dialog,
											int whichButton) {
										finish();
									}
								}).show();
			}
		});
	}
}
