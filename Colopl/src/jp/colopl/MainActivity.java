package jp.colopl;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import jp.colopl.config.Config;
import jp.colopl.util.Crypto;
import jp.colopl.util.HTTP;
import java.util.ArrayList;
import jp.colopl.util.LocationUtil;
import jp.colopl.view.FooterButton;
import jp.colopl.view.FooterButtonContainer;
import jp.colopl.view.ObservableHorizontalScrollView;
import jp.colopl.view.TitleTextView;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.github.droidfu.concurrent.BetterAsyncTask;
import com.github.droidfu.imageloader.ImageLoader;

/**
 * webViewでコロプラを表示するメインActivity
 */
public class MainActivity extends ColoplActivity implements
		View.OnClickListener {
	private WebView webView;
	private String checkinUrl;

	private ImageButton backButton;
	private ImageButton reloadButton;
	private ImageButton forwardButton;
	private ImageButton stopButton;
	private ImageButton menuButton;
	private ImageButton checkinButton;
	private TitleTextView titleView;
	private View errorView;
	
	//itabashi
	private ImageView slideDialogView;
	private Animation inFromRightAnimation;
	private ProgressBar slide_progressBar;
	
	private static final int MENU_ID_PREFERENCE_MENU = (Menu.FIRST + 1);
	private static final int MENU_ID_MAP = (Menu.FIRST + 2);
	private static final int MENU_ID_APP_END = (Menu.FIRST + 4);
	private static final int MENU_ID_INQUIRY = (Menu.FIRST + 5);

	private static final int REQUEST_CODE_SHOW_LOCATION_CONFIRM = 1;

	private boolean isToContinuingLocationFetch = false;
	private boolean isToShowLocationRetryDialog = false;
	private boolean isResultOKBackFromLocationConfirmActivity = false;

	private AppState state;

	private static final String FOOTER_JSON_ICON = "icon";
	private static final String FOOTER_JSON_LABEL = "label";
	private static final String FOOTER_JSON_LINK = "link";

	public enum AppState {
		LOADING, LOADED, MENU_VISIBLE, ERROR
	}
	
	private class PageFinishedTask extends BetterAsyncTask<Void, Void, Boolean> {

		public PageFinishedTask(Context context) {
			super(context);
		}

		@Override
		protected Boolean doCheckedInBackground(Context context,
				Void... params) throws Exception {
			
			if (isCancelled()) {
				return false;
			}
			else {
			// 認証クッキーの取得
				String cookie = getCookie(getConfig().getCookieDomain(),
						getConfig().getSession().getName());
				if (cookie != null) {
					getConfig().getSession().setSid(cookie);
				}
			}
			return true;
		}

		@Override
		protected void handleError(Context context, Exception error) {
		}

		@Override
		protected void after(Context context, Boolean result) {
		}
	}
	
	private void startPageFinishedTask(Context context) {
		pageFinishedAsync = new PageFinishedTask(context);
		pageFinishedAsync.disableDialog();
		pageFinishedAsync.execute();
	}
	
	private void cancelPageFinishedTask() {
		if (pageFinishedAsync != null) {
			pageFinishedAsync.cancel(true);
		}
	}
	
	private PageFinishedTask pageFinishedAsync;
	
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
					//LinearLayout toolbar = (LinearLayout)findViewById(R.id.toolbar);
					int displayWidth = webView.getWidth();
					float scale = MainActivity.this.getResources().getDisplayMetrics().density;
					// 高さを48dipにする
					int displayHeight = (int)(48 * scale + 0.5f);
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

	private boolean isPrefetchLocationUrl(String urlString) {
		if (urlString == null) {
			return false;
		}
		urlString = urlString.split("[;\\?]")[0];
		return urlString.equals(getConfig().getUrlOfSingleCheckIn())
				|| urlString.equals(getConfig().getUrlOfMulticastCheckIn());
	}

	private void clickHandlerWhenLocationRegisterUrl(){
		if( getConfig().isAutoRegisterSettingON() && ((ColoplApplication)getApplication()).getNowAccuracy() <= LocationUtil.THRESHOLD_ACCURACY_TO_STOP ){
			sendLocations(true);
		}
		else {
			startActivityForLocationConfirm();
		}
	}
	
	private class ColoplWebViewClient extends WebViewClient {

		Context thisContext_;
		
		public ColoplWebViewClient(Context context) {
			super();
			thisContext_ = context;
		}

		@Override
		public void onPageStarted(WebView view, String urlString, Bitmap favicon) {
			super.onPageStarted(view, urlString, favicon);

			
			stopLocationMeasurement();
			if (MainActivity.this.isPrefetchLocationUrl(urlString)) {
				startLocationMeasurement();
			}
			switchState(AppState.LOADING);
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url) {
			setAuthenticationCookies();
			if (url.startsWith(getConfig().getUrlOfSingleCheckInLink())) {
				// 位置登録のwebリンクを押下した場合
				checkinUrl = getConfig().getUrlOfSingleCheckInPost()
						+ url.replace(getConfig().getUrlOfSingleCheckInLink(), "");
				clickHandlerWhenLocationRegisterUrl();
				return true;
			}
			if (url.startsWith(getConfig().getUrlOfMulticastCheckInLink())) {
				// まとめて位置登録のwebリンクを押下した場合
				checkinUrl = getConfig().getUrlOfMulticastCheckInPost()
						+ url.replace(getConfig().getUrlOfMulticastCheckInLink(), "");
				clickHandlerWhenLocationRegisterUrl();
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
			cancelPageFinishedTask();
			startPageFinishedTask(thisContext_);
			
			if (Config.debuggable) {
				Toast.makeText(getApplicationContext(), url, Toast.LENGTH_LONG).show();
			}
			switchState(AppState.LOADED);
			view.loadUrl("javascript:android.enableMenuButton(typeof mainmenu.switchMenu == 'function')");
			view.loadUrl("javascript:android.setTitle(document.title)");

			//itabahsi
			slideDialogView.setVisibility(View.GONE);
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
	
	private class LoadApplicationsTask extends BetterAsyncTask<String, Void, Boolean> {

		public LoadApplicationsTask(Context context) {
			super(context);
		}

		@Override
		protected Boolean doCheckedInBackground(Context context,
				String... urls) throws Exception {
			
			// 1秒 = 100ms * 10
			final int times = 10;
			boolean updatedAppConfig = false;
			for (int i = 0; i < times; i++) {
				if (isCancelled())
					break;
				updatedAppConfig = getAppConfig().updateConfig(urls[0]);
				if (updatedAppConfig)
					break;
				Thread.sleep(100);
			}
			return updatedAppConfig;
		}

		@Override
		protected void handleError(Context context, Exception error) {
		}

		@Override
		protected void after(Context context, Boolean result) {			
		}
	}
	
	LoadApplicationsTask loadApplicationsTask;
	
	private void startLoadApplicationsTask(String urlOfApplicationsUrl) {
		loadApplicationsTask = new LoadApplicationsTask(this);
		loadApplicationsTask.disableDialog();
		loadApplicationsTask.execute(urlOfApplicationsUrl);
	}
	
	private void cancelLoadApplicationsTask() {
		if (loadApplicationsTask != null) {
			loadApplicationsTask.cancel(true);
		}
	}
	
	private void cancelAsyncTasks() {
		cancelLoadApplicationsTask();
		cancelPageFinishedTask();
	}

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name));
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.webview);

		//itabashi
		slideDialogView = (ImageView) findViewById(R.id.slide_dialog_view);
		
		//slide_progressBar = (ProgressBar) findViewById(R.id.slideProgressBar);
		//slide_progressBar.setIndeterminate(false);
		
		//itabashi
		
		// Back Button
		backButton = (ImageButton) findViewById(R.id.button_back);
		backButton.setOnClickListener(this);

		// Reload Button
		reloadButton = (ImageButton) findViewById(R.id.button_reload);
		reloadButton.setOnClickListener(this);

		// Back Button
		forwardButton = (ImageButton) findViewById(R.id.button_forward);
		forwardButton.setOnClickListener(this);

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

		titleView = (TitleTextView) findViewById(R.id.text_title);
		
		errorView = findViewById(R.id.panel_error);

		
		// アプリ一覧の取得
		String urlOfApplicationsUrl = getConfig().getUrlOfApplicationsUrl();
		startLoadApplicationsTask(urlOfApplicationsUrl);
		
		webView = (WebView) findViewById(R.id.webview);
		webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
		webView.getSettings().setDefaultFontSize(20);
		webView.getSettings().setPluginsEnabled(true);
		webView.getSettings().setJavaScriptEnabled(true);
		webView.setWebViewClient(new ColoplWebViewClient(this));
		webView.setOnTouchListener(new View.OnTouchListener() {
			public boolean onTouch(View v, MotionEvent event) {
				return (isAppPickerVisible() && event.getAction() == MotionEvent.ACTION_MOVE);
			}
		});
		
		WebSettings wb = webView.getSettings();
		wb.setRenderPriority(WebSettings.RenderPriority.HIGH);

		webView.addJavascriptInterface(new JavascriptInterface(), "android");
		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new WebChromeClient());
		String mainUrl = getIntent().getStringExtra("url");
		setAuthenticationCookies();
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
		setAuthenticationCookies();
		switch (v.getId()) {
		case R.id.button_reload_error:
			switchState(AppState.LOADING);
			// fall throw
		case R.id.button_reload:
			webView.addJavascriptInterface(new JavascriptInterface(), "android");
			webView.reload();
			
			//itabashi
			
			slideDialogView.setAlpha(200);
			slideDialogView.setVisibility(View.VISIBLE);
			
			//load animation
			inFromRightAnimation = AnimationUtils.loadAnimation(this, R.anim.right_in);
			//setAnimation
			slideDialogView.setAnimation(inFromRightAnimation);
			
			//create progressdaialog
			/*
	        progressDialog = new ProgressDialog(this);
	        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
	        progressDialog.setMessage("読み込み中です。");
	        progressDialog.setCancelable(false); 
	        progressDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {  
	            public void onCancel(DialogInterface dialog) {  
	            	handler.post(new Runnable() {
	    				@Override
	    				public void run() {
	    					webView.stopLoading();
	    				}
	    			});
	            }
	        });
	        
	        // ProgressDialog の Cancel ボタン  
	        progressDialog.setButton(  
	          DialogInterface.BUTTON_NEGATIVE,  
	          "キャンセル",  
	          new DialogInterface.OnClickListener() {  
	            public void onClick(DialogInterface dialog, int which) {  
	              dialog.cancel();
	            }  
	          }  
	        );
	        progressDialog.show();
	        */
			break;
		case R.id.button_stop:
			webView.stopLoading();
			break;
		case R.id.button_back:
			if (webView.canGoBack())
				webView.goBack();
			break;
		case R.id.button_forward:
			if (webView.canGoForward())
				webView.goForward();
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

		menu.add(Menu.NONE, MENU_ID_PREFERENCE_MENU, Menu.NONE, R.string.preferences)
			.setIcon(R.drawable.locationsetting);
		menu.add(Menu.NONE, MENU_ID_MAP, Menu.NONE, R.string.menu_map)
			.setIcon(R.drawable.near);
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
		setAuthenticationCookies();
		switch (item.getItemId()) {
		case MENU_ID_PREFERENCE_MENU:
			startActivity(new Intent(this, ColoplPreferenceActivity.class));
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
	
	// Location listeningを中止
	private void stopLocationMeasurement() {
		((ColoplApplication) getApplication()).stopLocationMeasurement(true);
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

	private synchronized void sendLocations(boolean isAutoRegistered) {
		// 位置情報のアップデート中止
		stopLocationMeasurement();
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);
		progressDialog.setMessage( getString( isAutoRegistered ? R.string.sending_location_auto : R.string.sending_loaction));
		progressDialog.show();
		new Thread(new Runnable() {
			@Override
			public void run() {
				ArrayList<Location> loc = new ArrayList<Location>();
				ArrayList<Location> copyLoc = new ArrayList<Location>(getLocations());
				loc.add( LocationUtil.getMostAccurateLocation(copyLoc) );
				String locations = LocationUtil.getEncryptedLocations(loc);
				List<String> cookies = new ArrayList<String>();
				cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
				cookies.add(getConfig().getSession().getName() + "=" + getConfig().getSession().getSid());
				if (Config.debuggable) {
					long currentTime = System.currentTimeMillis();
					try {
						String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
						cookies.add("_dyhsiuj" + "=" + value);
					} catch (Exception e) {
						e.printStackTrace();
					}
					cookies.add("_yomr" + "=" + String.valueOf(currentTime));
				}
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
							if( MainActivity.this.isFinishing() ){
								return;
							}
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
													sendLocations(false);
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
			sendLocations(false);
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
		if( appUrlStr == null || nowUrlStr == null ){
			return false;
		}
		Uri appUrl = Uri.parse(appUrlStr);
		Uri nowUrl = Uri.parse(nowUrlStr);
		return appUrl.getHost().equals(nowUrl.getHost());
	}

	private void showLocationRetryDialog() {
		new AlertDialog.Builder(this)
				.setTitle(R.string.dialog_title_location_retry)
				.setIcon(R.drawable.spacedog)
				.setMessage(R.string.dialog_message_location_retry)
				.setCancelable(false)
				.setPositiveButton(R.string.retry,
						new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog,
									int whichButton) {
								setAuthenticationCookies();
								dialog.dismiss();
								webView.reload();
							}
						}).show();
	}

	private boolean flagCameFromError = false;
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
			enableButton(forwardButton, false);
			enableButton(menuButton, false);
			titleView.setText(R.string.loading);
			break;
		case ERROR:
			titleView.setText(R.string.loading_error);
			errorView.setVisibility(View.VISIBLE);
			webView.setVisibility(View.GONE);
			showFooter(false);
			flagCameFromError = true;
			// fall throw
		case LOADED:
			showAppPicker(false);
			webView.setVerticalScrollBarEnabled(true);
			webView.setHorizontalScrollBarEnabled(true);
			reloadButton.setVisibility(View.VISIBLE);
			stopButton.setVisibility(View.GONE);
			enableButton(backButton, webView.canGoBack());
			enableButton(forwardButton, webView.canGoForward());
			if (state == AppState.LOADED) {
				if( flagCameFromError ){
					webView.addJavascriptInterface(new JavascriptInterface(), "android");
					flagCameFromError = false;
				}
				webView.loadUrl("javascript:android.getFooterMenuData(footermenu.getData())");
			}
			
			break;
		case MENU_VISIBLE:
			enableButton(backButton, false);
			enableButton(reloadButton, false);
			enableButton(forwardButton, false);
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
			startLocationMeasurement();
		}
		isResultOKBackFromLocationConfirmActivity = false;
		
		ColoplApplication application = ((ColoplApplication) getApplicationContext());
		String docomoSPUrl = application.getUrlOfShowSPModeDialog();
		if( docomoSPUrl != null && docomoSPUrl.length() != 0 ){
			handler.post(new RunnableToShowSPModeDialog(docomoSPUrl) );
			application.setUrlOfShowSPModeDialog(null);
		}
	}

	@Override
	protected void onStop() {
		super.onStop();
		Log.e("MainActivity", "onStop");
		webView.clearCache(true);
		if( ! isToContinuingLocationFetch ){
			Log.e("MainActivity", "onStop: remove updates");
			stopLocationMeasurement();
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		stopLocationMeasurement();
		cancelAsyncTasks();
		webView.destroy();
		webView = null;
	}

	private List<Location> getLocations() {
		return ((ColoplApplication) getApplication()).getLocations();
	}
	

	private void startLocationMeasurement() {
		boolean started = ((ColoplApplication) getApplication()).startLocationMeasurement();
		if (!started) {
			String[] wording = getConfig().getLocationSettingWording();
			new AlertDialog.Builder(MainActivity.this)
					.setTitle(getString(R.string.location_error_title))
					.setMessage( wording == null
									? getString(R.string.cannot_access_location)
									: String.format(getString(R.string.cannot_access_location2), wording[0], wording[1]) )
					.setIcon(R.drawable.error_dog)
					.setCancelable(false)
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

	private void setAuthenticationCookies() {
		setCookie(getConfig().getCookieDomain(), getConfig()
				.getAndroidTokenCookieName(), getConfig().generateToken());
		if (Config.debuggable) {
			long currentTime = System.currentTimeMillis();
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
				setCookie(getConfig().getCookieDomain(), "_dyhsiuj", value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			setCookie(getConfig().getCookieDomain(), "_yomr", String.valueOf(currentTime));
		}
	}
	
	private class RunnableToShowSPModeDialog implements Runnable, DialogInterface.OnClickListener{
		private String authorizeUrl;
		private CheckBox notShowAgain;
		public RunnableToShowSPModeDialog(String url){
			authorizeUrl = url;
		}

    	@Override
		public void run() {
    		LayoutInflater factory = LayoutInflater.from(MainActivity.this);
            final View dialogView = factory.inflate(R.layout.alert_dialog_docomo_api, null);
            notShowAgain = (CheckBox) dialogView.findViewById(R.id.not_show_again);
    		AlertDialog alertDialog = new AlertDialog.Builder(MainActivity.this)
    			.setIcon(R.drawable.spacedog)
    			.setView(dialogView)
    			.setTitle( getString(R.string.need_spmode_authorize_title) )
    			.setCancelable(true)
    			.setPositiveButton( getString(R.string.need_spmode_authorize_ok), this )
    			.setNegativeButton( R.string.need_spmode_authorize_cancel, this )
    			.create();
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
		
	}

}
