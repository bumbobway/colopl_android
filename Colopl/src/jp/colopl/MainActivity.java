package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * webViewでコロプラを表示するメインActivity
 */
public class MainActivity extends ColoplActivity implements LocationListener {
	private User user;
	private WebView webView;
	private LocationManager locationManager;
	private static Timer sendLocationsTimer;
	private static Timer updateTokenTimer;
	private List<Location> locations;
	private long requestLocationUpdatesStarted;

	private static final int MENU_ID_TOP		= (Menu.FIRST + 1);
	private static final int MENU_ID_MAIN		= (Menu.FIRST + 2);
	private static final int MENU_ID_CHECK_IN	= (Menu.FIRST + 3);
	private static final int MENU_ID_HOOD		= (Menu.FIRST + 4);
	private static final int MENU_ID_SPECIAL	= (Menu.FIRST + 5);
	private static final int MENU_ID_SETTINGS	= (Menu.FIRST + 6);
	private static final int MENU_ID_MARKET		= (Menu.FIRST + 7);
	private static final int MENU_ID_BOARD		= (Menu.FIRST + 8);
	private static final int MENU_ID_LINK		= (Menu.FIRST + 9);
	private static final int MENU_ID_HELP		= (Menu.FIRST + 10);
	private static final int MENU_ID_SIGN_OUT	= (Menu.FIRST + 11);

	/* Native Locationライブラリ */
	static {
		System.loadLibrary("location");
	}

	private class webViewClient extends WebViewClient {
		@Override
		public void onLoadResource(WebView wv, String url){
			// クッキーにリクエスト時間をセット
			// （リクエスト時間を出来る限り最新に保つ念の為。）
			setCookie(Config.cookie.domain, Config.token.name, Config.token.generate());
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)	 {
			if (url.startsWith("mailto:")) {
				Intent intent = new Intent (Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			} else if (url.startsWith(Config.url.checkInLink)) {
				// 位置登録のwebリンクを押下した場合
				if (isEmulator()) {
					toast(errorCode("4-1")+getString(R.string.emulator_is_not_allowed));
				} else {
					locations = new ArrayList<Location>();
					requestLocationUpdates(null);
				}
				return true;
			}
			return false;
		}
	}

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name_long));
		Intent intent = getIntent();
		user = User.getInstance();

		getWindow().requestFeature(Window.FEATURE_PROGRESS);
		setContentView(R.layout.webview);
		getWindow().setFeatureInt(Window.FEATURE_PROGRESS, Window.PROGRESS_VISIBILITY_ON); 

		webView = (WebView)findViewById(R.id.webview);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new webViewClient());
		webView.setWebChromeClient(new WebChromeClient() {
			public void onProgressChanged(WebView view, int progress) {
				MainActivity.this.setProgress(progress * 100);
			}
		});
		webView.loadUrl(Config.token.add(intent.getStringExtra("url")));

		// 指定時間毎にリクエストタイムを暗号化したものをクッキーにセット
		updateTokenTimer = new Timer();
		updateTokenTimer.schedule(
			new TimerTask() {
				public void run() {
					setCookie(Config.cookie.domain, Config.token.name, Config.token.generate());
				}
			}, 0, Config.token.update
		);
	}

	// メニューボタン押下時に実行
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		menu.add(Menu.NONE, MENU_ID_TOP,	  Menu.NONE, R.string.top	  ).setIcon(R.drawable.top);
		menu.add(Menu.NONE, MENU_ID_MAIN,	  Menu.NONE, R.string.main	  ).setIcon(R.drawable.main);
		menu.add(Menu.NONE, MENU_ID_CHECK_IN, Menu.NONE, R.string.check_in).setIcon(R.drawable.checkin);
		menu.add(Menu.NONE, MENU_ID_HOOD,	  Menu.NONE, R.string.hood	  ).setIcon(R.drawable.hood);
		menu.add(Menu.NONE, MENU_ID_SPECIAL,  Menu.NONE, R.string.special ).setIcon(R.drawable.special);
		menu.add(Menu.NONE, MENU_ID_SETTINGS, Menu.NONE, R.string.settings);
		menu.add(Menu.NONE, MENU_ID_MARKET,	  Menu.NONE, R.string.market  );
		menu.add(Menu.NONE, MENU_ID_BOARD,	  Menu.NONE, R.string.board	  );
		menu.add(Menu.NONE, MENU_ID_LINK,	  Menu.NONE, R.string.link	  );
		menu.add(Menu.NONE, MENU_ID_HELP,	  Menu.NONE, R.string.help	  );
		//menu.add(Menu.NONE, MENU_ID_SIGN_OUT, Menu.NONE, R.string.sign_out);
		return super.onCreateOptionsMenu(menu); 
	}

	//メニューアイテム押下時に実行
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case MENU_ID_TOP:
				webView.loadUrl(user.addParameters(Config.url.top));
				return true;
			case MENU_ID_MAIN:
				webView.loadUrl(user.addParameters(Config.url.main));
				return true;
			case MENU_ID_CHECK_IN:
				if (isEmulator()) {
					toast(errorCode("4-2")+getString(R.string.emulator_is_not_allowed));
				} else {
					locations = new ArrayList<Location>();
					requestLocationUpdates(null);
				}
				return true;
			case MENU_ID_HOOD:
				webView.loadUrl(user.addParameters(Config.url.hood));
				return true;
			case MENU_ID_SPECIAL:
				webView.loadUrl(user.addParameters(Config.url.special));
				return true;
			case MENU_ID_SETTINGS:
				webView.loadUrl(user.addParameters(Config.url.setting));
				return true;
			case MENU_ID_MARKET:
				webView.loadUrl(user.addParameters(Config.url.market));
				return true;
			case MENU_ID_BOARD:
				webView.loadUrl(user.addParameters(Config.url.board));
				return true;
			case MENU_ID_LINK:
				webView.loadUrl(user.addParameters(Config.url.link));
				return true;
			case MENU_ID_HELP:
				webView.loadUrl(String.format(Config.url.help, user.getId(), user.getUid()));
				return true;
			case MENU_ID_SIGN_OUT:
				user.signOut();
				finish();
				startActivity(new Intent(app, AuthActivity.class));
				return true;
		}
		return super.onOptionsItemSelected(item);
	}

	// 現在位置をリクエスト
	private void requestLocationUpdates(String locationProvider) {
		removeLocationUpdates();

		if (allowMockLocation()) {
			toast(errorCode("4-3")+getString(R.string.mock_location_not_allowed));
			return;
		}
		
		if (!networkIsConnected()) {
			toast(errorCode("4-4")+getString(R.string.network_error_occurred));
			return;
		}

		locationProvider = updateLocation(locationProvider, 0, 0);
 		if (locationProvider == null) {
 			alert(errorCode("4-5"), getString(R.string.cannot_access_location));
 		} else {
 			requestLocationUpdatesStarted = System.currentTimeMillis();
 			scheduleSendLocationsTimer();

 			// ダイアログ表示
 			progressDialog = new ProgressDialog(this);
 			progressDialog.setIndeterminate(true);
 			int msg = locationProvider.equals("gps") ? R.string.checking_in_with_gps : R.string.checking_in_with_wifi;
 			progressDialog.setMessage(getString(msg));
 			if (locationProvider.equals("gps") && locationManager.isProviderEnabled("network")) {
 				progressDialog.setButton(getString(R.string.use_wifi), new DialogInterface.OnClickListener(){
 					public void onClick(DialogInterface dialog, int whichButton) {
 						requestLocationUpdates("network");
 					}
 				});
 			}
 			progressDialog.setButton2(getString(R.string.cancel), new DialogInterface.OnClickListener(){
 				public void onClick(DialogInterface dialog, int whichButton) {
 					removeLocationUpdates();
 				}
 			});
			progressDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
				public void onCancel(DialogInterface dialog) {
 					removeLocationUpdates();
				}
			});
 			progressDialog.show();
 		}
	}

	// Location Updates開始
	private native String updateLocation(String locationProvider, long minTime, float minDistance);

	// 現在位置取得時に実行
	@Override
	public void onLocationChanged(Location location) {
		if (allowMockLocation()) return;

		float accuracy = location.getAccuracy();
		if (accuracy > Config.validLocation.accuracy) return;

		long timestamp = location.getTime();
		if ((System.currentTimeMillis() - timestamp) > Config.validLocation.timestamp) return;

		locations.add(location);

		if (locations.size() == 5
		|| (locations.size() > 0 && (System.currentTimeMillis()-requestLocationUpdatesStarted) > Config.checkIn.wait)
		) {
			sendLocations();
		}
	}

	// LocationListenerの実装に必要なメソッド
	@Override public void onProviderDisabled(String provider) {}
	@Override public void onProviderEnabled(String provider) {}
	@Override public void onStatusChanged(String provider, int status, Bundle extras) {}

	// Location listeningを中止
	private void removeLocationUpdates() {
		if (locationManager != null) {
			locationManager.removeUpdates(this);
		}
		if (progressDialog != null && progressDialog.isShowing()) {
			progressDialog.dismiss();
		}
		if (sendLocationsTimer != null) {
			sendLocationsTimer.cancel();
			sendLocationsTimer = null;
		}
	}

	// キー押下時
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			// 戻るボタン押下時
			if (webView.canGoBack()) {
				webView.goBack();
			} else {
				finish();
			}
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	// 送信するロケーションデータの取得
	private native String getLocations();

	// 位置情報をサーバーに送信
	private void sendLocations() {
		// 位置情報のアップデート中止
		removeLocationUpdates();

		String locations = getLocations();
		if (locations == null) {
			toast(errorCode("4-6")+getString(R.string.system_error_occurred));
		} else {
			String cookie = Config.session.name+"="+user.getSid();
			List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
			postData.add(new BasicNameValuePair("location", getLocations()));
			String param = "?id="+String.valueOf(user.getId())+"&uid="+String.valueOf(user.getUid());
			final String response = HTTP.post(Config.url.checkIn+param, postData, cookie);
			if (response.startsWith("http")) {
				webView.loadUrl(response.trim());
			} else {
				toast(errorCode("4-7")+getString(R.string.system_error_occurred));
			}
		}
	}

	// 位置情報送信タイマーの開始
	private void scheduleSendLocationsTimer() {
		sendLocationsTimer = new Timer();
		sendLocationsTimer.schedule(new SendLocationsTask(), Config.checkIn.wait);
	}

	// 位置情報送信タスク
	private class SendLocationsTask extends TimerTask {
		public void run() {
			handler.post(new Runnable() {
				@Override
				public void run() {
					if (locations.size() > 0) {
						sendLocations();
					}
				}
			});
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		user = null;
		webView.clearCache(true);
		webView.destroy();
		webView = null;
		locationManager = null;
		if (sendLocationsTimer != null) {
			sendLocationsTimer.cancel();
			sendLocationsTimer = null;
		}
		if (updateTokenTimer != null) {
			updateTokenTimer.cancel();
			updateTokenTimer = null;
		}
		locations = null;
	}
}
