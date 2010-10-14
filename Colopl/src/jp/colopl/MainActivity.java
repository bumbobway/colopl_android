package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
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
	private WebView webView;
	private LocationManager locationManager;
	private List<Location> locations;
	private Timer timer;
	private long pressedLocationButtonAt;
	/* 位置情報の2重送信防止 */
	private boolean sentLocationData;
	/* HTC Desireのバグ回避のため */
	private WakeLock wakelock;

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
	private static final int MENU_LOCATION_STATUS	= (Menu.FIRST + 12);

	/* Native Locationライブラリ */
	static {
		System.loadLibrary("location");
	}

	// 送信するロケーションデータの取得
	private native String getLocations();
	// LocationManagerのインスタンス取得
	private native Object getLocationService();
	
	private class webViewClient extends WebViewClient {
		@Override
		public void onLoadResource(WebView wv, String url){
			// クッキーにリクエスト時間をセット
			// （リクエスト時間を出来る限り最新に保つ念の為。）
			//setCookie(getConfig().getCookieDomain(), getConfig().getTokenName(), getConfig().generateToken());
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)	 {
			// クッキーにリクエスト時間をセット
			setCookie(getConfig().getCookieDomain(), getConfig().getTokenName(), getConfig().generateToken());
			if (url.startsWith("mailto:")) {
				Intent intent = new Intent (Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			} else if (url.startsWith(getConfig().getUrlOfCheckInLink())) {
				// 位置登録のwebリンクを押下した場合
				if (isEmulator()) {
					toast(errorCode("4-1")+getString(R.string.emulator_is_not_allowed));
				} else {
					requestLocationUpdates();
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

		getWindow().requestFeature(Window.FEATURE_PROGRESS);
		setContentView(R.layout.webview);
		getWindow().setFeatureInt(Window.FEATURE_PROGRESS, Window.PROGRESS_VISIBILITY_ON); 

		webView = (WebView)findViewById(R.id.webview);
		webView.getSettings().setDefaultFontSize(20);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new webViewClient());
		webView.setWebChromeClient(new WebChromeClient() {
			public void onProgressChanged(WebView view, int progress) {
				MainActivity.this.setProgress(progress * 100);
			}
		});
		webView.loadUrl(intent.getStringExtra("url"));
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
		if (Config.debuggable) {
			menu.add(Menu.NONE, MENU_ID_SIGN_OUT, Menu.NONE, R.string.sign_out);
			menu.add(Menu.NONE, MENU_LOCATION_STATUS , Menu.NONE, "位置情報");
		}
		return super.onCreateOptionsMenu(menu); 
	}

	//メニューアイテム押下時に実行
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case MENU_ID_TOP:
				webView.loadUrl(getConfig().getUrlOfTop());
				return true;
			case MENU_ID_MAIN:
				webView.loadUrl(getConfig().getUrlOfMain());
				return true;
			case MENU_ID_CHECK_IN:
				if (isEmulator()) {
					toast(errorCode("4-2")+getString(R.string.emulator_is_not_allowed));
				} else {
					requestLocationUpdates();
				}
				return true;
			case MENU_ID_HOOD:
				webView.loadUrl(getConfig().getUrlOfHood());
				return true;
			case MENU_ID_SPECIAL:
				webView.loadUrl(getConfig().getUrlOfSpecial());
				return true;
			case MENU_ID_SETTINGS:
				webView.loadUrl(getConfig().getUrlOfSetting());
				return true;
			case MENU_ID_MARKET:
				webView.loadUrl(getConfig().getUrlOfMarket());
				return true;
			case MENU_ID_BOARD:
				webView.loadUrl(getConfig().getUrlOfBoard());
				return true;
			case MENU_ID_LINK:
				webView.loadUrl(getConfig().getUrlOfLink());
				return true;
			case MENU_ID_HELP:
				webView.loadUrl(getConfig().getUrlOfHelp());
				return true;
			case MENU_ID_SIGN_OUT:
				getConfig().getSession().signOut();
				finish();
				startActivity(new Intent(this, AuthActivity.class));
				return true;
			case MENU_LOCATION_STATUS:
				startActivity(new Intent(this, LocationStatusActivity.class));
				return true;
		}
		return super.onOptionsItemSelected(item);
	}

	// 現在位置をリクエスト
	private void requestLocationUpdates() {
		sentLocationData = false;
		locations = new ArrayList<Location>();
		pressedLocationButtonAt = System.currentTimeMillis();
		removeLocationUpdates();

		if (allowMockLocation()) {
			toast(errorCode("4-3")+getString(R.string.mock_location_not_allowed));
			return;
		}
		
		if (!networkIsConnected()) {
			toast(errorCode("4-4")+getString(R.string.network_error_occurred));
			return;
		}
		locationManager = (LocationManager)getLocationService();
		List<String> providers = locationManager.getProviders(true);
		if (providers.size() == 0) {
			new AlertDialog.Builder(MainActivity.this)
			.setTitle(getString(R.string.location_error_title))
			.setMessage(getString(R.string.cannot_access_location))
			.setCancelable(true)
			.setNeutralButton(R.string.ok,
					new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int whichButton){
							dialog.dismiss();
						}
					}
			).show();
			return;
		}
		PowerManager pm = (PowerManager)getSystemService(Context.POWER_SERVICE);
		wakelock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, this.getClass().getName());
		wakelock.acquire();
		for (String provider : providers) {
			locationManager.requestLocationUpdates(provider, 1000, 1, this);
		}
		
		// タイマーの起動:一定時間以上経過したらサーバに位置情報を送信する
		timer = new Timer();
		timer.schedule(new TimerTask() {
			@Override
			public void run() {
				// UIスレッドで実行
				handler.post(new Runnable() {
					public void run() {
						if (locations.size() > 0) {
							sendLocations();
						} else {
							removeLocationUpdates();
							new AlertDialog.Builder(MainActivity.this)
								.setTitle(getString(R.string.location_error_title))
								.setMessage(getString(R.string.cannot_get_location))
								.setCancelable(true)
								.setNegativeButton(R.string.cancel,
										new DialogInterface.OnClickListener() {
											public void onClick(DialogInterface dialog, int whichButton){
												dialog.dismiss();
											}
										}
								).setNeutralButton(R.string.retry,
										new DialogInterface.OnClickListener() {
											public void onClick(DialogInterface dialog, int whichButton){
												requestLocationUpdates();
											}
								}).show();
						}
					}
				});
			}
		}, getConfig().getCheckInTimeout());
		
		// ダイアログ表示
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);			
		progressDialog.setMessage(getString(R.string.getting_loaction));
		progressDialog.setButton2(getString(R.string.cancel), new DialogInterface.OnClickListener(){
			public void onClick(DialogInterface dialog, int whichButton) {
				timer.cancel();
				removeLocationUpdates();
			}
		});
		progressDialog.show();
	}

	// 現在位置取得時に実行
	@Override
	public void onLocationChanged(Location location) {
		if (allowMockLocation()) return;

		float accuracy = location.getAccuracy();
		if (accuracy > getConfig().getValidLocationAccuracy()) return;

		if ((System.currentTimeMillis() - location.getTime()) > getConfig().getValidLocationTimestamp()) return;

		locations.add(location);

		if (locations.size() >= 5 
				|| (System.currentTimeMillis() - pressedLocationButtonAt) > getConfig().getCheckInWait()) {
			timer.cancel();
			sendLocations();
		}
	}

	// LocationListenerの実装に必要なメソッド
	@Override public void onProviderDisabled(String provider) {}
	@Override public void onProviderEnabled(String provider) {}
	@Override public void onStatusChanged(String provider, int status, Bundle extras) {}

	// Location listeningを中止
	private void removeLocationUpdates() {
		if (wakelock != null && wakelock.isHeld()) {
			wakelock.release();
		}
		if (locationManager != null) {
			locationManager.removeUpdates(this);
		}
		if (progressDialog != null && progressDialog.isShowing()) {
			progressDialog.dismiss();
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

	// 位置情報をサーバーに送信
	private synchronized void sendLocations() {
		// 位置情報のアップデート中止
		removeLocationUpdates();
		if (sentLocationData) return;
		sentLocationData = true;
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);			
		progressDialog.setMessage(getString(R.string.sending_loaction));
		progressDialog.show();
		new Thread(new Runnable() {
			@Override
			public void run() {
				String locations = getLocations();
				if (locations == null) {
					progressDialog.dismiss();
					toast(errorCode("4-6")+getString(R.string.system_error_occurred));
				} else {
					String cookie = getConfig().getSession().getName()+"="+getConfig().getSession().getSid();
					List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
					postData.add(new BasicNameValuePair("location", getLocations()));
					postData.add(new BasicNameValuePair(getConfig().getTokenName(), getConfig().generateToken()));
					final String response = HTTP.post(getConfig().getUrlOfCheckIn(), postData, cookie);
					if (response.startsWith("http")) {
						webView.loadUrl(response.trim());
					} else {
						progressDialog.dismiss();
						webView.loadData(response, "text/html", "UTF-8");
						toast(errorCode("4-7")+getString(R.string.system_error_occurred));
					}
				}
				progressDialog.dismiss();
			}
		}).start();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		webView.clearCache(true);
		webView.destroy();
		webView = null;
		locationManager = null;
		locations = null;
	}
}
