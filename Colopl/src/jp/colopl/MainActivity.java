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
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebHistoryItem;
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
	private String locationToken;
	private String checkinUrl;
	private List<String> browserHistory;

	private static final int MENU_ID_BACK		= (Menu.FIRST + 1);
	private static final int MENU_ID_RELOAD		= (Menu.FIRST + 2);
	private static final int MENU_ID_FORWARD	= (Menu.FIRST + 3);
	private static final int MENU_ID_HOME		= (Menu.FIRST + 4);
	private static final int MENU_ID_CHECK_IN	= (Menu.FIRST + 5);
	private static final int MENU_ID_MENU		= (Menu.FIRST + 6);
	private static final int MENU_ID_SIGN_OUT	= (Menu.FIRST + 7);

	
	/* Native Locationライブラリ */
	static {
		System.loadLibrary("location");
	}

	// 送信するロケーションデータの取得
	private native String getLocations();
	// LocationManagerのインスタンス取得
	private native Object getLocationService();
	
	private String tempGetOauthToken()
	{
		String sessionName = getConfig().getSession().getName(); 
		String sid = getConfig().getSession().getSid();
		
		return sid;
	}
	
	private class webViewClient extends WebViewClient {
		@Override
		public void onLoadResource(WebView wv, String url){
			
			if (url.contains("&button=")){
				String data = HTTP.get(url, getConfig().getOauthToken());
				webView.loadDataWithBaseURL(url, data, "text/html", "utf-8", url);
				int i = 9;
				++i;
			}
			
		}
		 
		
		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)	 {			
			
			if (url.startsWith("mailto:")) {
				Intent intent = new Intent (Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			} 			
			else if (url.startsWith("colopl:")) {
				
				// TODO figure out how to use intent filter effectively here. 
				// for now I am going to manually determine the proper action
				
//				Intent intent = new Intent (Intent.ACTION_VIEW, Uri.parse(url));
//				startActivity(intent);
				
				
				// TODO test for error conditions here and use toast error codes
				
				Uri uri = Uri.parse(url);
				String host = uri.getHost();
				if (host.startsWith("checkin.")) {
					if (isEmulator()) {
						toast(errorCode("4-1")+getString(R.string.emulator_is_not_allowed));
					} 
					else {
						locationToken = uri.getQueryParameter("locationToken");
						
						String checkinType = uri.getLastPathSegment();
						String postUrl = "";
						if (checkinType.compareTo("multicastCheckin") == 0) {
							postUrl = getConfig().getMulticastCheckinPostUrl();
						}
						else {
							postUrl = getConfig().getSingleCheckinPostUrl();
						}
						
						if (postUrl.length() > 0)
						{
							// TODO find a cleaner way to replace this, use a regular expression to find the pattern of either last slash or {abc*}
							// aka: postUrl.lastIndexOf('/') or postUrl.split(expr, max) 
							checkinUrl = postUrl.replace("{locationToken}", locationToken);
						}
						// use the most recent checkinUrl, whether the above has failed or not
						if (checkinUrl.length() > 0)
						{
							requestLocationUpdates();
						}
					}
				}
				
				int i = 9;
				++i;
				
				return true;
				//Intent = new Intent (Intent.ACTION_VIEW, )
			}			
			// TODO get a proper URL from kubo-san through the settings
			// TODO single app checkin
			else if (url.endsWith("multicastAppCheckin")) {
				
				// 位置登録のwebリンクを押下した場合
				if (isEmulator()) {
					toast(errorCode("4-1")+getString(R.string.emulator_is_not_allowed));
				} else 
				{
					requestLocationUpdates();
				}
				return true;
			} 
			else {
				
				loadURLWithOauth(url);
				return true;
			}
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
			@Override
			public void onProgressChanged(WebView view, int progress) {
				MainActivity.this.setProgress(progress * 100);
			}
		});
		
		String mainUrl = intent.getStringExtra("url");
		loadURLWithOauth(mainUrl);
	}

	// メニューボタン押下時に実行
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {

		menu.add(Menu.NONE, MENU_ID_BACK,	  	Menu.NONE, R.string.back).setIcon(R.drawable.back);
		menu.add(Menu.NONE, MENU_ID_RELOAD,	  	Menu.NONE, R.string.reload).setIcon(R.drawable.reload);
		menu.add(Menu.NONE, MENU_ID_FORWARD, 	Menu.NONE, R.string.forward).setIcon(R.drawable.forward);
		menu.add(Menu.NONE, MENU_ID_HOME,	  	Menu.NONE, R.string.home).setIcon(R.drawable.home);
		menu.add(Menu.NONE, MENU_ID_CHECK_IN,  	Menu.NONE, R.string.check_in).setIcon(R.drawable.checkin);
		menu.add(Menu.NONE, MENU_ID_MENU,  		Menu.NONE, R.string.menu).setIcon(R.drawable.menu);
		if (Config.debuggable) {
			menu.add(Menu.NONE, MENU_ID_SIGN_OUT, Menu.NONE, R.string.sign_out);
		}
		return super.onCreateOptionsMenu(menu); 
	}

	@Override
	public boolean onPrepareOptionsMenu(Menu menu) {
		MenuItem backButton = menu.findItem(MENU_ID_BACK);
		if (backButton != null)
		{
			backButton.setEnabled(webView.canGoBack());
		}

		MenuItem forwardButton = menu.findItem(MENU_ID_FORWARD);
		if (backButton != null)
		{
			backButton.setEnabled(webView.canGoBack());
		}

		
		return super.onPrepareOptionsMenu(menu);
	}
	//メニューアイテム押下時に実行
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
		case MENU_ID_BACK:
			if (webView.canGoBack()) {
				goBackWithOauth();
			}
			return true;
		case MENU_ID_RELOAD:
			webView.reload();
			return true;
		case MENU_ID_FORWARD:
			if (webView.canGoForward()) {
				goForwardWithOauth();
			}
			return true;
		case MENU_ID_HOME:
			String home = getConfig().getStartUrl();
			loadURLWithOauth(home);
			return true;
		case MENU_ID_CHECK_IN:
			//TODO check if main page, then do multicast checkin, else do single checkin.
			//TODO need way to get token for single checkin on any page
			return true;
		case MENU_ID_MENU:
			webView.loadUrl("javascript:(showMenu())()"); 
			return true;			
		case MENU_ID_SIGN_OUT:
			getConfig().getSession().signOut();
			finish();
			startActivity(new Intent(this, AuthActivity.class));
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
						@Override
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
			locationManager.requestLocationUpdates(provider, 5000, 1, this);
		}
		
		// タイマーの起動:一定時間以上経過したらサーバに位置情報を送信する
		timer = new Timer();
		timer.schedule(new TimerTask() {
			@Override
			public void run() {
				// UIスレッドで実行
				handler.post(new Runnable() {
					@Override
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
											@Override
											public void onClick(DialogInterface dialog, int whichButton){
												dialog.dismiss();
											}
										}
								).setNeutralButton(R.string.retry,
										new DialogInterface.OnClickListener() {
											@Override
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
			@Override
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

		if ((System.currentTimeMillis() - pressedLocationButtonAt) > getConfig().getCheckInWait()) {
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
				goBackWithOauth();
			} else {
				finish();
			}
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}
	
	private void goBackWithOauth() {
		WebBackForwardList history = webView.copyBackForwardList();
		if (history != null) {
			int pageIndex = history.getCurrentIndex();
			if (pageIndex > 0) {
				WebHistoryItem page = history.getItemAtIndex(pageIndex - 1);
				if (page != null) {
					String url = page.getUrl();
					loadURLWithOauth(url);
				}
			}
		}
	}
	
	private void goForwardWithOauth() {
		WebBackForwardList history = webView.copyBackForwardList();
		if (history != null) {
			int pageIndex = history.getCurrentIndex();
			WebHistoryItem page = history.getItemAtIndex(pageIndex + 1 );
			if (page != null) {
				String url = page.getUrl(); 
				loadURLWithOauth(url);
			}
		}
	}	
	
	private void loadURLWithOauth(String url) {
		String data = HTTP.get(url, getConfig().getOauthToken());
		webView.loadDataWithBaseURL(url, data, "text/html", "utf-8", url);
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
					
					List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
					postData.add(new BasicNameValuePair("location", getLocations()));

					final String response = HTTP.post(checkinUrl, postData, getConfig().getOauthToken());
					if (response.startsWith("http")) {
						loadURLWithOauth(response.trim());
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
