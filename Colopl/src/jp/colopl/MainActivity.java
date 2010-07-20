package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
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
	private ProgressDialog progressDialog;
	private LocationManager locationManager;
	private static Timer checkInTimer;
	private Handler handler = new Handler();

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

	@Override
	public void onResume() {
		super.onResume();
		// resume時にrequest timeを指定しないと、アイドル状態からの復帰時にrequest timeがexpireする
		setCookie(Config.cookie.domain, Config.token.name, Config.token.generate());
	}

	private class webViewClient extends WebViewClient {
		@Override
		public void onLoadResource(WebView wv, String url){
			// cookieにrequest timeを指定
			setCookie(Config.cookie.domain, Config.token.name, Config.token.generate());
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)	 {	
			// 位置登録のwebリンクを押下した場合
			if (url.startsWith(Config.url.checkInLink)) {
				if (MainActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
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
		menu.add(Menu.NONE, MENU_ID_SIGN_OUT, Menu.NONE, R.string.sign_out);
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
				if (MainActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
					removeLocationUpdates();
					startCheckInTimer();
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
				startActivity(new Intent(MainActivity.this, AuthActivity.class));
				return true;
		}
		return super.onOptionsItemSelected(item);
	}

	// 現在位置を取得
	private void requestLocationUpdates(String locationProvider) {
		locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

		// 利用する位置情報タイプが指定されていない場合、精度の高い方を優先的に利用
		if (locationProvider == null) {
			Criteria criteria = new Criteria();
			criteria.setAccuracy(Criteria.ACCURACY_FINE);
			locationProvider = locationManager.getBestProvider(criteria, true);
		}

		// GPSもWIFIも利用できない場合
		if (locationProvider == null) {
			alert(getString(R.string.error), getString(R.string.cannot_access_location));

		} else {
			// ダイアログ表示
			progressDialog = new ProgressDialog(this);
			progressDialog.setIndeterminate(true);
			int msg = locationProvider.equalsIgnoreCase("gps") ? R.string.checking_in_with_gps : R.string.checking_in_with_wifi;
			progressDialog.setMessage(getString(msg));
			if (locationProvider.equalsIgnoreCase("gps") && locationManager.isProviderEnabled("network")) {
				progressDialog.setButton(getString(R.string.use_wifi), new DialogInterface.OnClickListener(){
					public void onClick(DialogInterface dialog, int whichButton) {
						removeLocationUpdates();
						requestLocationUpdates("network");
					}
				});
			}
			progressDialog.setButton2(getString(R.string.cancel), new DialogInterface.OnClickListener(){
				public void onClick(DialogInterface dialog, int whichButton) {
					removeLocationUpdates();
				}
			});
			progressDialog.show();

			// 位置取得開始
			locationManager.requestLocationUpdates(locationProvider, 0, 0, this);
		}
	}

	// 現在位置取得時に実行
	@Override
	public void onLocationChanged(Location location) {
		// 精度チェック
		float accuracy = location.getAccuracy();
		if (accuracy > Config.validLocation.accuracy) return;

		// タイムスタンプチェック
		float timestamp = location.getTime();
		if ((System.currentTimeMillis() - timestamp) > Config.validLocation.timestamp) return;

		// 位置情報のアップデートを中止
		removeLocationUpdates();

		// 位置情報
		String json =
			"[{ \"coords\":{ \"accuracy\":"+String.valueOf(accuracy)
			+", \"altitude\":"+String.valueOf(location.getAltitude())
			+", \"altitudeAccuracy\":null"
			+", \"heading\":"+String.valueOf(location.getBearing())
			+", \"latitude\":"+String.valueOf(location.getLatitude())
			+", \"longitude\":"+String.valueOf(location.getLongitude())
			+", \"speed\":"+String.valueOf(location.getSpeed())
			+" }, \"timestamp\":"+String.valueOf(timestamp)+"}]";

		// 位置登録実行
		try {
			json = Crypto.encrypt(json);
			String cookie = Config.session.name+"="+user.getSid();
			List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
			postData.add(new BasicNameValuePair("location", json));
			String param = "?id="+String.valueOf(user.getId())+"&uid="+String.valueOf(user.getUid());
			final String response = HTTP.post(Config.url.checkIn+param, postData, cookie);
			if (response.startsWith("http")) {
				webView.loadUrl(response.trim());
			} else {
				toast(getString(R.string.system_error_occurred));
			}
		} catch(Exception e) {
			toast(getString(R.string.system_error_occurred));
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
		if (checkInTimer != null) {
			checkInTimer.cancel();
			checkInTimer = null;
		}
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			// 戻るボタン押下時
			if (webView.canGoBack()) {
				webView.goBack();
			} else {
				setResult(RESULT_OK, new Intent());
				finish();       
			}
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	public void onStop() {
		super.onStop();
		removeLocationUpdates();
	}

	private void startCheckInTimer() {
		checkInTimer = new Timer();
		checkInTimer.schedule(new CheckInTimeoutTask(), Config.checkIn.timeout);
	}

	private class CheckInTimeoutTask extends TimerTask {
		public void run() {
			handler.post(new Runnable() {
				@Override
				public void run() {
					new AlertDialog.Builder(MainActivity.this)
						.setTitle(getString(R.string.waiting_for_location))
						.setMessage(getString(R.string.long_time_to_get_location))
						.setCancelable(true)
						// 続ける
						.setNeutralButton(R.string.cont,
						  new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int whichButton){
								startCheckInTimer();
							}
						})
						// キャンセル
						.setNegativeButton(R.string.cancel,
						  new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int whichButton){
								removeLocationUpdates();
							}
						}
					).show();
				}
			});
		}
	}
}
