package jp.colopl;

import jp.colopl.api.docomo.DoCoMoAPI;
import jp.colopl.api.docomo.DoCoMoLocationInfo;
import jp.colopl.api.docomo.ResultInfo;
import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import org.json.JSONException;
import org.json.JSONObject;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;

/**
 * アプリ起動時に実行するActivity
 */
public class StartActivity extends ColoplActivity implements Runnable {

	private int versionCode;
	private boolean isFirstLaunch = true;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.start);
		if (isAUDevice()) {
			ImageView img = (ImageView) findViewById(R.id.start_image);
			img.setImageResource(R.drawable.start_au);
		}
		if (Config.debuggable) {
			getConfig().getSession().signOut();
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
		// ネットワークの接続確認 （アイドル状態の場合、ネット接続が切断され、復帰に時間がかかる為、5秒待つ）
		int times = 5;
		for (int i = 0; i < times; i++) {
			if ( ((ColoplApplication)getApplication()).networkIsConnected() ) {
				break;
			} else if (i == times - 1) {
				dismissProgressDialog();
				handler.post(new NetworkTimeoutTask());
				return;
			}
			try {
				Thread.sleep(500);
			} catch (Exception e) {
			}
		}

		isFirstLaunch = ((ColoplApplication) getApplicationContext()).isFirstLaunch();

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
				intent.putExtra("url", getConfig().getUrlOfStart());
			}
		}
		
		boolean startMainActivityFromHandler = checkDoCoMoAPIIsAvailable(intent);
				
		if( ! startMainActivityFromHandler ){
			startActivity(intent);
			finish();
		}
	}

	private boolean checkDoCoMoAPIIsAvailable(Intent intent){
		
		ColoplApplication app = (ColoplApplication) getApplicationContext();
		Log.d("----", "isFirstLaunch() = "+ isFirstLaunch );
		// DOCOMO 端末かつ、Wifi 接続ではない、かつ、初回起動ではない場合のみ SP モードの利用可否確認を行う
		if( isFirstLaunch || ! DoCoMoAPI.isAvailableDoCoMoAPI(app) ){
			return false;
		}

		if( ! getConfig().getShowDialogForDoCoMoAPI() ){ // 前回起動時に「次からは表示しない」にチェックが入れられている
			return false;
		}
		
		// すでにSPモードの位置情報利用が承認済みなら何もしない
		// 未承認ならダイアログを出して SP モードのサイトへ誘導する
		DoCoMoAPI docomoAPI = new DoCoMoAPI();
		DoCoMoLocationInfo result = docomoAPI.getLocationInfo();
		ResultInfo resultInfo = (result == null) ? null : result.getResultInfo();
		
		if( resultInfo == null || ! resultInfo.isNeedToAuthroize() ) { // 何らかのエラー もしくは すでに承認済みの場合
			return false;
		}

		final String url = resultInfo.getErrorMessage();
        handler.post(new RunnableToShowSPModeDialog(intent, url));

		return true;
	}

	private class RunnableToShowSPModeDialog implements Runnable, DialogInterface.OnClickListener, DialogInterface.OnDismissListener{
		private Intent intentToMainActivity;
		private String authorizeUrl;
		private CheckBox notShowAgain;
		public RunnableToShowSPModeDialog(Intent intent, String url){
			intentToMainActivity = intent;
			authorizeUrl = url;
		}
    	private boolean isAlreadyFinished = false;

    	@Override
		public void run() {
    		LayoutInflater factory = LayoutInflater.from(StartActivity.this);
            final View dialogView = factory.inflate(R.layout.alert_dialog_docomo_api, null);
            notShowAgain = (CheckBox) dialogView.findViewById(R.id.not_show_again);
    		AlertDialog alertDialog = new AlertDialog.Builder(StartActivity.this)
    			.setIcon(R.drawable.spacedog)
    			.setView(dialogView)
    			.setTitle( getString(R.string.need_spmode_authorize_title) )
    			.setCancelable(true)
    			.setPositiveButton( getString(R.string.need_spmode_authorize_ok), this )
    			.setNegativeButton( R.string.need_spmode_authorize_cancel, this )
    			.create();
            alertDialog.setOnDismissListener(this);
            alertDialog.show();
		}

    	@Override
		public void onClick( DialogInterface dialog, int whichButton) {
			getConfig().setShowDialogForDoCoMoAPI(!notShowAgain.isChecked());
			if( whichButton == DialogInterface.BUTTON_POSITIVE ){
				Intent intent = new Intent( Intent.ACTION_VIEW, Uri.parse( authorizeUrl != null ? authorizeUrl : "" ) );
				startActivity(intent);
			}
		}

		@Override
		public void onDismiss(DialogInterface dialog) {
			startActivityAndFinish();
		}
		
		private void startActivityAndFinish(){
			if( isAlreadyFinished ){
				return;
			}
			isAlreadyFinished = true;
			startActivity(intentToMainActivity);
			finish();
		}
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
		String settings = HTTP.get(Config.URL_SETTINGS,	null);
		JSONObject json = null;
		if (settings != null) {
			try {
				json = new JSONObject(settings);
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		return json;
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
	
	private boolean isAUDevice() {
		String carrier = Build.BRAND;
		return carrier.equals("KDDI");
	}
	

}
