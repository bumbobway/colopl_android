package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import jp.colopl.config.Config;
import jp.colopl.util.Crypto;
import jp.colopl.util.HTTP;
import jp.colopl.util.LocationUtil;
import jp.colopl.view.FooterButton;
import jp.colopl.view.FooterButtonContainer;
import jp.colopl.view.ObservableHorizontalScrollView;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.github.droidfu.imageloader.ImageLoader;

/**
 * webViewでコロプラを表示するメインActivity
 */
public class MainActivity extends ColoplActivity implements
		View.OnClickListener {
	private WebView webView;
	private Timer timer;
	private int timerCounter = 0;
	private String checkinUrl;

	private ImageButton backButton;
	private ImageButton reloadButton;
	private ImageButton stopButton;
	private ImageButton menuButton;
	private ImageButton checkinButton;
	private TextView titleView;
	private View errorView;

	private static final int MENU_ID_LOCATION_MENU = (Menu.FIRST + 1);
	private static final int MENU_ID_MAP = (Menu.FIRST + 2);
	private static final int MENU_ID_APP_END = (Menu.FIRST + 3);
	private static final int MENU_ID_INQUIRY = (Menu.FIRST + 4);

	private static final int REQUEST_CODE_SHOW_LOCATION_CONFIRM = 1;

	private boolean isToContinuingLocationFetch = false;
	private boolean isToShowLocationRetryDialog = false;
	private boolean isResultOKBackFromLocationConfirmActivity = false;
	private boolean isRequestLocationUpdates = false;
	
	/* 2重送信防止フラグ */
	private boolean sentData;

	private AppState state;

	private static final String FOOTER_JSON_ICON = "icon";
	private static final String FOOTER_JSON_LABEL = "label";
	private static final String FOOTER_JSON_LINK = "link";

	public enum AppState {
		LOADING, LOADED, MENU_VISIBLE, ERROR
	}

	private class JavascriptInterface {
		@SuppressWarnings("unused")
		public void enableMenuButton(String defined) {
			final boolean existsToggleMenu = Boolean.valueOf(defined);
			// Menu Button
			if (menuButton != null) {
				handler.post(new Runnable() {
					@Override
					public void run() {
						enableButton(menuButton, existsToggleMenu);
					}
				});
			}
		}

		@SuppressWarnings("unused")
		public void getFooterMenuData(final String data) {
			handler.post(new Runnable() {
				@Override
				public void run() {
					if (data.equals("undefined") || data.equals("\"\"")
							|| data.equals("")) {
						showFooter(false);
						return;
					}
					showFooter(true);
					LinearLayout toolbar = (LinearLayout) findViewById(R.id.toolbar);
					int displayWidth = toolbar.getWidth();
					int displayHeight = toolbar.getHeight();
					try {
						LinearLayout layout = (LinearLayout) findViewById(R.id.footer_buttons);
						JSONArray footerArray = new JSONArray(data);
						int width = displayWidth / (footerArray.length() + 1);
						FrameLayout checkinPanel = (FrameLayout) findViewById(R.id.button_checkin_panel);
						checkinPanel
								.setLayoutParams(new LinearLayout.LayoutParams(
										width, displayHeight));
						for (int i = 0; i < footerArray.length(); i++) {
							JSONObject footerJSON = (JSONObject) footerArray
									.get(i);
							String title = footerJSON
									.getString(FOOTER_JSON_LABEL);
							String iconUrl = footerJSON
									.getString(FOOTER_JSON_ICON);
							String targetUrl = footerJSON.getString(
									FOOTER_JSON_LINK).replaceAll("&amp;", "&");
							FooterButtonContainer button = (FooterButtonContainer) layout
									.getChildAt(i);
							if (button == null) {
								button = new FooterButtonContainer(
										MainActivity.this, title, iconUrl,
										targetUrl);
								button.setLayoutParams(new FrameLayout.LayoutParams(
										width, displayHeight));
								button.setOnClickListener(MainActivity.this);
								layout.addView(button);
							} else {
								button.updateButton(title, iconUrl, targetUrl);
								ViewGroup.LayoutParams params = button
										.getLayoutParams();
								params.height = displayHeight;
								params.width = width;
								button.setLayoutParams(params);
								button.setVisibility(View.VISIBLE);
							}
						}

						for (int i = footerArray.length(); i < layout
								.getChildCount(); ++i) {
							FooterButtonContainer button = (FooterButtonContainer) layout
									.getChildAt(i);
							if (button != null) {
								ViewGroup.LayoutParams params = button
										.getLayoutParams();
								params.height = displayHeight;
								params.width = 0;
								button.setLayoutParams(params);
								button.setVisibility(View.GONE);
							}
						}

					} catch (JSONException e) {
						e.printStackTrace();
					}
				}
			});
		}

		@SuppressWarnings("unused")
		public void setTitle(final String title) {
			handler.post(new Runnable() {
				@Override
				public void run() {
					titleView.setText(title);
				}
			});
		}
	}

	private class MessageChangeTask extends TimerTask {
		@Override
		public void run() {
			handler.post(new Runnable() {
				@Override
				public void run() {
					if (progressDialog.isShowing()) {
						if (timerCounter > 0 && (timerCounter % 12) == 0) {
							timerCounter = 0;
							removeLocationUpdates();
							String[] wording = getConfig().getLocationSettingWording();
							AlertDialog alert = new AlertDialog.Builder(
									MainActivity.this)
									.setTitle(
											getString(R.string.location_error_title))
									.setMessage(
											(wording == null)
												? getString(R.string.cannot_get_location)
												: String.format(getString(R.string.cannot_get_location2), wording[0] ))
									.setIcon(R.drawable.error_dog)
									.setCancelable(true)
									.setNegativeButton(
											R.string.cancel,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick(
														DialogInterface dialog,
														int whichButton) {
													dialog.dismiss();
													startLocationMeasurement();
												}
											})
									.setNeutralButton(
											R.string.location_settings,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick(
														DialogInterface dialog,
														int whichButton) {
													startActivity(new Intent(
															Settings.ACTION_LOCATION_SOURCE_SETTINGS));
													dialog.dismiss();
												}
											})
									.setPositiveButton(
											R.string.retry,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick(
														DialogInterface dialog,
														int whichButton) {
													isRequestLocationUpdates = true;
													webView.reload();
													dialog.dismiss();
												}
											}).create();
							alert.show();
						} else {
							int res = getResources().getIdentifier(
									"getting_loaction_" + (timerCounter % 12),
									"string", getPackageName());
							progressDialog.setMessage(getString(res));
							timerCounter++;
						}
					}
				}
			});
		}
	}

	private boolean isPrefetchLocationUrl(String urlString) {
		if (urlString == null) {
			return false;
		}
		urlString = urlString.split("[;\\?]")[0];
		return urlString.equals(getConfig().getUrlOfSingleCheckIn())
				|| urlString.equals(getConfig().getUrlOfMulticastCheckIn());
	}

	private class ColoplWebViewClient extends WebViewClient {

		@Override
		public void onPageStarted(WebView view, String urlString, Bitmap favicon) {
			super.onPageStarted(view, urlString, favicon);
			removeLocationUpdates();
			if (MainActivity.this.isPrefetchLocationUrl(urlString)) {
				startLocationMeasurement();
			}
			switchState(AppState.LOADING);
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url) {
			setCookie(getConfig().getCookieDomain(), getConfig()
					.getAndroidTokenCookieName(), getConfig().generateToken());
			if (url.startsWith(getConfig().getUrlOfSingleCheckInLink())) {
				// 位置登録のwebリンクを押下した場合
				checkinUrl = getConfig().getUrlOfSingleCheckInPost()
						+ url.replace(getConfig().getUrlOfSingleCheckInLink(), "");
				startActivityForLocationConfirm();
				return true;
			}
			if (url.startsWith(getConfig().getUrlOfMulticastCheckInLink())) {
				// まとめて位置登録のwebリンクを押下した場合
				checkinUrl = getConfig().getUrlOfMulticastCheckInPost()
						+ url.replace(getConfig().getUrlOfMulticastCheckInLink(), "");
				startActivityForLocationConfirm();
				return true;
			}
			// httpとhttps,javascript
			if ((url.startsWith("http") || url.startsWith("javascript:"))
					&& !url.contains("youtube.com")) {
				return false;
			}
			// 電話番号
			if (url.startsWith("tel:")) {
				Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse(url));
				startActivity(intent);
				return true;
			} else {
				// mail:とかmarket:その他インテント
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			}
		}

		@Override
		public void onPageFinished(WebView view, String url) {
			super.onPageFinished(view, url);
			// 認証クッキーの取得
			String cookie = getCookie(getConfig().getCookieDomain(),
					getConfig().getSession().getName());
			if (cookie != null) {
				getConfig().getSession().setSid(cookie);
			}

			switchState(AppState.LOADED);
			// toggleMenu関数があるかどうか判定関数実行
			view.loadUrl("javascript:android.enableMenuButton(typeof mainmenu.switchMenu == 'function')");
			view.loadUrl("javascript:android.setTitle(document.title)");
			if (Config.debuggable) {
				Toast.makeText(getApplicationContext(), url, Toast.LENGTH_LONG).show();
			}
			
			if( isRequestLocationUpdates ){
				requestLocationUpdates();
			}

		}

		@Override
		public void onReceivedError(WebView view, int errorCode,
				String description, String failingUrl) {
			super.onReceivedError(view, errorCode, description, failingUrl);
			if (errorCode == -6 || errorCode == -8) {
				switchState(AppState.ERROR);
			}
		}
	}

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name));
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.webview);

		// Back Button
		backButton = (ImageButton) findViewById(R.id.button_back);
		backButton.setOnClickListener(this);

		// Reload Button
		reloadButton = (ImageButton) findViewById(R.id.button_reload);
		reloadButton.setOnClickListener(this);

		// Reload Button for Error page
		Button b = (Button) findViewById(R.id.button_reload_error);
		b.setOnClickListener(this);

		// Stop Button
		stopButton = (ImageButton) findViewById(R.id.button_stop);
		stopButton.setOnClickListener(this);

		// Menu Button
		menuButton = (ImageButton) findViewById(R.id.button_menu);
		menuButton.setOnClickListener(this);

		// Location Register
		checkinButton = (ImageButton) findViewById(R.id.button_checkin);
		checkinButton.setOnClickListener(this);

		titleView = (TextView) findViewById(R.id.text_title);

		errorView = findViewById(R.id.panel_error);

		// アプリ一覧の取得
		String urlOfApplicationsUrl = getConfig().getUrlOfApplicationsUrl();
		final int times = 3;
		boolean updatedAppConfig = false;
		for (int i = 0; i < times; i++) {
			updatedAppConfig = getAppConfig()
					.updateConfig(urlOfApplicationsUrl);
			if (updatedAppConfig)
				break;
			try {
				Thread.sleep(500);
			} catch (Exception e) {
				Log.e("MainActivity.OnCreate()", "Failed to update AppConfig");
			}
		}

		webView = (WebView) findViewById(R.id.webview);
		webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
		webView.getSettings().setDefaultFontSize(20);
		webView.getSettings().setPluginsEnabled(true);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new ColoplWebViewClient());
		webView.setOnTouchListener(new View.OnTouchListener() {
			public boolean onTouch(View v, MotionEvent event) {
				return (isAppPickerVisible() && event.getAction() == MotionEvent.ACTION_MOVE);
			}
		});

		webView.addJavascriptInterface(new JavascriptInterface(), "android");
		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new WebChromeClient());
		String mainUrl = getIntent().getStringExtra("url");
		String cookieDomain = getConfig().getCookieDomain();
		String androidTokenCookieName = getConfig().getAndroidTokenCookieName();
		String generateToken = getConfig().generateToken();
		setCookie(cookieDomain, androidTokenCookieName, generateToken);
		webView.loadUrl(mainUrl);

		// initialize the droid-fu cache
		ImageLoader.initialize(this.getApplicationContext());

		ObservableHorizontalScrollView appPickerHScroll = (ObservableHorizontalScrollView) findViewById(R.id.app_picker_hscroll);
		appPickerHScroll.setHorizontalScrollBarEnabled(false);
		appPickerHScroll.setOnTouchListener(new View.OnTouchListener() {
			public boolean onTouch(View v, MotionEvent event) {
				int action = event.getAction();
				if (action == MotionEvent.ACTION_DOWN
						|| action == MotionEvent.ACTION_MOVE) {
					v.setHorizontalScrollBarEnabled(true);
					return false;
				} else if (action == MotionEvent.ACTION_UP
						|| action == MotionEvent.ACTION_CANCEL) {
					v.onTouchEvent(event);
					v.setHorizontalScrollBarEnabled(false);
					return true;
				}
				return false;
			}
		});
	}

	@Override
	public void onClick(View v) {
		// 10分以上放置すると対応してませんページに飛ばされるので。
		setCookie(getConfig().getCookieDomain(), getConfig()
				.getAndroidTokenCookieName(), getConfig().generateToken());
		switch (v.getId()) {
		case R.id.button_reload_error:
			switchState(AppState.LOADING);
			// fall throw
		case R.id.button_reload:
			webView.reload();
			break;
		case R.id.button_stop:
			webView.stopLoading();
			break;
		case R.id.button_back:
			if (webView.canGoBack())
				webView.goBack();
			break;
		case R.id.button_menu:
			webView.loadUrl("javascript:mainmenu.switchMenu()");
			if (state == AppState.LOADED) {
				switchState(AppState.MENU_VISIBLE);
			} else {
				switchState(AppState.LOADED);
			}
			break;
		case R.id.button_checkin:
			webView.loadUrl(getConfig().getUrlOfMulticastCheckIn());
			break;
		default:
			if (isAppPickerVisible()) {
				showAppPicker(false);
				showFooter(true);
			}
			FooterButton b = (FooterButton) v;
			webView.loadUrl(b.getTargetUrl());
			break;
		}
	}

	@Override
	protected void onRestoreInstanceState(Bundle savedInstanceState) {
		super.onRestoreInstanceState(savedInstanceState);
		webView.restoreState(savedInstanceState);
	}

	@Override
	protected void onSaveInstanceState(Bundle outState) {
		super.onSaveInstanceState(outState);
		webView.saveState(outState);
	}

	// メニューボタン押下時に実行
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {

		menu.add(Menu.NONE, MENU_ID_LOCATION_MENU, Menu.NONE,
				R.string.menu_location_services).setIcon(
				R.drawable.locationsetting);
		menu.add(Menu.NONE, MENU_ID_MAP, Menu.NONE, R.string.menu_map).setIcon(
				R.drawable.near);
		menu.add(Menu.NONE, MENU_ID_INQUIRY, Menu.NONE, R.string.menu_inquiry)
				.setIcon(android.R.drawable.ic_menu_help);
		menu.add(Menu.NONE, MENU_ID_APP_END, Menu.NONE, R.string.menu_quit_app)
				.setIcon(R.drawable.main);

		return super.onCreateOptionsMenu(menu);
	}

	// メニューアイテム押下時に実行
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		// 10分以上放置すると対応してませんページに飛ばされるので。
		setCookie(getConfig().getCookieDomain(), getConfig()
				.getAndroidTokenCookieName(), getConfig().generateToken());
		switch (item.getItemId()) {
		case MENU_ID_LOCATION_MENU:
			startActivityForResult(new Intent(
					android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS),
					0);
			return true;
		case MENU_ID_MAP:
			startActivityForResult(
					new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")), 0);
			return true;
		case MENU_ID_INQUIRY:
			startActivity(new Intent(this, InquiryActivity.class));
			return true;
		case MENU_ID_APP_END:
			finish();
			return true;
		}

		return super.onOptionsItemSelected(item);
	}

	// 現在位置をリクエスト
	private void requestLocationUpdates() {

		isRequestLocationUpdates = false;
		sentData = false;
		
		if (getLocations().size() > 0) {
			startActivityForLocationConfirm();
			return;
		}

		// ダイアログ表示
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);
		progressDialog.setMessage(getString(R.string.getting_loaction_0));
		progressDialog.setButton2(getString(R.string.cancel),
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int whichButton) {
						removeLocationUpdates();
						startLocationMeasurement();
					}
				});
		progressDialog.show();
		
		// タイマーの起動:一定時間以上経過したらLocationConfirmActivityを表示する
		timer = new Timer();
		timer.schedule(new TimerTask() {
			@Override
			public void run() {
				if (getLocations().size() > 0) {
					handler.post(new Runnable() {
						@Override
						public void run() {
							startActivityForLocationConfirm();
						}
					});
				}
			}
		}, 3000, 3000);		
		timerCounter = 0;
		// 10秒ごとにメッセージを変更する
		timer.schedule(new MessageChangeTask(), 0, 10000);
	}

	// Location listeningを中止
	private void removeLocationUpdates() {
		Log.d("MainActivity", "removeLocationUpdates");
		if (timer != null) {
			timer.cancel();
		}
		if (progressDialog != null && progressDialog.isShowing()) {
			progressDialog.dismiss();
		}
		((ColoplApplication) getApplication()).stopLocationMeasurement();
	}

	// キー押下時
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			// 戻るボタン押下時
			if (webView.canGoBack()) {
				webView.goBack();
			} else {
				this.finish();
			}
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	private synchronized void startActivityForLocationConfirm() {
/*
		if (sentData) return;
		sentData = true;
		if (progressDialog != null && progressDialog.isShowing()) {
			progressDialog.dismiss();
		}
*/
		// 位置情報の取得を継続する
		isToContinuingLocationFetch = true;
		Location locForMap = LocationUtil.getMostAccurateLocation(getLocations());
		transitionActivityToLocationConfirm(locForMap);
	}

	private synchronized void sendLocations() {
		// 位置情報のアップデート中止
		removeLocationUpdates();
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);
		progressDialog.setMessage(getString(R.string.sending_loaction));
		progressDialog.show();
		new Thread(new Runnable() {
			@Override
			public void run() {
				ArrayList<Location> loc = new ArrayList<Location>();
				loc.add( LocationUtil.getMostAccurateLocation(getLocations()) );
				String locations = getEncryptedLocations(loc);
				List<String> cookies = new ArrayList<String>();
				cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
				cookies.add(getConfig().getSession().getName() + "=" + getConfig().getSession().getSid());
				List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
				postData.add(new BasicNameValuePair("location", locations));
				final String response = HTTP.post(checkinUrl, postData, cookies);
				progressDialog.dismiss();
				// ネットワークトラブル等
				if (response == null) {
					// UIスレッドで実行
					handler.post(new Runnable() {
						@Override
						public void run() {
							new AlertDialog.Builder(MainActivity.this)
									.setTitle(
											getString(R.string.network_error))
									.setMessage(
											getString(R.string.network_error_occurred))
									.setIcon(R.drawable.error_dog)
									.setCancelable(true)
									.setPositiveButton(
											R.string.retry,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick(
														DialogInterface dialog,
														int whichButton) {
													sendLocations();
													dialog.dismiss();
												}
											})
									.setNeutralButton(
											R.string.ok,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick(
														DialogInterface dialog,
														int whichButton) {
												}
											}).show();
						}
					});
					return;
				}
				if (response.startsWith("http://")) {
					webView.loadUrl(response);
				} else {
					webView.loadDataWithBaseURL(getConfig().getBaseUrl(), response, "text/html", "UTF-8", null);
				}
				progressDialog.dismiss();
			}
		}).start();
	}

	private void transitionActivityToLocationConfirm(Location locationForMap) {
		Location locationToBeSent = (locationForMap != null) ? new Location(locationForMap) : null;
		Intent intent = new Intent(this, LocationConfirmActivity.class);
		intent.putExtra(LocationConfirmActivity.EXTRAS_KEY_LOCATION, locationToBeSent);
		startActivityForResult(intent, REQUEST_CODE_SHOW_LOCATION_CONFIRM);
	}

	@Override
	protected void onActivityResult (int requestCode, int resultCode, Intent data){
		Log.d("MainActivity", "onActivityResult");
		if( requestCode != REQUEST_CODE_SHOW_LOCATION_CONFIRM){
			return;
		}
		if( resultCode == RESULT_OK ){
			Log.d("MainActivity", "onActivityResult: RESULT_OK");
			isResultOKBackFromLocationConfirmActivity = true;
			sendLocations();
		} else if (resultCode == RESULT_CANCELED) {
			isToShowLocationRetryDialog = true;
		}
	}

	private boolean isAppPickerVisible() {
		boolean visible = false;
		LinearLayout layout = (LinearLayout) findViewById(R.id.app_picker_root);
		if (layout != null)
			visible = layout.getVisibility() != View.GONE;
		return visible;
	}

	private void showFooter(boolean show) {
		LinearLayout layout = (LinearLayout) findViewById(R.id.toolbar);
		if (layout != null)
			layout.setVisibility(show ? View.VISIBLE : View.GONE);
	}

	private void showAppPicker(boolean show) {

		LinearLayout layout = (LinearLayout) findViewById(R.id.app_picker_root);
		if (layout != null)
			layout.setVisibility(show ? View.VISIBLE : View.GONE);

		if (show) {
			handler.post(new Runnable() {
				@Override
				public void run() {
					List<ColoplApp> apps = getAppConfig().getApps();
					if (apps != null) {
						LinearLayout root = (LinearLayout) findViewById(R.id.app_picker_root);
						View scroll = findViewById(R.id.app_picker_hscroll);
						int displayWidth = root.getWidth()
								- scroll.getPaddingLeft()
								- scroll.getPaddingRight();
						LinearLayout layout = (LinearLayout) findViewById(R.id.app_picker);
						final int MAX_SHOW = 4;
						int width = displayWidth / MAX_SHOW;
						String nowUrl = webView.getUrl();
						for (int i = 0; i < apps.size(); i++) {
							ColoplApp app = apps.get(i);

							String appName = app.getName();
							String appIconUrl = app.getIconUrl();
							String appTargetUrl = app.getUrl();

							FooterButtonContainer button = (FooterButtonContainer) layout
									.getChildAt(i);
							if (button == null) {

								button = new FooterButtonContainer(
										MainActivity.this, appName, appIconUrl,
										appTargetUrl);
								FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
										width, layout.getHeight());
								button.setLayoutParams(lp);
								button.setOnClickListener(MainActivity.this);
								layout.addView(button);
							} else {
								button = (FooterButtonContainer) layout
										.getChildAt(i);
								button.updateButton(appName, appIconUrl,
										appTargetUrl);
								ViewGroup.LayoutParams params = button
										.getLayoutParams();
								params.height = LayoutParams.FILL_PARENT;
								params.width = width;
								button.setLayoutParams(params);
								button.setVisibility(View.VISIBLE);
							}

							if (button != null
									&& isSameHost(appTargetUrl, nowUrl)) {
								button.setActiveAppIndicatorEnabled(true);
							} else {
								button.setActiveAppIndicatorEnabled(false);
							}
						}

						// Hide remaining apps
						for (int i = apps.size(); i < layout.getChildCount(); ++i) {
							FooterButtonContainer button = (FooterButtonContainer) layout
									.getChildAt(i);
							if (button != null) {
								ViewGroup.LayoutParams params = button
										.getLayoutParams();
								params.height = 0;
								params.width = 0;
								button.setLayoutParams(params);
								button.setVisibility(View.GONE);
							}
						}
					}
				}
			});
		}
	}

	private boolean isSameHost(String appUrlStr, String nowUrlStr) {
		Uri appUrl = Uri.parse(appUrlStr);
		Uri nowUrl = Uri.parse(nowUrlStr);
		return appUrl.getHost().equals(nowUrl.getHost());
	}

	private void showLocationRetryDialog() {
		new AlertDialog.Builder(this)
				.setTitle(R.string.dialog_title_location_retry)
				.setIcon(R.drawable.spacedog)
				.setMessage(R.string.dialog_message_location_retry)
				.setCancelable(true)
				.setPositiveButton(R.string.retry,
						new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog,
									int whichButton) {
								setCookie(
										getConfig().getCookieDomain(),
										getConfig().getAndroidTokenCookieName(),
										getConfig().generateToken());
								dialog.dismiss();
								webView.reload();
							}
						}).show();
	}

	private void switchState(AppState state) {
		enableButton(reloadButton, true);
		enableButton(stopButton, true);
		switch (state) {
		case LOADING:
			webView.setVisibility(View.VISIBLE);
			errorView.setVisibility(View.GONE);
			reloadButton.setVisibility(View.GONE);
			stopButton.setVisibility(View.VISIBLE);
			enableButton(backButton, false);
			enableButton(menuButton, false);
			titleView.setText(R.string.loading);
			break;
		case ERROR:
			titleView.setText(R.string.loading_error);
			errorView.setVisibility(View.VISIBLE);
			webView.setVisibility(View.GONE);
			showFooter(false);
			// fall throw
		case LOADED:
			showAppPicker(false);
			webView.setVerticalScrollBarEnabled(true);
			webView.setHorizontalScrollBarEnabled(true);
			reloadButton.setVisibility(View.VISIBLE);
			stopButton.setVisibility(View.GONE);
			enableButton(backButton, webView.canGoBack());
			if (state == AppState.LOADED) {
				webView.loadUrl("javascript:android.getFooterMenuData(footermenu.getData())");
			}
			break;
		case MENU_VISIBLE:
			enableButton(backButton, false);
			enableButton(reloadButton, false);
			enableButton(stopButton, false);
			showFooter(false);
			showAppPicker(true);
			webView.scrollTo(0, 0);
			webView.setVerticalScrollBarEnabled(false);
			webView.setHorizontalScrollBarEnabled(false);
			break;
		}
		this.state = state;
	}

	private void enableButton(ImageButton button, boolean enableButton) {
		final int kDisableAlphaLevel = 75;
		final int kEnableAlphaLevel = 255;

		button.setEnabled(enableButton);
		button.setAlpha(enableButton ? kEnableAlphaLevel : kDisableAlphaLevel);
	}

	@Override
	protected void onResume() {
		super.onResume();
		if (isToShowLocationRetryDialog) {
			showLocationRetryDialog();
			isToShowLocationRetryDialog = false;
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
	}

	@Override
	protected void onStart() {
		super.onStart();
		Log.e("MainActivity", "onStart");
		isToContinuingLocationFetch = false;
		boolean toPrefetch = false;
		toPrefetch = (webView != null && isPrefetchLocationUrl( webView.getUrl() ) );
		if( toPrefetch && ! isResultOKBackFromLocationConfirmActivity ){
			Log.e("MainActivity", "startLocationMeasurement");
			((ColoplApplication)getApplication()).startLocationMeasurement();
		}
		isResultOKBackFromLocationConfirmActivity = false;
	}

	@Override
	protected void onStop() {
		super.onStop();
		Log.e("MainActivity", "onStop");
		if (timer != null) timer.cancel();
		webView.clearCache(true);
		if( ! isToContinuingLocationFetch ){
			Log.e("MainActivity", "onStop: remove updates");
			removeLocationUpdates();
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		removeLocationUpdates();
		webView.destroy();
		webView = null;
	}

	// 送信するロケーションデータの取得
	private String getEncryptedLocations(List<Location> locations) {
		if (locations.size() == 0) {
			return null;
		}
		String json = "[";
		for (Location loc : locations) {
			json = json.concat("{\"coords\" : { \"accuracy\": ");
			json = json.concat(String.valueOf(loc.getAccuracy()));
			json = json.concat(", \"altitude\": ");
			json = json.concat(String.valueOf(loc.getAltitude()));
			json = json.concat(", \"altitudeAccuracy\": null, \"heading\": ");
			json = json.concat(String.valueOf(loc.getBearing()));
			json = json.concat(", \"latitude\": ");
			json = json.concat(String.valueOf(loc.getLatitude()));
			json = json.concat(", \"longitude\": ");
			json = json.concat(String.valueOf(loc.getLongitude()));
			json = json.concat(", \"speed\": ");
			json = json.concat(String.valueOf(loc.getSpeed()));
			json = json.concat(" }, \"timestamp\": ");
			json = json.concat(String.valueOf(loc.getTime()));
			json = json.concat("},");
		}
		json = json.substring(0, json.length() - 1);
		json = json.concat("]");
		String encrypted = "";
		try {
			encrypted = Crypto.encrypt(json);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return encrypted;
	}

	private List<Location> getLocations() {
		return ((ColoplApplication) getApplication()).getLocations();
	}

	private void startLocationMeasurement() {
		boolean started = ((ColoplApplication) getApplication())
				.startLocationMeasurement();
		if (!started) {
			String[] wording = getConfig().getLocationSettingWording();
			new AlertDialog.Builder(MainActivity.this)
					.setTitle(getString(R.string.location_error_title))
					.setMessage( wording == null
									? getString(R.string.cannot_access_location)
									: String.format(getString(R.string.cannot_access_location2), wording[0], wording[1]) )
					.setIcon(R.drawable.error_dog)
					.setCancelable(true)
					.setPositiveButton(R.string.location_settings,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog,
										int whichButton) {
									Intent i = new Intent(
											Settings.ACTION_LOCATION_SOURCE_SETTINGS);
									startActivity(i);
									dialog.dismiss();
								}
							}).show();
		}
	}
}
