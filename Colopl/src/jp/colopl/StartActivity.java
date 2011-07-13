package jp.colopl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jp.colopl.config.Config;
import jp.colopl.dialog.FelicaDialog;
import jp.colopl.dialog.ImagePickerDialogBuilder;
import jp.colopl.dialog.ImagePickerDialogCallback;
import jp.colopl.dialog.PhotoSubmitPickerDialogBuilder;
import jp.colopl.image.PhotoCropAsyncTask;
import jp.colopl.image.PhotoCropAsyncTaskDelegate;
import jp.colopl.image.PhotoUploadAsyncTask;
import jp.colopl.image.PhotoUploadAsyncTaskDelegate;
import jp.colopl.image.exception.ImageReadException;
import jp.colopl.libs.felica.FelicaCallback;
import jp.colopl.libs.felica.FelicaLib;
import jp.colopl.libs.felica.MobileFelicaClient;
import jp.colopl.notification.NotificationListActivity;
import jp.colopl.util.Crypto;
import jp.colopl.util.DialogUtil;
import jp.colopl.util.HTTP;
import jp.colopl.util.ImageUtil;
import jp.colopl.util.LocationUtil;
import jp.colopl.util.StringUtil;
import jp.colopl.view.AppPicker;
import jp.colopl.view.FooterButton;
import jp.colopl.view.FooterButtonContainer;
import jp.colopl.view.ImageButton;
import jp.colopl.view.LoadingPanel;
import jp.colopl.view.MenuGridAdapter;
import jp.colopl.view.MenuGridView;
import jp.colopl.view.ObservableHorizontalScrollView;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Picture;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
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
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.github.droidfu.concurrent.BetterAsyncTask;
import com.github.droidfu.imageloader.ImageLoader;

/**
 * webViewでコロプラを表示するメインActivity
 */
public class StartActivity extends ColoplActivity implements
		View.OnClickListener, ImagePickerDialogCallback, PhotoCropAsyncTaskDelegate, PhotoUploadAsyncTaskDelegate, FelicaCallback, MenuGridView.OnItemClickListener {	

	private static final String TAG = "StartActivity";

	private WebView webView;
	private String checkinUrl;

	private ImageButton backButton;
	private ImageButton reloadButton;
	private ImageButton forwardButton;
	private ImageButton stopButton;
	private ImageButton menuButton;
	private ImageButton checkinButton;
	private TextView titleView;
	
	//読込中のプログレスビュー用
	private Animation fadeoutAnimation, fadeinAnimation;
	private LoadingPanel loadingPanel;
		
	//現在表示しているページのメニュー情報を取得するURLを格納する
	private String menuSettingsUrl = null;
	
	private ImageView dogProgressImageView;
	private TextView dogProgressMessage;
	private AnimationDrawable dogProgressAnimation;
	
	private MenuGridView menuGridView;
	private MenuGridAdapter menuGridAdapter;
	private View webViewMask;
	private FrameLayout webViewRoot;
	
	private static final int MENU_ID_PREFERENCE_MENU = (Menu.FIRST + 1);
	private static final int MENU_ID_MAP = (Menu.FIRST + 2);
	private static final int MENU_ID_APP_END = (Menu.FIRST + 4);
	private static final int MENU_ID_INQUIRY = (Menu.FIRST + 5);
	private static final int MENU_ID_SHOW_HTML_SOURCE = (Menu.FIRST + 6);

	private boolean isToContinuingLocationFetch = false;
	private boolean isToShowLocationRetryDialog = false;
	private boolean isResultOKBackFromLocationConfirmActivity = false;

	private AppState state;

	// リロードボタン連打でアプリが落ちるため
	private JavascriptInterface javascriptInterface = new JavascriptInterface();
	
	private static final String FOOTER_JSON_ICON = "icon";
	private static final String FOOTER_JSON_LABEL = "label";
	private static final String FOOTER_JSON_LINK = "link";
	
	private final long MIN_INTERVAL_FOR_GET_APPINFO = 10 * 60 * 1000;  // 10min の msec 表現. 10分置きにアプリ一覧を取得する
	private long lastLoadTimeMillisGetAppInfo = 0L;  // 最後にアプリ一覧を取得した時間
	private FelicaLib felicaLibPush;    // push で友達招待用の felicaLib
	private FelicaLib felicaLibKazasu; // かざすフォルダ情報を読む時の felicaLib
	private PhotoCropAsyncTask photoCropAsyncTask;
	private PhotoUploadAsyncTask photoUploadAsyncTask;

	private String mailToPhotoSubmit;
	
	public enum AppState {
		LOADING, LOADED, MENU_VISIBLE, ERROR
	}
	
	public enum BottomBarState {
		GONE,
		FOOTER_VISIBLE,
		APPS_VISIBLE
	}
	
	@SuppressWarnings("unused")
	private BottomBarState bottomBarState;

	@SuppressWarnings("unused")
	private BroadcastReceiver receiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {	
			int count = intent.getIntExtra("count", 0);
			if (count == 0) {
				clearTitleView();
				return;
			}
			int id = 0;
			if (count < 10) {
				id = getResources().getIdentifier("n" + count,  "drawable", getPackageName());
			} else {
				id = R.drawable.more;
			}
			Drawable d = getResources().getDrawable(id);
			titleView.setCompoundDrawablesWithIntrinsicBounds(d, null, null, null);
			titleView.setText(getString(R.string.notification_new));
			titleView.setTextColor(Color.WHITE);
			titleView.setTag(new Integer(count));
			titleView.startAnimation(AnimationUtils.loadAnimation(StartActivity.this, R.anim.translate_down));
		}
	};
	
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
	
	private int footerButtonSize = 0;

	private class JavascriptInterface {
		
		@SuppressWarnings("unused")
		public void reloadErrorPage() {
			if (((ColoplApplication)getApplication()).networkIsConnected()) {
				String url = (String)webView.getTag();
				webView.loadUrl(url);
			}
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
		
		@SuppressWarnings("unused")
		public void setDevicePixcelRatio(float devicePixcelRatio) {
			getConfig().setDevicePixcelRatio(devicePixcelRatio);
			menuGridAdapter.setMenuImageSize(devicePixcelRatio);
			Log.e("devicePixcelRatio",Float.toString(getConfig().getDevicePixcelRatio()));
		}
		
		@SuppressWarnings("unused")
		public void checkMenuSettingsUrl(String obj) {
			if (obj == null) {
				setMenuButtonEnabled(false);
			} else {
				webView.loadUrl("javascript:android.setMenuSettingsUrl(document.getElementById('spMenuUrl').innerText)");
			}
		}
		
		@SuppressWarnings("unused")
		public void setMenuSettingsUrl(String url) {
			
			Pattern ptRes;
			Matcher mtRes;
			ptRes = Pattern.compile("\n");
			mtRes = ptRes.matcher(url);
			url = mtRes.replaceAll("");
			
			//div内のurlが変更ない場合
			/*
			if (url.equals(menuSettingsUrl)) {
				Bitmap bmp = menuGridAdapter.getCacheMenuImageBitmapMap().get(getConfig().getApplicationIdOfLastPage());
				
				//HashMapに保存されている場合、HashMapのビットマップを使用
				if (bmp != null) {
					menuGridAdapter.changeMenuImageBitmap(getConfig().getApplicationIdOfLastPage(), getConfig().getDevicePixcelRatio());
				} else {
					
				}
				
				setMenuButtonEnabled(true);
				
			}*/

			//メニュー取得URLが変更された場合（小アプリ間でページ遷移した場合）
			if (!url.equals(menuSettingsUrl)) {
				
				//現在のメニュー情報を取得するURLにに値を変更
//				menuSettingsUrl = url;
				
				//adapterに登録されているメニューを削除
				menuGridAdapter.clearMenuItems(menuGridView);
				
				//HashMapに保存されている場合、HashMapのビットマップを使用
//				Bitmap bmp = menuGridAdapter.getCacheMenuImageBitmapMap().get(getConfig().getApplicationIdOfLastPage());
//				if (bmp != null) {
//					menuGridAdapter.getMenuImage(getConfig().getApplicationIdOfLastPage());
//					menuGridAdapter.changeMenuImageBitmap(getConfig().getApplicationIdOfLastPage(), getConfig().getDevicePixcelRatio());
//				}
				
				Bitmap bmp = null;
				//HashMapに保存されてない場合、Json解析→HashMapにmenuSettingsUrlをキーに保存しておく
				if (bmp == null) {
					//ratioパラメーターを追加
					String ratioParameter = "?ratio=" + Float.toString(getConfig().getDevicePixcelRatio());
					String menuSettingsUrl = url + ratioParameter;
					
					WebSettings webSettings = webView.getSettings();
					String userAgentString = "";
					userAgentString = webSettings.getUserAgentString();
					
//					String cookie = getConfig().getSession().getName() + "=" + getConfig().getSession().getSid();
					
					long currentTime = System.currentTimeMillis();
					String value = "";
					try {
						value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
					} catch (Exception e) {
						e.printStackTrace();
					}
					//ローカル環境
//					String cookie = getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken() + "; " 
//					+ getConfig().getSession().getName() + "=" + getConfig().getSession().getSid();
//					+ "; "
					//STG
					String cookie = getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken() + "; " 
					+ getConfig().getSession().getName() + "=" + getConfig().getSession().getSid() + "; "
					+ "_dyhsiuj=" + value + "; "
					+ "_yomr" + String.valueOf(currentTime);
					
					String menuDataJson = HTTP.getAddingUserAgent(menuSettingsUrl, cookie, userAgentString);
					
					JSONObject json = null;
					JSONArray menuesJsonArray = null;
					
					if (menuDataJson != null) {
						//json解析
						try {
							json = new JSONObject(menuDataJson);
							
							JSONObject statusJson = json.getJSONObject("status");
							
							//jsonが正常でない場合はメニューをdisableに
							if (statusJson.getInt("code") != 100) {
								setMenuButtonEnabled(false);
								return;
							}
							
							//applicatioinIdをConfigに保存、のちのちpreferenceに保存？
							int applicationId = json.getInt("applicationId");
							getConfig().setApplicationIdOfLastPage(applicationId);
							
							//画像のURL
							String imageUrl = json.getString("imageUrl");
							//HashMapに保存
							menuGridAdapter.putCacheMenuImageUrlMap(applicationId, imageUrl);
							
							//menu画像を取得
							menuGridAdapter.getMenuImage(applicationId);
							menuGridAdapter.setMenuImageBitmap(applicationId, getConfig().getDevicePixcelRatio());
							
							menuesJsonArray = json.getJSONArray("menues");
							
						} catch (JSONException e) {
							e.printStackTrace();
							return;
						}
							
						List<String> menuItemCaptionList = new ArrayList<String>();
						List<String> menuItemTargetUrlList = new ArrayList<String>();
						
						for (int i = 0; i < menuesJsonArray.length(); i++) {						
							try {
								JSONObject menuJson = (JSONObject) menuesJsonArray.get(i);
								int index = menuJson.getInt("index");
								String linkUrl = menuJson.getString("linkUrl");
								menuItemTargetUrlList.add(linkUrl);
								String caption = menuJson.getString("caption");
								menuItemCaptionList.add(caption);
								menuGridAdapter.addMenuItem(caption, linkUrl, menuGridView);
							} catch (JSONException e) {
								e.printStackTrace();
								continue;
							}
						}
						
						menuGridAdapter.putCaptionToCacheMenuItemCaptionMap(getConfig().getApplicationIdOfLastPage(), menuItemCaptionList);
						menuGridAdapter.putMenuItemTargetUrlToMap(getConfig().getApplicationIdOfLastPage(), menuItemTargetUrlList);
						setMenuButtonEnabled(true);
					}
				}
			}
		}
		
		@SuppressWarnings("unused")
		public void enableMenuButton(String defined) {
			final boolean existsToggleMenu = Boolean.valueOf(defined);
			// Menu Button
			if (menuButton != null) {
				handler.post(new Runnable() {
					@Override
					public void run() {
						if( existsToggleMenu )  {
							setBottomBarState(BottomBarState.FOOTER_VISIBLE);
						}
						else{
							setBottomBarState(BottomBarState.GONE);
						}
					}
				});
			}
		}

		@SuppressWarnings("unused")
		public void getFooterMenuData(final String data) {
			handler.post(new Runnable() {
				@Override
				public void run() {
					if (StartActivity.this.isFinishing()) {
						footerButtonSize = 0;
						return;
					}
					
					if (data.equals("undefined") || data.equals("\"\"") || data.equals("null") || data.equals("")) {
						footerButtonSize = 0;
						showFooter(false);
						return;
					}	
					 
					int displayWidth = webView.getWidth();
					float scale = StartActivity.this.getResources().getDisplayMetrics().density;
					// 高さを48dipにする
					int displayHeight = (int)(48 * scale + 0.5f);
					try {
						LinearLayout layout = (LinearLayout) findViewById(R.id.footer_buttons);
						JSONArray footerArray = new JSONArray(data);
						ArrayList<JSONObject> footerList = new ArrayList<JSONObject>();
						// まず有効な footerButton の JSONObject の数を数える
						for (int i = 0; i < footerArray.length(); i++) {
							Object obj = footerArray.get(i);
							if( !(obj instanceof JSONObject) ){  // JSONObject#Null などはこの条件が成立する
								continue;
							}
							footerList.add( (JSONObject)obj );
						}

						// 有効な ボタン設定をボタンとして設置する
						int width = displayWidth / (footerList.size() + 1);
						FrameLayout checkinPanel = (FrameLayout) findViewById(R.id.button_checkin_panel);
						checkinPanel.setLayoutParams(new LinearLayout.LayoutParams(width, displayHeight));
						
						footerButtonSize = footerList.size();
						
						for( int i = 0; i < footerList.size(); i++ ){
							JSONObject footerJSON = footerList.get(i);
							String title = getStringFromJSONObject(footerJSON, FOOTER_JSON_LABEL);
							String iconUrl = getStringFromJSONObject(footerJSON, FOOTER_JSON_ICON);
							String targetUrl = getStringFromJSONObject(footerJSON, FOOTER_JSON_LINK);
							if( targetUrl != null ){
								targetUrl = targetUrl.replaceAll("&amp;", "&");
							}
							FooterButtonContainer button = (FooterButtonContainer) layout.getChildAt(i);
							if (button == null) {
								button = new FooterButtonContainer( StartActivity.this, title, iconUrl, targetUrl);
								button.setLayoutParams(new FrameLayout.LayoutParams(width, displayHeight));
								button.setOnClickListener(StartActivity.this);
								layout.addView(button);
							} else {
								button.updateButton(title, iconUrl, targetUrl);
								ViewGroup.LayoutParams params = button.getLayoutParams();
								params.height = displayHeight;
								params.width = width;
								button.setLayoutParams(params);
								button.setVisibility(View.VISIBLE);
							}
						}
						
						// ボタンが3つに見たない時は空いた Button を GONE にする
						for (int i = footerList.size(); i < layout.getChildCount(); ++i) {
							FooterButtonContainer button = (FooterButtonContainer) layout.getChildAt(i);
							if (button != null) {
								ViewGroup.LayoutParams params = button.getLayoutParams();
								params.height = displayHeight;
								params.width = 0;
								button.setLayoutParams(params);
								button.setVisibility(View.GONE);
							}
						}

					} catch (JSONException e) {
						footerButtonSize = 0;
						e.printStackTrace();
					}
				}
				
				private String getStringFromJSONObject(JSONObject jsonObj, String key){
					if( !jsonObj.has(key) ){
						return null;
					}
					String str = null;
					try {
						str = jsonObj.getString(key);
					} catch (JSONException e){
					}
					if( str == null || str.equals("undefined") || str.equals("\"\"") || str.equals("null") || str.equals("") ){
						return null;
					}
					return str;
				}
			});
		}
	}
	
	private void setMenuButtonEnabled(Boolean enabled) {
		if (enabled) {
			enableMenuButton();
		} else {
			disableMenuButton();
		}
	}
	
	private void enableMenuButton() {
		handler.post(new Runnable() {
			@Override
			public void run() {
				menuButton.setEnabled(true);
			}
		});
	}
	
	private void disableMenuButton() {
		handler.post(new Runnable() {
			@Override
			public void run() {
				menuButton.setEnabled(false);
			}
		});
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
		
		public ColoplWebViewClient() {
			super();
		}
				
		@Override
		public void onPageStarted(WebView view, String urlString, Bitmap favicon) {
			super.onPageStarted(view, urlString, favicon);
			stopLocationMeasurement();
			if (StartActivity.this.isPrefetchLocationUrl(urlString)) {
				startLocationMeasurement();
			}
			switchState(AppState.LOADING);
			startDogProgress();
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url) {
			if (!StringUtil.isSameHost(wv.getUrl(), url)) {
				setBottomBarState(BottomBarState.GONE);
			}
			setAuthenticationCookies();
			if (url.startsWith(getConfig().getUrlOfPlTop())) { // "http://pl.colopl.jp/c/c/" で *始まる* url の場合
				// url が "http://pl.colopl.jp/c/c/" かつ a, c, p パラメータがない場合は felica かざすフォルダの パラメータ付きの url へ移動する
				String urlWithFelicaParam = getFelicaNewComerUrl(url); 
				if( urlWithFelicaParam != null ){
					wv.loadUrl(urlWithFelicaParam);
					return true;
				}
			}
			if (url.startsWith(getConfig().getUrlOfFelicaInviteButton())) {
				String urlOfFelicaInvite = getFelicaInviteUrl(url);
				if( urlOfFelicaInvite != null ){
					felicaDialogBuilder = new FelicaDialog.Builder(StartActivity.this, urlOfFelicaInvite);
					FelicaDialog dialog = felicaDialogBuilder.createConfirmFelicaMarkDialog();
					dialog.show();
					return true;
				}
				return false;
			}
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
			if (url.startsWith(getConfig().getUrlOfProfileCameraButton())) {
				showImagePickerDialog();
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
			} else if (url.startsWith("mailto:") && url.matches(getConfig().getMailToPhotoSubmit())) {
				mailToPhotoSubmit = url.replace("mailto:", "");
				(new PhotoSubmitPickerDialogBuilder(StartActivity.this, webView)).create(StartActivity.this).show();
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
			startPageFinishedTask(StartActivity.this);
						
			if (Config.debuggable) {
				Toast.makeText(getApplicationContext(), url, Toast.LENGTH_LONG).show();
			}
			view.loadUrl("javascript:android.setTitle(document.title)");
			//devicePixcelRatioの取得は一度のみにするため
			if (getConfig().getDevicePixcelRatio() == 0) { 
				view.loadUrl("javascript:android.setDevicePixcelRatio(window.devicePixelRatio)");
			}
			view.loadUrl("javascript:android.checkMenuSettingsUrl(document.getElementById('spMenuUrl'))");
			switchState(AppState.LOADED);
			view.loadUrl("javascript:android.enableMenuButton(typeof mainmenu.switchMenu == 'function')");
			stopDogProgress();//戻る、進むボタンの場合、ここで宇宙犬のプログレスバをストップする
		}
		
		@Override
		public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
			super.doUpdateVisitedHistory(view, url, isReload);
			stopDogProgress();//ページをレンダリングし始めたら宇宙犬のプログレスをストップ
		}
		
		@Override
		public void onReceivedError(WebView view, int errorCode,
				String description, String failingUrl) {
			super.onReceivedError(view, errorCode, description, failingUrl);
			if (errorCode == -2 || errorCode == -6 || errorCode == -8) {
				switchState(AppState.ERROR);
				view.setTag(failingUrl);
				view.loadDataWithBaseURL(null, getErrorPageHtml(), "text/html", "utf-8", failingUrl);
			} else {
				Log.e(TAG, "ErrorCode:" + errorCode + " Description:" + description + " URL:" + failingUrl);
			}
		}
		
		private String getErrorPageHtml() {
			AssetManager as = getResources().getAssets();
			BufferedReader br = null;  
	        StringBuilder sb = new StringBuilder(); 
			try {
				InputStream is = as.open("error.html");
				br = new BufferedReader(new InputStreamReader(is));
                String str;     
                while((str = br.readLine()) != null){     
                    sb.append(str);    
                }   
			} catch (IOException e) {
				e.printStackTrace();
			} finally {
				if (br != null) {
					try { br.close(); } catch (IOException e) {}
				}
			}
			return sb.toString();
		}
	}
	
		
		// url が pl のトップ(ドーム一覧) の場合、かざすフォルダIDのパラメータを付与した URL を返す。
		// かざすフォルダのID がない場合は null を返す
		private String getFelicaNewComerUrl(String url){
			String path = null;
			List<NameValuePair> params = null;
			String plTopUrl = getConfig().getUrlOfPlTop();
			String plTopPath = getConfig().getPathOfPlTop();
			try {
				URI uri = new URI(url);
				path = uri.getPath();
				params = null;
				params = URLEncodedUtils.parse( uri, "UTF-8");
			} catch (URISyntaxException e) {
				// TODO Auto-generated catch block
				Log.e("MainActivity", "failed to new URI object. url = " + url + ", Exception = " + e.toString());
				return null;
			}
			if( path != null && plTopPath != null && path.equals(plTopPath) ){
				boolean hasAdParam = false;
				ArrayList<BasicNameValuePair> newNvpList = new ArrayList<BasicNameValuePair>();
				if( params != null ){
					for( NameValuePair nvp : params ){
						String name = nvp.getName();
						String value = nvp.getValue();
						newNvpList.add(new BasicNameValuePair(name, value));
						if( name.equals("c") || name.equals("a") || name.equals("p") ){
							// すでにアライアンスコードが付いている時は Felica 入会用の URL を返さない
							hasAdParam = true;
						}
					}
				}
				if( ! hasAdParam ){
					// TODO: felica チップから ID を読み取る 
					String encryptedFelicaKazasuID = getApplicationContext().getEncryptedFelicaKazasuID();
					if( encryptedFelicaKazasuID != null ){ // encryptedFelicaKazasuID が正しく値が取れたときのみパラメータを付与する。
						// encryptedFelicaKazasuID が null の時は felica 非対応、felica read エラー、かざすフォルダのエリア情報がない場合、など。
						newNvpList.add(new BasicNameValuePair("c", getConfig().getFelicaAllianceCode() ));
						newNvpList.add(new BasicNameValuePair("a", encryptedFelicaKazasuID));
						String newQueryString = URLEncodedUtils.format(newNvpList, "UTF-8");
						String newUrl = plTopUrl + "?" + newQueryString;
						return newUrl;
					}
				}
			}
			return null;
		}
		
	private String getFelicaInviteUrl(String url){
		String inviteUrl = StringUtil.getQueryParamter(url, "url");
		return inviteUrl;		
	}
		
	private void startDogProgress() {
		dogProgressMessage.setText(getString(R.string.loading));
		loadingPanel.setVisibility(View.VISIBLE);
		dogProgressImageView.setVisibility(View.VISIBLE); 
		dogProgressMessage.setVisibility(View.VISIBLE);
		loadingPanel.setAnimation(AnimationUtils.loadAnimation(this, R.anim.fadein));//set animation
		dogProgressAnimation.start();
	}
	
	private void stopDogProgress() {
		loadingPanel.setAnimation(fadeoutAnimation);//set animation
		dogProgressAnimation.stop();
		loadingPanel.setVisibility(View.GONE);
	}

	/*
	 * webViewでページを読み込むときに、横スライドのアニメーションをつける
	 */
	public void loadWithSlideAnimation(String url) {
		webViewMask.setVisibility(View.VISIBLE);
		setBottomBarStateRunnable(BottomBarState.GONE);
		webViewRoot.setAnimation(AnimationUtils.loadAnimation(this, R.anim.webview_rightin));
		webView.loadUrl(url);
		switchState(AppState.LOADING);//webviewと同じページを選択した場合、メニューが消えないため
		startDogProgress();//ここで呼ばないとなぜかLoadingPanelがVISIBLEにならないので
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
			lastLoadTimeMillisGetAppInfo = System.currentTimeMillis();
		}
	}
	
	LoadApplicationsTask loadApplicationsTask;
	
	private void startLoadApplicationsTask() {
		// sid が取れる時はそれを url の後ろに付けて、開始済みアプリの情報のみを取得する
		String urlOfApplicationsUrl = getConfig().getUrlOfApplicationsUrl();
		String sid = getConfig().getSession().getSid();
		String targetUrl = urlOfApplicationsUrl + ((sid!=null && sid.length() != 0)? "/"+sid : "" );
		loadApplicationsTask = new LoadApplicationsTask(this);
		loadApplicationsTask.disableDialog();
		loadApplicationsTask.execute(targetUrl);
	}
	
	private void startLoadApplicationsTaskIfTimePassed(){
		long now = System.currentTimeMillis();
		if( now - lastLoadTimeMillisGetAppInfo > MIN_INTERVAL_FOR_GET_APPINFO ){
			cancelLoadApplicationsTask();
			startLoadApplicationsTask();
		}
	}
	
	private void cancelLoadApplicationsTask() {
		if (loadApplicationsTask != null) {
			loadApplicationsTask.cancel(true);
		}
	}
	
	private void cancelAsyncTasks() {
		cancelLoadApplicationsTask();
		cancelPageFinishedTask();
		cancelPhotoCropAsyncTask();
		cancelPhotoUploadAsyncTask();
	}

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		startActivityForResult(new Intent(this, SplashActivity.class), ColoplApplication.REQUEST_SHOW_LOADING_SCREEN);
		setContentView(R.layout.webview);
		// Back Button
		backButton = (ImageButton) findViewById(R.id.button_back);
		backButton.setOnClickListener(this);

		// Reload Button
		reloadButton = (ImageButton) findViewById(R.id.button_reload);
		reloadButton.setOnClickListener(this);

		// Back Button
		forwardButton = (ImageButton) findViewById(R.id.button_forward);
		forwardButton.setOnClickListener(this);

		// Stop Button
		stopButton = (ImageButton) findViewById(R.id.button_stop);
		stopButton.setOnClickListener(this);

		// Menu Button
		menuButton = (ImageButton) findViewById(R.id.button_menu);
		menuButton.setOnClickListener(this);

		//spacedog progress
		loadingPanel = (LoadingPanel) findViewById(R.id.progressView);
		dogProgressImageView = (ImageView) findViewById(R.id.dogProgressImage);
		dogProgressMessage = (TextView) findViewById(R.id.progressMessage);
		dogProgressImageView.setBackgroundResource(R.anim.dogprogress);
		dogProgressAnimation = (AnimationDrawable) dogProgressImageView.getBackground();
		
		//menu用
		webViewMask = (View) findViewById(R.id.webview_mask);
		webViewRoot = (FrameLayout) findViewById(R.id.webviewRoot);
		menuGridView = (MenuGridView) findViewById(R.id.menu_grid_view);
		menuGridAdapter = new MenuGridAdapter(this, R.layout.item, getConfig());
		menuGridView.setAdapter(menuGridAdapter);  
		menuGridView.setOnItemClickListener(this);
		
		// Location Register
		checkinButton = (ImageButton) findViewById(R.id.button_checkin);
		checkinButton.setOnClickListener(this);

		titleView = (TextView) findViewById(R.id.text_title);
		titleView.setOnClickListener(this);
		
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
		
		WebSettings wb = webView.getSettings();
		wb.setRenderPriority(WebSettings.RenderPriority.HIGH);

		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new WebChromeClient());
		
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
		
		// Felica かざすフォルダID 読み込み
		felicaLibKazasu = new FelicaLib(this, handler);
		felicaLibKazasu.openFelicaClient(this);

		//startService(new Intent(this, NotificationService.class));
		//IntentFilter filter = new IntentFilter(NotificationService.ACTION_CHANGED_NOTIFICATION);
		//registerReceiver(receiver, filter);
	}
	
	/*
	 * Menuアイコンが押されたときのクリックリスナー
	 */
	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		menuGridAdapter.scaleupTouchedIcon(position, view);
		loadWithSlideAnimation(menuGridAdapter.getItem(position).getTargetUrl());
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
	protected void onNewIntent(Intent intent) {
		super.onNewIntent(intent);
		setIntent(intent);
		if (intent.getData() != null && intent.getData().getScheme().equals("http")) {
			loadUrlInLaunch();
		} else {
			NotificationManager manager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
			manager.cancel(R.string.app_name);
		}		
	}

	@Override
	protected void onRestart() {
		super.onRestart();
		Log.e(TAG, "onRestart");
		isToContinuingLocationFetch = false;
		boolean toPrefetch = false;
		toPrefetch = (webView != null && isPrefetchLocationUrl( webView.getUrl() ) );
		if( toPrefetch && ! isResultOKBackFromLocationConfirmActivity ){
			Log.e(TAG, "startLocationMeasurement");
			startLocationMeasurement();
		}
		isResultOKBackFromLocationConfirmActivity = false;
		
		ColoplApplication application = getApplicationContext();
		String docomoSPUrl = application.getUrlOfShowSPModeDialog();
		if( docomoSPUrl != null && docomoSPUrl.length() != 0 ){
			handler.post(new RunnableToShowSPModeDialog(docomoSPUrl) );
			application.setUrlOfShowSPModeDialog(null);
		}
		// アプリ一覧の取得
		startLoadApplicationsTaskIfTimePassed();
	}

	@Override
	protected void onStop() {
		super.onStop();
		Log.e(TAG, "onStop");
		if( ! isToContinuingLocationFetch ){
			Log.e(TAG, "onStop: remove updates");
			stopLocationMeasurement();
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		webView.clearCache(true);
		handler.removeCallbacksAndMessages(null);
		//unregisterReceiver(receiver);
		stopLocationMeasurement();
		cancelAsyncTasks();
		webView.destroy();
		webView = null;
	}
	
	private void loadUrlInLaunch() {
		
		setAuthenticationCookies();

		String mainUrl = getConfig().getUrlOfStart();
		if (getConfig().getRequiredVersion() > getVersionCode()) {
			mainUrl = getConfig().getUrlOfUpgrade();
		} else if (Intent.ACTION_VIEW.equals(getIntent().getAction())) {
			mainUrl = getIntent().getDataString();
		}
		webView.loadUrl(mainUrl);
	}
	
	private int getVersionCode() {
		int versionCode = 0;
		try {
			String packegeName = getPackageName();
			versionCode = getPackageManager().getPackageInfo(packegeName,
					PackageManager.GET_META_DATA).versionCode;
		} catch (NameNotFoundException e) {
			e.printStackTrace();
		}
		return versionCode;
	}

	@Override
	public void onClick(View v) {
		// 10分以上放置すると対応してませんページに飛ばされるので。
		setAuthenticationCookies();
		switch (v.getId()) {
		case R.id.button_reload:
			webView.stopLoading();
			webView.reload();
			break;
		case R.id.button_stop:
			setBottomBarStateRunnable(BottomBarState.FOOTER_VISIBLE);
			webView.stopLoading();
			if(webViewMask.getVisibility() == View.VISIBLE) {
				webViewMask.setVisibility(View.GONE);
			}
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
			onClickSoftMenuButton();
			break;
		case R.id.button_checkin:
			webView.loadUrl(getConfig().getUrlOfMulticastCheckIn());
			break;
		case R.id.text_title:
			Intent intent = new Intent(this, NotificationListActivity.class);
			int count = 0;
			if (titleView.getTag() != null) {
				count = (Integer)titleView.getTag();
				titleView.setTag(null);
			} 
			intent.putExtra("count", count);
			startActivityForResult(intent, ColoplApplication.REQUEST_SHOW_NOTIFICATION);
			clearTitleView();
			break;
		default:
//			if (isAppPickerVisible()) {
//				setBottomBarStateRunnable(BottomBarState.FOOTER_VISIBLE);
//			}
			FooterButton b = (FooterButton) v;
			String targetUrl = b.getTargetUrl();
			if( targetUrl != null ){
				if (isAppPickerVisible()) {
					loadWithSlideAnimation(targetUrl);
				} else {
					webView.loadUrl(targetUrl);
				}
			}
			break;
		}
	}

	private void onClickSoftMenuButton(){
		if (state == AppState.LOADED) {
			menuGridView.show();
			switchState(AppState.MENU_VISIBLE);
			setBottomBarStateRunnable(BottomBarState.APPS_VISIBLE);
			populateApps();
		} else {
			switchState(AppState.LOADED);
			setBottomBarStateRunnable(BottomBarState.FOOTER_VISIBLE);
			menuGridView.hide();
		}
	}
	
	@Override
	protected void onRestoreInstanceState(Bundle savedInstanceState) {
		super.onRestoreInstanceState(savedInstanceState);
		webView.restoreState(savedInstanceState);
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

		if (Config.debuggable) {
			menu.add(Menu.NONE, MENU_ID_SHOW_HTML_SOURCE, Menu.NONE, R.string.menu_show_html_source);
		}
		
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
			startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")));
			return true;
		case MENU_ID_INQUIRY:
			startActivity(new Intent(this, InquiryActivity.class));
			return true;
		case MENU_ID_APP_END:
			finish();
			return true;
		case MENU_ID_SHOW_HTML_SOURCE:
			Intent intent = new Intent(this, HtmlSourceActivity.class);
			intent.putExtra("url", webView.getUrl());
			startActivity(intent);
			return true;
		}

		return super.onOptionsItemSelected(item);
	}
	
	private FelicaDialog.Builder felicaDialogBuilder;
	private String pushUrl;
	private ProgressDialog dogProgress;
	
	public void pushFelica(String pushUrl) {

		handler.post(new Runnable(){
			@Override
			public void run() {
				dogProgress = new ProgressDialog(StartActivity.this);
				dogProgress.setMessage(getString(R.string.felica_in_sending));
				dogProgress.show();
			}
			
		});
		        
		// 実際の push 処理は Felica からコールバックされる successOpenFelica に実装している
		this.pushUrl = pushUrl;
		felicaLibPush = new FelicaLib(this, handler);
		felicaLibPush.openFelicaClient(this);
	}

	@Override
	public void successOpenFelica(final FelicaLib felicaLib, final MobileFelicaClient mfc) {
		if( felicaLib == felicaLibKazasu){
			String encrypted = null;
			Log.i(TAG, "successOpenFelica (felicaKazasu)");
			String IDm = felicaLib.getIDm();
			String kazasuID = null;
			if( IDm != null ){
				kazasuID = felicaLib.readKZSId();
			}
			felicaLib.closeFelicaAndDisconnectService();
			if( kazasuID != null && IDm != null){
//				Log.d(TAG, "IDm = " + IDm);
//				Log.d(TAG, "kazasuID = " + kazasuID);
				// IDm と かざすフォルダID を取得できれば日付をカンマ区切りで連結する
				String kazasuInfo = FelicaLib.genKazasuInfoString(IDm, kazasuID);
				try {
					encrypted = Crypto.encrypt(kazasuInfo);
				} catch (Exception e) {
					Log.e(TAG, "failed to encrypt");
				}
			}
			else{
				Log.i(TAG, "failed to readKZSId");
			}
			getApplicationContext().setEncryptedFelicaKazasuID(encrypted);
		}
		else{ // felicaLib == this.felicaLibPush
			Log.e(TAG, "successOpenFelica (felicaLib)");
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(pushUrl));
			mfc.pushToSendIntent(intent);
			felicaLib.closeFelicaAndDisconnectService();
			showFelicaConfirmSentDialog();
		}
	}

	@Override
	public void failedOpenFelica(final FelicaLib felicaLib, final int errorType, Exception e){
		if( felicaLib == felicaLibKazasu){
			Log.e(TAG, "successOpenFelica (felicaLib)");
		}
		else{ // felicaLib == this.felicaLibPush
			showFelicaOpenErrorDialog();
		}
	}

	private void showFelicaConfirmSentDialog(){
		handler.post(new Runnable(){
			@Override
			public void run() {
				dogProgress.dismiss();
				FelicaDialog dialog = felicaDialogBuilder.createConfirmSentDialog();
				dialog.show();
			}
		});
	}

	private void showFelicaOpenErrorDialog(){
		handler.post(new Runnable(){
			@Override
			public void run() {
				dogProgress.dismiss();
				FelicaDialog dialog = felicaDialogBuilder.createOpenErrorDialog();
				dialog.show();
			}
		});
	}
	
	// Location listeningを中止
	private void stopLocationMeasurement() {
		((ColoplApplication) getApplication()).stopLocationMeasurement(true);
	}
	
	private void showImagePickerDialog(){
		(new ImagePickerDialogBuilder(this, webView)).create(this).show();
	}

	// キー押下時
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			// 戻るボタン押下時
			if ( state == AppState.MENU_VISIBLE ) {
				onClickSoftMenuButton();
			}
			else if (webView.canGoBack()) {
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
		showLoadingPanel(isAutoRegistered ? R.string.sending_location_auto : R.string.sending_loaction, true);
		ArrayList<Location> loc = new ArrayList<Location>();
		ArrayList<Location> copyLoc = new ArrayList<Location>(getLocations());
		loc.add( LocationUtil.getMostAccurateLocation(copyLoc) );
		final String locations = LocationUtil.getEncryptedLocations(loc);

		new Thread(new Runnable() {
			@Override
			public void run() {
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
				dismissLoadingPanel();
				// ネットワークトラブル等
				if (response == null) {
					// UIスレッドで実行
					handler.post(new Runnable() {
						@Override
						public void run() {
							if( StartActivity.this.isFinishing() ){
								return;
							}
							new AlertDialog.Builder(StartActivity.this)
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
			}
		}).start();
	}

	private void transitionActivityToLocationConfirm(Location locationForMap) {
		Location locationToBeSent = (locationForMap != null) ? new Location(locationForMap) : null;
		Intent intent = new Intent(this, LocationConfirmActivity.class);
		intent.putExtra(LocationConfirmActivity.EXTRAS_KEY_LOCATION, locationToBeSent);
		startActivityForResult(intent, ColoplApplication.REQUEST_SHOW_LOCATION_CONFIRM);
	}

	@Override
	protected void onActivityResult (int requestCode, int resultCode, Intent data){
		Log.d(TAG, "onActivityResult");

		if (requestCode == ColoplApplication.REQUEST_SHOW_LOADING_SCREEN) {
			onActivityResultShowLoadingScreen(requestCode, resultCode, data);
		} else if( requestCode == ColoplApplication.REQUEST_SHOW_LOCATION_CONFIRM ){
			onActivityResultShowLocaitonConfirm(requestCode, resultCode, data);
		} else if (requestCode == ColoplApplication.REQUEST_SHOW_NOTIFICATION) {
			if (resultCode == RESULT_OK) {
				setAuthenticationCookies();
				webView.loadUrl(data.getStringExtra("url"));
			}
		} else if ( requestCode == ColoplApplication.REQUEST_CHOICE_IMAGE) {
			onActivityResultChoiceImage(requestCode, resultCode, data);
		} else if ( requestCode == ColoplApplication.REQUEST_CAMERA_CAPTURE) {
			onActivityResultCameraCapture(requestCode, resultCode, data);
		} else if (requestCode == ColoplApplication.REQUEST_CHOICE_IMAGE_FOR_SUBMIT
				|| requestCode == ColoplApplication.REQUEST_CAMERA_CAPTURE_FOR_SUBMIT) {
			if (resultCode == RESULT_OK) {
				Intent i = new Intent(this, PhotoSubmitActivity.class);
				if (data != null) {
					i.setData(data.getData());
				}
				i.putExtra(PhotoSubmitActivity.EXTRA_MAIL_ADDRESS, mailToPhotoSubmit);
				startActivity(i);
			}
		}
	}

	private void onActivityResultShowLoadingScreen(int requestCode, int resultCode, Intent data) {
		if (resultCode == RESULT_OK) {
			loadUrlInLaunch(); 
		} else if (resultCode == RESULT_CANCELED) {
			finish();
		}
	}

	private void onActivityResultShowLocaitonConfirm (int requestCode, int resultCode, Intent data){
		if( resultCode == RESULT_OK ) {
			Log.d("MainActivity", "onActivityResult: RESULT_OK");
			isResultOKBackFromLocationConfirmActivity = true;
			sendLocations(false);
		} else if (resultCode == RESULT_CANCELED) {
			isToShowLocationRetryDialog = true;
		}
	}

	private void onActivityResultChoiceImage(int requestCode, int resultCode, Intent data) {
		if (resultCode != RESULT_OK) { 
			return;
		}
		
		showLoadingPanel(R.string.upload_profile_image, false);
		
		File croppedImage = ImageUtil.getTempFile(this.getApplicationContext());
		
		String croppedImagePath = croppedImage.getAbsolutePath();
		FileOutputStream out = null;
		try {
			out = new FileOutputStream(croppedImagePath);
			Bitmap bitmap = (Bitmap) data.getExtras().get("data");
			boolean compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, ImageUtil.OUTPUT_QUALITY, out);
			bitmap.recycle();
			if (!compressed) {
				DialogUtil.showImageResizeErrorDialog(this);
				return;
			}
		} catch (IOException e) {
			//
		} finally {
			if (out != null) try { out.close(); } catch (IOException e) {}
		}
		if (out == null) {
			dismissLoadingPanel();
			DialogUtil.showImageReadErrorDialog(this);
			return;
		}
		
		uploadProfileImage(croppedImage);
	}
	
	@Override
	public void photoUploadSuccess() {
		dismissProgressDialog();
		webView.reload();
	}

	@Override
	public void photoUploadFailure() {
		dismissLoadingPanel();
		DialogUtil.showImageUploadErrorDialog(this);
	}

	@Override
	public void photoCropSuccess() {
		uploadProfileImage(ImageUtil.getTempFile(this.getApplicationContext()));
	}
	
	@Override
	public void photoCropFailure(Exception e) {
		dismissLoadingPanel();
		if (e instanceof ImageReadException) {
			DialogUtil.showImageReadErrorDialog(this);
		} else {
			DialogUtil.showImageResizeErrorDialog(this);
		}
	}

	private void onActivityResultCameraCapture(int requestCode, int resultCode, Intent data) {
		if (resultCode == RESULT_OK) {
			showLoadingPanel(R.string.upload_profile_image, false);
			startPhotoCropAsyncTask();
		}
	}

	private void startPhotoCropAsyncTask() {
		photoCropAsyncTask = new PhotoCropAsyncTask(this);
		photoCropAsyncTask.setDelegate(this);
		photoCropAsyncTask.execute((Void[])null);
	}
	
	private void cancelPhotoCropAsyncTask() {
		if (photoCropAsyncTask != null) {
			photoCropAsyncTask.cancel(true);
		}
	}
	
	private void startPhotoUploadAsyncTask(String postUrl, File croppedImage, List<NameValuePair> postData, List<String> cookies) {
		photoUploadAsyncTask = new PhotoUploadAsyncTask(this, postUrl, croppedImage, postData, cookies);
		photoUploadAsyncTask.setDelegate(this);
		photoUploadAsyncTask.execute((Void[])null);
	}
	
	private void cancelPhotoUploadAsyncTask() {
		if (photoUploadAsyncTask != null) {
			photoUploadAsyncTask.cancel(true);
		}
	}
	
	private void uploadProfileImage(File croppedImage) {
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("mainToken", getConfig().getSession().getSid()));
		List<String> cookies = new ArrayList<String>();
		cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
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
		startPhotoUploadAsyncTask(getConfig().getUrlOfPhotoUpload(), croppedImage, postData, cookies);
	}
		
	@Override
	public void onWebViewCaptured(Picture picture) {
		((ColoplApplication) getApplicationContext()).screenShot = picture; 
		Intent intent = new Intent(this, ScreenshotActivity.class);
	    intent.putExtra(ScreenshotActivity.PictureWidth, webView.getWidth());
	    intent.putExtra(ScreenshotActivity.PictureHeight, webView.getHeight());
	    int scrollY = webView.getScrollY();
		intent.putExtra(ScreenshotActivity.PictureOffset, scrollY);
		startActivity(intent);
	}
	private boolean isAppPickerVisible() {
		boolean visible = false;
		AppPicker layout = (AppPicker) findViewById(R.id.app_picker);
		if (layout != null)
			visible = layout.getVisibility() != View.GONE;
		return visible;
	}
	
	
	
	private Runnable appsVisibleRunnable = new Runnable(){
		public void run() {
			setBottomBarState(BottomBarState.APPS_VISIBLE);
		}
	};

	private Runnable footerVisibleRunnable = new Runnable(){
		public void run() {
			setBottomBarState(BottomBarState.FOOTER_VISIBLE);
		}
	};

	private Runnable footerGoneRunnable = new Runnable(){
		public void run() {
			setBottomBarState(BottomBarState.GONE);
		}
	};
	
	private void setBottomBarStateRunnable(BottomBarState state){
		handler.removeCallbacks(footerVisibleRunnable);
		handler.removeCallbacks(footerGoneRunnable);
		handler.removeCallbacks(appsVisibleRunnable);
		switch (state) {
		case GONE:
			handler.post(footerGoneRunnable);
			break;
		case FOOTER_VISIBLE:
			handler.post(footerVisibleRunnable);
			break;
		case APPS_VISIBLE:
			handler.post(appsVisibleRunnable);
			break;
		}
	}

	private void setBottomBarState(BottomBarState state) {
		this.bottomBarState = state;
		switch (state) {
		case GONE:
			showFooter(false);
			showAppPicker(false);
			break;
		case FOOTER_VISIBLE:
			showFooter(true);
			showAppPicker(false);
			break;
		case APPS_VISIBLE:
			showFooter(false);
			showAppPicker(true);
			break;
		}
	}

	private void showFooter(boolean show) {
		LinearLayout layout = (LinearLayout) findViewById(R.id.toolbar);
		if (layout != null)
			layout.setVisibility( (show && footerButtonSize != 0) ? View.VISIBLE : View.GONE);
	}

	private void showAppPicker(boolean show) {
		AppPicker layout = (AppPicker) findViewById(R.id.app_picker);
		if (layout != null)
			
			//アニメーションをセット
//			if (layout.getVisibility() == View.VISIBLE && !show) {
//				layout.setAnimation(AnimationUtils.loadAnimation( this, R.anim.fadeout));//GONEのときに、fadeoutすると一瞬表示されてしまうため
//			} else 
				
			if (layout.getVisibility() == View.GONE && show) {
				layout.setAnimation(AnimationUtils.loadAnimation( this, R.anim.menu_rightin));
			}
			
			layout.setVisibility(show ? View.VISIBLE : View.GONE);
	}
	
	private void populateApps() {
		
		List<ColoplApp> apps = getAppConfig().getApps();
		if (apps != null) {
			AppPicker appPicker = (AppPicker) findViewById(R.id.app_picker);
			LinearLayout root = (LinearLayout) findViewById(R.id.panel_root);
			appPicker.populateApps(this, root, this, apps, webView.getUrl());
		}
	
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

	private void switchState(AppState state) {
		reloadButton.setEnabled(true);
		stopButton.setEnabled(true);
		switch (state) {
		case LOADING:
			footerButtonSize = 0;
			if (menuGridView.getIsShow()) {
				menuGridView.hide();
			}
			webView.addJavascriptInterface(javascriptInterface, "android");
			webView.setVisibility(View.VISIBLE);
			reloadButton.setVisibility(View.GONE);
			stopButton.setVisibility(View.VISIBLE);
			backButton.setEnabled(false);
			forwardButton.setEnabled(false);
			menuButton.setEnabled(false);
			titleView.setEnabled(false);
			break;
		case ERROR:
			titleView.setText(R.string.loading_error);
			setBottomBarStateRunnable(BottomBarState.GONE);
			showFooter(false);
			// fall throw
		case LOADED:
			if ( webViewMask.getVisibility() == View.VISIBLE) {
				webViewMask.setAnimation(AnimationUtils.loadAnimation(this, R.anim.fadeout));
				webViewMask.setVisibility(View.GONE);
			}
			webView.setVerticalScrollBarEnabled(true);
			webView.setHorizontalScrollBarEnabled(true);
			reloadButton.setVisibility(View.VISIBLE);
			stopButton.setVisibility(View.GONE);
			backButton.setEnabled(webView.canGoBack());
			forwardButton.setEnabled(webView.canGoForward());
			if (state == AppState.LOADED) {
				//titleView.setEnabled(getConfig().getSession().getSid() != null);
				webView.loadUrl("javascript:android.getFooterMenuData(footermenu.getData())");
			}
			break;
		case MENU_VISIBLE:
			backButton.setEnabled(false);
			reloadButton.setEnabled(false);
			forwardButton.setEnabled(false);
			stopButton.setEnabled(false);
			webView.scrollTo(0, 0);
			webView.setVerticalScrollBarEnabled(false);
			webView.setHorizontalScrollBarEnabled(false);
			break;
		}
		this.state = state;
	}

	private List<Location> getLocations() {
		return ((ColoplApplication) getApplication()).getLocations();
	}
	
	private void clearTitleView() {
		titleView.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
		titleView.setText(getString(R.string.notification_empty));
		titleView.setTextColor(Color.LTGRAY);
	}
	
	private void startLocationMeasurement() {
		boolean started = ((ColoplApplication) getApplication()).startLocationMeasurement();
		if (!started) {
			String[] wording = getConfig().getLocationSettingWording();
			new AlertDialog.Builder(StartActivity.this)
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
	
	//中身なしのdialogを表示させ、読込中のメッセージを変更する。（位置情報送信中は、ユーザーにボタン操作させたくないため）
   	private void showLoadingPanel(int  messageId, boolean cancelable) {
	    dialog = new Dialog(this, R.style.Dialog);
	    dialog.setCancelable(cancelable);
	    dogProgressMessage.setText(getString(messageId));
	    loadingPanel.setVisibility(View.VISIBLE);
	    loadingPanel.setAnimation(fadeinAnimation);//set animation
		dogProgressAnimation.start();
		dialog.show();
	}

   	private void dismissLoadingPanel() {
   		handler.post(new Runnable() {
			@Override
			public void run() {
				loadingPanel.setVisibility(View.GONE);
				if (dialog != null && dialog.isShowing()) {
					dialog.dismiss();
				}
			}
		});
   	}
   	
	private class RunnableToShowSPModeDialog implements Runnable, DialogInterface.OnClickListener{
		private String authorizeUrl;
		private CheckBox notShowAgain;
		public RunnableToShowSPModeDialog(String url){
			authorizeUrl = url;
		}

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
