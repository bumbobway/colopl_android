package jp.colopl;

import java.text.SimpleDateFormat;
import java.util.Date;

import jp.colopl.api.docomo.DoCoMoAPI;
import jp.colopl.api.docomo.DoCoMoLocationInfo;
import jp.colopl.api.docomo.ResultInfo;
import jp.colopl.config.Config;
import jp.colopl.config.UrlConfig;
import jp.colopl.libs.ColoplAppInfo;
import jp.colopl.util.AnalyticsUtil;
import jp.colopl.util.HTTP;

import org.json.JSONException;
import org.json.JSONObject;

import com.github.droidfu.concurrent.BetterAsyncTask;
import com.google.android.c2dm.C2DMessaging;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.AnimationDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;

/**
 * アプリ起動時に実行するActivity
 */
public class SplashActivity extends ColoplActivity implements Runnable {

	private static final String TAG = "SplashActivity";
	private static final int MINIMUM_SPLASHTIME = 1000; // 最低ロゴ画像を表示する時間(mill sec)
	private static final int MINIMUM_SPLASHTIME_FIRSTTIME = 2500; // 初回起動時、最低ロゴ画像を表示する時間(mill sec)
	private boolean isFirstLaunch = true;
	private int numOfLaunches;
	private AnimationDrawable splashAnimation;
	private Dialog dialogForDebug;
	private Dialog dialogForAcceptance;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.splash);
		getApplicationContext().setUrlOfShowSPModeDialog("");

		numOfLaunches = getConfig().getNumberOfLaunces();
		getConfig().incrementNumberOfLaunches();

		isFirstLaunch = getApplicationContext().isFirstLaunch();
		if (isFirstLaunch) {
			// インストールAnalyticsログ
			Date date = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			String installDate = sdf.format(date);
			AnalyticsUtil analyticsUtil = getColoplApplication().getAnalyticsUtil();
			analyticsUtil.setCustomVar(AnalyticsUtil.SLOT_NO1, "installDate", installDate, AnalyticsUtil.SCOPE_PAGE);
			analyticsUtil.trackPageView("/install/a/" + getConfig().getVersionName());
		}

		//set splash loading animation
		ImageView splashImageView = (ImageView) findViewById(R.id.splash_image);
		splashImageView.setBackgroundResource(getApplicationContext().isAUDevice() ? R.drawable.splash_au01 : R.drawable.splash01);
	}
	
	public void onResume(){
		super.onResume();
		if (Config.debuggable) {
			if( System.currentTimeMillis() > Config.getExpireTime() ){
				showExpireApkDialog();
				return;
			}
			getConfig().getSession().signOut();
			if (dialogForDebug == null) {
				LayoutInflater factory = LayoutInflater.from(this);
				final View entryView = factory.inflate(R.layout.dialog, null);
				final EditText edit = (EditText) entryView.findViewById(R.id.dialog_text);
				edit.setText(Config.URL_SETTINGS);
				dialogForDebug = new AlertDialog.Builder(this)
									.setTitle("URL設定")
									.setIcon(R.drawable.kuma)
									.setMessage("サーバのURLを入力してください")
									.setView(entryView)
									.setPositiveButton("OK", new DialogInterface.OnClickListener() {
										@Override
										public void onClick(DialogInterface dialog, int which) {
											Config.URL_SETTINGS = edit.getText().toString();
											Config.allClear(SplashActivity.this);
											UrlConfig.clearAll();
											new Thread(SplashActivity.this).start();
										}
									})
									.create();
			}
			if (!dialogForDebug.isShowing()) {
				dialogForDebug.show();
			}
		} else {
			if( isFirstLaunch ){
				if( ColoplAppInfo.isFromAuOneMarket(this) ){
					showDialogForAcceptance(); // au one market からDLしたアプリの初回起動はダイアログを表示する
				}
				else{
					new Thread(this).start();
				}
			}
			else{
				new Thread(this).start();
				setVersionCookie();
				// ２回目移行の軌道は JSON settings だけは別スレッドで動作させる
				new Thread(new Runnable(){
					@Override
					public void run() {
						getJSONSettings();
					}					
				}).start();
			}
		}
	}
	
	private void showDialogForAcceptance() {
		if( dialogForAcceptance == null ){
			LayoutInflater factory = LayoutInflater.from(this);
			final View view = factory.inflate(R.layout.dialog_acceptance, null);
			dialogForAcceptance = new AlertDialog.Builder(this)
					.setTitle(R.string.confirm)
					.setIcon(R.drawable.kuma)
					.setView(view)	
					.setPositiveButton(R.string.start_app, new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							new Thread(SplashActivity.this).start();
						}
					})
					.create();
			dialogForAcceptance.setOnCancelListener(new DialogInterface.OnCancelListener() {
				@Override
				public void onCancel(DialogInterface dialog) {
					setResult(RESULT_CANCELED);
					finish();
				}
			});
		}
		if( !dialogForAcceptance.isShowing() ){
			dialogForAcceptance.show();
		}
	}
	
    private void showExpireApkDialog() {
    	new AlertDialog.Builder(SplashActivity.this)
    		.setIcon(R.drawable.error_kuma)
    		.setTitle(getString(R.string.apk_expire_dialog_title))
    		.setMessage(getString(R.string.apk_expire_dialog_message))
    		.setCancelable(false)
    		.setPositiveButton(android.R.string.ok,
    				new DialogInterface.OnClickListener() {
    					@Override
    					public void onClick(DialogInterface dialog, int whichButton) {
    						setResult(RESULT_CANCELED);
    						finish();
    					}
    		}).show();
    }

	@Override
	protected void onStart(){
		super.onStart();
	}

	@Override
	public void run() {
		long startTime = System.currentTimeMillis();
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

		if( Config.debuggable || isFirstLaunch ){
			// サーバーから設定情報の取得
			Log.d(TAG, "isFirstLaunch call getJSONSettings");
			boolean result = getJSONSettings();
			setVersionCookie();
			if( !result ){
				dismissProgressDialog();
				finishAfterAlert(getString(R.string.settings_error),
						getString(R.string.settings_error_occurred));
				return;
			}
		}
		
		// 古いクッキーを削除
		setCookie(getConfig().getCookieDomain(), "androidRequestToken", "");

		// 認証（確実に永続化する為、ファイルに保存したクッキーの値を常に利用）
		String cookie = getConfig().getSession().getSid();
		if (cookie != null) {
			setCookie(getConfig().getCookieDomain(), getConfig().getSession()
					.getName(), cookie);
		}

		// ptの値が変わっていたらC2DMをリセットする。
		String pt = getCookie(getConfig().getCookieDomain(),
				getConfig().getSession().getName());
		if (pt == null || !pt.equals(getConfig().getSession().getSid())) {
			if (!C2DMessaging.getRegistrationId(this).equals("")) {
				C2DMessaging.unregister(SplashActivity.this);
			}
		}
		
		/*
		Intent intent = new Intent(this, MainActivity.class);
		if (getConfig().getRequiredVersion() > versionCode) {
			intent.putExtra("url", getConfig().getUrlOfUpgrade());
		} else {
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
			// メールから起動した時
			if (Intent.ACTION_VIEW.equals(getIntent().getAction())) {
				intent.putExtra("url", getIntent().getDataString());
			} else {
				intent.putExtra("url", getConfig().getUrlOfStart());
			}
		}
		
		checkDoCoMoAPIIsAvailable(intent);
				
		startActivity(intent);
		*/
		
		checkDoCoMoAPIIsAvailable();
		setResult(RESULT_OK);
		
		long now = System.currentTimeMillis();
		long duration = now - startTime;
		long splashtime = isFirstLaunch ? MINIMUM_SPLASHTIME_FIRSTTIME : MINIMUM_SPLASHTIME;
		if( now - startTime < splashtime ){
			try {
				Thread.sleep(splashtime - duration);
			} catch (InterruptedException e) {
				Log.e(TAG, e.toString());
			}
		}
		Log.d("-----", "Activity finish!!");
		finish();

	}

	private boolean getJSONSettings(){
		Log.d(TAG, "getJSONSettings -- start --");
		// サーバーから設定情報の取得
		JSONObject settings = null;
		int times = 3;
		for (int i = 0; i < times; i++) {
			settings = getSettings();
			if (settings != null && getConfig().setSettings(settings)) {
				getApplicationContext().setConfigDirty(true);
				break;
			} else if (i == times - 1) {
				return false;
			}
			try {
				Thread.sleep(500);
			} catch (Exception e) {
			}
		}
		return true;
	}
	
	private boolean checkDoCoMoAPIIsAvailable(){
		
		ColoplApplication app = getApplicationContext();
		Log.d("----", "isFirstLaunch() = "+ isFirstLaunch );
		// DOCOMO 端末かつ、Wifi 接続ではない、かつ、起動3回目以上のみ SP モードの利用可否確認を行う
		if( numOfLaunches < 2 || ! DoCoMoAPI.isAvailableDoCoMoAPI(app) ){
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
		
		if( resultInfo == null || (! resultInfo.isNeedToAuthroize() && !resultInfo.isNeedToAuthroizeAll()) ) { // 何らかのエラー もしくは すでに承認済みの場合
			return false;
		}

		final String url = resultInfo.getUrlForAuthorize();
		getApplicationContext().setUrlOfShowSPModeDialog(url);

		return false;
	}
	
	/**
	 * ネットワークタイムアウトが発生した場合に実行するタスク
	 */
	private class NetworkTimeoutTask implements Runnable {
		@Override
		public void run() {
			if( SplashActivity.this.isFinishing() ){
				return;
			}
			getColoplApplication().getAnalyticsUtil().trackPageView("/error/start/a/" + getConfig().getVersionName());
			new AlertDialog.Builder(SplashActivity.this)
					.setIcon(R.drawable.error_kuma)
					.setTitle(getString(R.string.network_error))
					.setMessage(getString(R.string.network_error_occurred))
					.setCancelable(false)
					// 再試行
					.setNeutralButton(R.string.retry,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog,
										int whichButton) {
									showProgressDialog(getString(R.string.waiting_for_network));
									new Thread(SplashActivity.this).start();
								}
							})
					// アプリ終了
					.setNegativeButton(R.string.quit_app,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog,
										int whichButton) {
									setResult(RESULT_CANCELED);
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
				if( SplashActivity.this.isFinishing() ){
					return;
				}
				getColoplApplication().getAnalyticsUtil().trackPageView("/error/start/a/" + getConfig().getVersionName());
				new AlertDialog.Builder(SplashActivity.this)
						.setIcon(R.drawable.error_kuma)
						.setTitle(title)
						.setMessage(message)
						.setCancelable(false)
						.setNeutralButton(R.string.quit_app,
								new DialogInterface.OnClickListener() {
									@Override
									public void onClick(DialogInterface dialog,
											int whichButton) {
										setResult(RESULT_CANCELED);
										finish();
									}
								}).show();
			}
		});
	}

	
	private void setVersionCookie() {
		String versionString = Integer.toString(getConfig().getVersionCode());
		setCookie(getConfig().getCookieDomain(), getConfig().getAppVersionCookieName(), versionString);
		setCookie(getConfig().getCookieDomain(), getConfig().getAppTypeCookieName(), getConfig().getAppTypeCookieValue());
	}

	private ColoplApplication getColoplApplication() {
		return (ColoplApplication) getApplication();
	}
}
