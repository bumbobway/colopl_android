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
import android.graphics.Bitmap;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.webkit.JsResult;
import android.webkit.WebBackForwardList;
import android.webkit.WebChromeClient;
import android.webkit.WebHistoryItem;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;

/**
 * webViewでコロプラを表示するメインActivity
 */
public class MainActivity extends ColoplActivity implements LocationListener {
	private WebView webView;
	private LocationManager locationManager;
	private List<Location> locations;
	private Timer timer;
	private Timer messageTimer;
	private long pressedLocationButtonAt;
	/* 位置情報の2重送信防止 */
	private boolean sentLocationData;
	/* HTC Desireのバグ回避のため */
	private WakeLock wakelock;
	private String checkinUrl;
	
	private AlertDialog alert;
	private boolean existsToggleMenu;
	private int timerCounter;
	
	private ImageButton backButton;
	private ImageButton forwardButton;
	private ImageButton homeButton;
	private ImageButton checkinButton;
	private ImageButton menuButton;
	private boolean reloadOnStartLoad;
	
	private static final int MENU_ID_RELOAD					= (Menu.FIRST + 1);
	private static final int MENU_ID_LOCATION_MENU			= (Menu.FIRST + 2);
	private static final int MENU_ID_SIGN_OUT				= (Menu.FIRST + 3);

	
	/* Native Locationライブラリ */
	static {
		System.loadLibrary("location");
	}

	// 送信するロケーションデータの取得
	private native String getLocations();
	// LocationManagerのインスタンス取得
	private native Object getLocationService();
		
	private class ColoplWebViewClient extends WebViewClient {
		@Override
		public void onLoadResource(WebView wv, String url){
			// 10分以上放置してリロードしたときにクッキー切れになるため
			setCookie(getConfig().getCookieDomain(), getConfig().getAndroidTokenCookieName(), getConfig().generateToken());
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url)	 {
			setCookie(getConfig().getCookieDomain(), getConfig().getAndroidTokenCookieName(), getConfig().generateToken());
			if (url.startsWith(getConfig().getUrlOfSingleCheckInLink())) {
				// 位置登録のwebリンクを押下した場合
				if (isEmulator()) {
					toast(errorCode("4-1")+getString(R.string.emulator_is_not_allowed));
				} else {
					checkinUrl = getConfig().getUrlOfSingleCheckInPost() + url.replace(getConfig().getUrlOfSingleCheckInLink(), "");
					requestLocationUpdates();
				} 							
				return true;
			}
			if (url.startsWith(getConfig().getUrlOfMulticastCheckInLink())) {
				// まとめて位置登録のwebリンクを押下した場合
				if (isEmulator()) {
					toast(errorCode("4-1")+getString(R.string.emulator_is_not_allowed));
				} else {
					checkinUrl = getConfig().getUrlOfMulticastCheckInPost() + url.replace(getConfig().getUrlOfMulticastCheckInLink(), "");
					requestLocationUpdates();
				} 							
				return true;
			}
			// httpとhttps,javascript
			if (url.startsWith("http") || url.startsWith("javascript:")) {
				return false;
			}
			// 電話番号
			if (url.startsWith("tel:")) {
				Intent intent = new Intent (Intent.ACTION_DIAL, Uri.parse(url));
				startActivity(intent);
				return true;
			} else {
				// mail:とかmarket:その他インテント
				Intent intent = new Intent (Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			}
		}

		@Override
		public void onPageStarted(WebView view, String url, Bitmap favicon) {
			// TODO Auto-generated method stub
			super.onPageStarted(view, url, favicon);
			updateToolBarButtons(url);
		}

		@Override
		public void onPageFinished(WebView view, String url) {
			super.onPageFinished(view, url);
			// 認証クッキーの取得
			String cookie = getCookie(getConfig().getCookieDomain(), getConfig().getSession().getName());
			if (cookie != null) {
				getConfig().getSession().setSid(cookie);
			}
			// toggleMenu関数があるかどうか判定関数実行
			webView.loadUrl("javascript:alert(typeof toggleMenu == 'function')");
			if (Config.debuggable) {
				MainActivity.this.toast(url);
			}
			
			updateToolBarButtons(url);
		}
		
		@Override
		public void onReceivedError(WebView view, int errorCode,
				String description, String failingUrl) {
			super.onReceivedError(view, errorCode, description, failingUrl);
			if (errorCode == 408) {
				showAlert(R.string.network_error, R.string.network_error_occurred);
			}
		}
	}
	
	private void updateToolBarButtons(String url) {
		// Menu Button
		if (menuButton != null) {
			enableToolbarButton(menuButton, existsToggleMenu);
		}
		boolean enableCheckin = true;
		if (url != null
				&& (url.startsWith(getConfig().getUrlOfMulticastCheckIn()) || 
						url.startsWith(getConfig().getUrlOfSingleCheckIn()))) {
			enableCheckin = false;
		}
		
		// Checkin button
		if (checkinButton != null) {
			enableToolbarButton(checkinButton, enableCheckin);
		}

		// Back Button
		if (backButton != null) {			
			enableToolbarButton(backButton, webView.canGoBack());
		}

		// Forward Button
		if (forwardButton != null) {
			enableToolbarButton(forwardButton, webView.canGoForward());
		}
	}

	private class LocationTimeoutTask implements Runnable {
		@Override
		public void run() {
			if (locations.size() > 0) {
				sendLocations();
			} else {
				alert = new AlertDialog.Builder(MainActivity.this)
					.setTitle(getString(R.string.location_error_title))
					.setMessage(getString(R.string.cannot_get_location))
					.setIcon(R.drawable.error_dog)
					.setCancelable(true)
					.setNegativeButton(R.string.cancel,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog, int whichButton){
									removeLocationUpdates();
								}
							}
					).setNeutralButton(R.string.location_settings,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog, int whichButton){
									removeLocationUpdates();
									Intent i = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
									startActivity(i);
									dialog.dismiss();
								}
					}).setPositiveButton(R.string.keep_on, 
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog, int whichButton){
									startTimer();
									dialog.dismiss();
								}
					}).create();
				alert.show();
			}
		}
	}
	
	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name));
		getWindow().requestFeature(Window.FEATURE_PROGRESS);
		setContentView(R.layout.webview);
		getWindow().setFeatureInt(Window.FEATURE_PROGRESS, Window.PROGRESS_VISIBILITY_ON); 
		
		// Button Creation
		
		// Back Button
		backButton = (ImageButton) findViewById(R.id.button_back);
		enableToolbarButton(backButton, false);
		backButton.setOnClickListener(new View.OnClickListener() {
            @Override
			public void onClick(View v) {
    			handleBack();
            }
            
        });

		// Forward Button
        forwardButton = (ImageButton) findViewById(R.id.button_forward);
        enableToolbarButton(forwardButton, false);
        forwardButton.setOnClickListener(new View.OnClickListener() {
            @Override
			public void onClick(View v) {
            	if (webView.canGoForward()) {
    				webView.goForward();
    			}
            }
        });

		// Home Button
		homeButton = (ImageButton) findViewById(R.id.button_home);
		homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
			public void onClick(View v) {
            	String home = getConfig().getUrlOfStart();
    			webView.loadUrl(home);;
            }
        });
        
		// Location Register
        checkinButton = (ImageButton) findViewById(R.id.button_checkin);
        enableToolbarButton(checkinButton, false);
        checkinButton.setOnClickListener(new View.OnClickListener() {
            @Override
			public void onClick(View v) {
    			webView.loadUrl(getConfig().getUrlOfMulticastCheckIn());
    			/*
    			if (webView.getUrl().startsWith(getConfig().getBaseUrl())) {
    				webView.loadUrl(getConfig().getUrlOfMulticastCheckIn());
    			} else {
    				webView.loadUrl("javascript:redirect('linklocate')");
    			}
    			*/            
    		}
        });
        
		// Menu Button
        menuButton = (ImageButton) findViewById(R.id.button_menu);
        enableToolbarButton(menuButton, false);
        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
			public void onClick(View v) {
            	webView.loadUrl("javascript:toggleMenu()");
            }
        });
        
		webView = (WebView)findViewById(R.id.webview);
		webView.getSettings().setDefaultFontSize(20);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new ColoplWebViewClient());
		webView.setWebChromeClient(new WebChromeClient() {
			@Override
			public void onProgressChanged(WebView view, int progress) {
				MainActivity.this.setProgress(progress * 100);
				if (progress == 100) {
					setTitle(view.getTitle());
				} else {
					setTitle(R.string.loading);
				}
			}
			@Override
			public boolean onJsAlert(WebView view, String url, String message,
					JsResult result) {
				existsToggleMenu = Boolean.valueOf(message);
				// Menu Button
				if (menuButton != null) {
					enableToolbarButton(menuButton, existsToggleMenu);
				}
				result.confirm();
				return true;
			}
		});
		
		String mainUrl = getIntent().getStringExtra("url");
		String cookieDomain = getConfig().getCookieDomain();
		String androidTokenCookieName = getConfig().getAndroidTokenCookieName();
		String generateToken = getConfig().generateToken();
		setCookie(cookieDomain, androidTokenCookieName, generateToken);
		webView.loadUrl(mainUrl);
	}

	// メニューボタン押下時に実行
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
			
		menu.add(Menu.NONE, MENU_ID_RELOAD,	  		Menu.NONE, R.string.reload).setIcon(R.drawable.reload);
		menu.add(Menu.NONE, MENU_ID_LOCATION_MENU,	Menu.NONE, R.string.location_services).setIcon(R.drawable.locationsetting);
		
		
		if (Config.debuggable) {
			menu.add(Menu.NONE, MENU_ID_SIGN_OUT, Menu.NONE, R.string.sign_out);
		}
		
		return super.onCreateOptionsMenu(menu); 
	}

	//メニューアイテム押下時に実行
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		// 10分以上放置すると対応してませんページに飛ばされるので。
		setCookie(getConfig().getCookieDomain(), getConfig().getAndroidTokenCookieName(), getConfig().generateToken());
		switch (item.getItemId()) {

		case MENU_ID_RELOAD:
			webView.reload();
			return true;
		case MENU_ID_LOCATION_MENU:
			startActivityForResult(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS), 0);
			return true;
		case MENU_ID_SIGN_OUT:
			getConfig().getSession().signOut();
			finish();
			return true;
		}
		
		return super.onOptionsItemSelected(item);
	}

	private void startTimer() {
		timer = new Timer();
		timer.schedule(new TimerTask() {
				@Override
				public void run() {
					// UIスレッドで実行
					handler.post(new LocationTimeoutTask());
				}
			}, 120000);
		//getConfig().getCheckInTimeout()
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

		locationManager = (LocationManager)getLocationService();
		List<String> providers = locationManager.getProviders(true);
		if (providers.size() == 0) {
			new AlertDialog.Builder(MainActivity.this)
				.setTitle(getString(R.string.location_error_title))
				.setMessage(getString(R.string.cannot_access_location))
				.setIcon(R.drawable.error_dog)
				.setCancelable(true)
				.setPositiveButton(R.string.location_settings,
						new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog, int whichButton){
								Intent i = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
								startActivity(i);
								dialog.dismiss();
							}
				}).setNeutralButton(R.string.ok, 
						new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog, int whichButton){}
				}).show();
			return;
		}
		PowerManager pm = (PowerManager)getSystemService(Context.POWER_SERVICE);
		wakelock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, this.getClass().getName());
		wakelock.acquire();
		for (String provider : providers) {
			locationManager.requestLocationUpdates(provider, 0, 0, this);
		}
		
		// タイマーの起動:一定時間以上経過したらサーバに位置情報を送信する
		startTimer();
		
		timerCounter = 0;
		// ダイアログ表示
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);
		progressDialog.setButton2(getString(R.string.cancel), new DialogInterface.OnClickListener(){
			@Override
			public void onClick(DialogInterface dialog, int whichButton) {
				timer.cancel();
				messageTimer.cancel();
				removeLocationUpdates();
			}
		});
		progressDialog.show();
		messageTimer = new Timer();
		messageTimer.schedule(new TimerTask() {
				@Override
				public void run() {
					// UIスレッドで実行
					handler.post(new Runnable() {
						@Override
						public void run() {
							if (progressDialog.isShowing()) {
								int res = getResources().getIdentifier("getting_loaction_" + (timerCounter % 12), "string", getPackageName());
								progressDialog.setMessage(getString(res));
								timerCounter++;
							}
						}
					});
				}
			}, 0, 10000);
		//getConfig().getCheckInWait()
	}

	// 現在位置取得時に実行
	@Override
	public void onLocationChanged(Location location) {
		if (allowMockLocation()) return;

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
		if (messageTimer != null) {
			messageTimer.cancel();
		}
		if (wakelock != null && wakelock.isHeld()) {
			wakelock.release();
		}
		if (alert != null) {
			alert.dismiss();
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
			handleBack();
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}
	
	protected void enableToolbarButton(ImageButton button, boolean enableButton) {
		final int kDisableAlphaLevel = 75;
		final int kEnableAlphaLevel = 255;
		
		button.setEnabled(enableButton);
		button.setAlpha(enableButton ? kEnableAlphaLevel: kDisableAlphaLevel);
	}
	
	private void handleBack() {
		if (webView.canGoBack()) {
			String backUrl = null;
			WebBackForwardList history = webView.copyBackForwardList();
			if (history != null) {
				int idx = history.getCurrentIndex();
				WebHistoryItem historyItem = history.getItemAtIndex(idx - 1);
				backUrl = historyItem.getUrl();
			}
			if (backUrl != null) {
				String singleCheckin = getConfig().getUrlOfSingleCheckIn();
				String multiCheckin = getConfig().getUrlOfMulticastCheckIn();
				webView.goBack();
				if (backUrl.startsWith(multiCheckin) || backUrl.startsWith(singleCheckin)){
					// do a short sleep to give the Back some time to run
					try { Thread.sleep(500); } catch(Exception e) {};
					webView.reload();
				}
			}
		} else {
			finish();
		}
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
					List<String> cookies = new ArrayList<String>();
					cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
					cookies.add(getConfig().getSession().getName()+"="+getConfig().getSession().getSid());
					
					List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
					postData.add(new BasicNameValuePair("location", getLocations()));
					final String response = HTTP.post(checkinUrl, postData, cookies);
					progressDialog.dismiss();
					// ネットワークトラブル等
					if (response == null) {
						// UIスレッドで実行
						handler.post(new Runnable() {
							@Override
							public void run() {
								new AlertDialog.Builder(MainActivity.this)
									.setTitle(getString(R.string.network_error))
									.setMessage(getString(R.string.network_error_occurred))
									.setIcon(R.drawable.error_dog)
									.setCancelable(true)
									.setPositiveButton(R.string.retry,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick(DialogInterface dialog, int whichButton){
													sendLocations();
													dialog.dismiss();
												}
									}).setNeutralButton(R.string.ok, 
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick(DialogInterface dialog, int whichButton){}
									}).show();
							}
						});
						return;
					}
					if (response.startsWith("http://")) {
						webView.loadUrl(response);
						return;
					}
					webView.loadDataWithBaseURL(getConfig().getBaseUrl(), response, "text/html", "UTF-8", null);
				}
				progressDialog.dismiss();
			}
		}).start();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		removeLocationUpdates();
		webView.clearCache(true);
		webView.destroy();
		webView = null;
		locationManager = null;
		locations = null;
	}
}
