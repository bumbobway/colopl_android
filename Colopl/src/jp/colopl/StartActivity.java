package jp.colopl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import jp.HAKARU.android.AdManager;
import jp.HAKARU.android.LtvManager;
import jp.colopl.config.Config;
import jp.colopl.dialog.ColoplDialog;
import jp.colopl.dialog.FelicaDialog;
import jp.colopl.dialog.ImagePickerDialogBuilder;
import jp.colopl.dialog.ImagePickerDialogCallback;
import jp.colopl.dialog.NetworkErrorDialog;
import jp.colopl.dialog.PhotoSubmitPickerDialogBuilder;
import jp.colopl.image.PhotoCropAsyncTask;
import jp.colopl.image.PhotoCropAsyncTaskDelegate;
import jp.colopl.image.PhotoUploadAsyncTask;
import jp.colopl.image.PhotoUploadAsyncTaskDelegate;
import jp.colopl.image.exception.ImageReadException;
import jp.colopl.inappbilling.BillingService;
import jp.colopl.inappbilling.BillingService.RequestPurchase;
import jp.colopl.inappbilling.BillingService.RestoreTransactions;
import jp.colopl.inappbilling.Consts;
import jp.colopl.inappbilling.Consts.PurchaseState;
import jp.colopl.inappbilling.Consts.ResponseCode;
import jp.colopl.inappbilling.PurchaseObserver;
import jp.colopl.inappbilling.ResponseHandler;
import jp.colopl.libs.ShortCutIcon;
import jp.colopl.libs.felica.FelicaCallback;
import jp.colopl.libs.felica.FelicaLib;
import jp.colopl.libs.felica.MobileFelicaClient;
import jp.colopl.libs.webkit.ColoplWebChromeClient;
import jp.colopl.network.HttpPostAsyncTask;
import jp.colopl.network.HttpRequestListener;
import jp.colopl.network.PostLocationAsyncTask;
import jp.colopl.network.PostLocationAsyncTaskDelegate;
import jp.colopl.notification.NotificationListActivity;
import jp.colopl.notification.NotificationService;
import jp.colopl.util.CacheUtil;
import jp.colopl.util.Crypto;
import jp.colopl.util.DialogUtil;
import jp.colopl.util.HTTP;
import jp.colopl.util.ImageUtil;
import jp.colopl.util.LocationUtil;
import jp.colopl.util.StringUtil;
import jp.colopl.view.AppPicker;
import jp.colopl.view.DetectableKeyboardEventLayout;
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
import android.content.DialogInterface.OnClickListener;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Picture;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.ContextMenu;
import android.view.ContextMenu.ContextMenuInfo;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.webkit.WebHistoryItem;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.github.droidfu.cachefu.CacheHelper;
import com.github.droidfu.cachefu.ImageCache;
import com.github.droidfu.concurrent.BetterAsyncTask;
import com.github.droidfu.imageloader.ImageLoader;
import com.google.android.c2dm.C2DMessaging;

/**
 * webViewでコロプラを表示するメインActivity
 */
public class StartActivity extends ColoplActivity implements
		View.OnClickListener, ImagePickerDialogCallback, 
		PhotoCropAsyncTaskDelegate, PhotoUploadAsyncTaskDelegate, PostLocationAsyncTaskDelegate, 
		FelicaCallback, MenuGridView.OnItemClickListener, 
		DetectableKeyboardEventLayout.KeyboardListener {	

	private static final String TAG = "StartActivity";

	/* onSaveInstance で Bundle に保存する時のキー */
	private static final String KEY_SAVE_PHOTO_SUBMIT_MAIL_ADDRESS = "key_save_photo_submit";

	private WebView webView;
	private ImageButton backButton;
	private ImageButton reloadButton;
	private ImageButton forwardButton;
	private ImageButton stopButton;
	private ImageButton menuButton;
	private ImageButton checkinButton;
	private TextView titleView;
	private View notificationBar;
	private Button notificationButton;
	private TextView notificationText;
	private AlertDialog imagePickerDialog;
	private AlertDialog photoSubmitDialog;
	
	//宇宙犬の読込中パネル用
	private LoadingPanel loadingPanel;
		
	//現在表示しているページのメニュー情報を取得するURLを格納する
	private String urlOfMenuAtLast;
	
	private MenuGridAdapter menuGridAdapter;
	private MenuGridView menuGridView;
	
	//アプリ一覧表示用のフレームレイアウト
	private AppPicker appPicker;
	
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
	private final long MIN_INTERVAL_FOR_CLEAR_WEBVIEW_CACHE = 3 * 60 * 1000; // 3 分に1回 WebView キャッシュをクリアする
	private long lastClearTimeMillisClearWebViewCache = 0L; // 最後に webview のキャッシュをクリアした時間
	private FelicaLib felicaLibPush;    // push で友達招待用の felicaLib
	private FelicaLib felicaLibKazasu; // かざすフォルダ情報を読む時の felicaLib
	private PhotoCropAsyncTask photoCropAsyncTask;
	private PhotoUploadAsyncTask photoUploadAsyncTask;
	private PostLocationAsyncTask postLocationAsyncTask;

	private String mailToPhotoSubmit;
	private boolean shouldShowFirstLaunchDialog = false;
	
	private BillingService billingService;
	private ColoplPurchaseObserver purchaseObserver;

	private long lastUpdateAuthenticationCookies = 0L;
	private static final long LAST_UPDATE_AUTH_COOKIES_MAX_INTERVAL = 5 * 60 * 1000;
	private AdManager mAd;
	
	public enum AppState {
		LOADING, LOADED, MENU_VISIBLE, ERROR
	}
	
	public enum BottomBarState {
		GONE,
		FOOTER_VISIBLE,
		APPS_VISIBLE
	}
	
	private class ColoplPurchaseObserver extends PurchaseObserver {
        public ColoplPurchaseObserver(Handler handler) {
            super(StartActivity.this, handler);
        }

        @Override
        public void onBillingSupported(boolean supported) {
            if (Consts.DEBUG) {
                Log.i(TAG, "supported: " + supported);
            }
            if (!supported) {
            	new AlertDialog.Builder(StartActivity.this)
        		.setTitle(R.string.payment_unsupport_billing_title)
        		.setMessage(R.string.payment_unsupport_billing_message)
        		.setPositiveButton(R.string.ok, null).create().show();
            }
        }

        @Override
        public void onPurchaseStateChange(PurchaseState purchaseState, final String orderId, String itemId,
                int quantity, long purchaseTime, String developerPayload) {
            if (Consts.DEBUG) {
                Log.i(TAG, "onPurchaseStateChange() itemId: " + itemId + " " + purchaseState);
            }
            if (purchaseState == PurchaseState.PURCHASED) {
            	webView.loadUrl(getConfig().getUrlOfInAppBillingSuccess());
            } else if (purchaseState == PurchaseState.PURCHASED_PARTIAL) {
            	//エラーメッセージ
            	new AlertDialog.Builder(StartActivity.this)
    			.setIcon(R.drawable.error_kuma)
    			.setTitle(R.string.payment_failure_title)
    			.setMessage(R.string.payment_failure_message)
    			.setPositiveButton(R.string.ok, new OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						ConnectivityManager cm = (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
						NetworkInfo ni = cm.getActiveNetworkInfo();
						String platformId = getAppConfig().getPlatformId();
						String message = String.format("%s\n製品名: %s\nモデル名: %s\nversion: %s\nappver: %s(%d)\ngps: %d, nw: %d\ncnType: %d\nパスポート番号: %s\n注文番号: %s",
										"コロコインの両替に失敗しました。",
										Build.PRODUCT,
										Build.MODEL,
										Build.VERSION.RELEASE,
										getConfig().getVersionName(),
										getConfig().getVersionCode(),
										(getApplicationContext().isGPSLocationEnabled() ? 1 : 0),
										(getApplicationContext().isNetworkLocationEnabled() ? 1 : 0),
										ni.getType(),
										platformId != null ? "P" + platformId : "",
										orderId);
						// メール送信
						String mailto = getText(R.string.payment_mailto).toString();
						Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mailto));
						intent.putExtra(Intent.EXTRA_SUBJECT, "[android]コロコインに関するお問い合わせ"); 
						intent.putExtra(Intent.EXTRA_TEXT, message);
						startActivity(intent);
					}
				})
    			.show();
            } 
        }

        @Override
        public void onRequestPurchaseResponse(RequestPurchase request,
                ResponseCode responseCode) {
            if (Consts.DEBUG) {
                Log.d(TAG, request.mProductId + ": " + responseCode);
            }
            if (responseCode == ResponseCode.RESULT_OK) {
                if (Consts.DEBUG) {
                    Log.i(TAG, "purchase was successfully sent to server");
                }
                
            } else if (responseCode == ResponseCode.RESULT_USER_CANCELED) {
                if (Consts.DEBUG) {
                    Log.i(TAG, "user canceled purchase");
                }
            } else {
                if (Consts.DEBUG) {
                    Log.i(TAG, "purchase failed");
                }
            }
        }

        @Override
        public void onRestoreTransactionsResponse(RestoreTransactions request,
                ResponseCode responseCode) {
            if (responseCode == ResponseCode.RESULT_OK) {
                if (Consts.DEBUG) {
                    Log.d(TAG, "completed RestoreTransactions request");
                }
            } else {
                if (Consts.DEBUG) {
                    Log.d(TAG, "RestoreTransactions error: " + responseCode);
                }
            }
        }
    }
	
	private BottomBarState bottomBarState;
	
	private BroadcastReceiver notificationReceiver;
	
	private BroadcastReceiver getNotificationReceiver(){
		return new BroadcastReceiver() {
			@Override
			public void onReceive(Context context, Intent intent) {	
				int count = intent.getIntExtra(NotificationService.EXTRA_NOTIFICATION_COUNT, 0);
				if (count == 0) {
					clearNotificationView();
					return;
				}
				int id = 0;
				if (count < 10) {
					id = getResources().getIdentifier("n" + count,  "drawable", getPackageName());
				} else {
					id = R.drawable.more;
				}
				Drawable d = getResources().getDrawable(id);
				notificationText.setCompoundDrawablesWithIntrinsicBounds(d, null, null, null);
				notificationText.setTextColor(Color.WHITE);
				notificationText.startAnimation(AnimationUtils.loadAnimation(StartActivity.this, R.anim.translate_down));
			}
		};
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
				String pt = getCookie(getConfig().getCookieDomain(),
						getConfig().getSession().getName());
				if (pt != null) {
					getConfig().getSession().setSid(pt);
					String registrationId = C2DMessaging.getRegistrationId(StartActivity.this);
					SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(StartActivity.this);
					boolean enableNotification = pref.getBoolean(getString(R.string.pref_key_notification), true);
					if (enableNotification) {
						if (registrationId.equals("") || !getConfig().getC2DMRegistrationId().equals(registrationId)) {
							C2DMessaging.register(StartActivity.this, Config.C2DM_SENDER_ID);
						}
					} else {
						if (!registrationId.equals("")) {
							C2DMessaging.unregister(StartActivity.this);
						}
					}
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

	private class JavascriptInterface implements MenuGridAdapter.MenuImageLoaderCallback {

		private static final int LOCATION_START_OK = 1;
		private static final int LOCATION_START_NG = 0;

		private boolean checkLocationKey(String key) {
			if (key == null) {
				return false;
			}
			boolean result = false;
			String pageUrl = webView.getUrl();
			String domain = "";
			try {
				URI uri = new URI(pageUrl);
				domain = uri.getHost();
			} catch (URISyntaxException e) {
				e.printStackTrace();
				return false;
			}
			String locationKey = getConfig().getLocationCheckKey();
			String md5Key = null;
			try {
				md5Key = Crypto.encryptMD5(locationKey + "." + domain);
			} catch (Exception e) {
				e.printStackTrace();
			}
			if (md5Key != null && md5Key.equals(key)) {
				result = true;
			}
			return result;
		}

		@SuppressWarnings("unused")
		public int startLocationCheck(String key) {
			if (!checkLocationKey(key)) {
				return LOCATION_START_NG;
			}
			int result = startLocationMeasurementCheck(false);
			if (result >= ColoplApplication.LOCATION_MEASUREMENT_OK) {
				return LOCATION_START_OK;
			} else {
				return LOCATION_START_NG;
			}
		}

		@SuppressWarnings("unused")
		public void stopLocationCheck(String key) {
			if (!checkLocationKey(key)) {
				return;
			}
			stopLocationMeasurement();
		}

		@SuppressWarnings("unused")
		public String getLocation(String key) {
			if (!checkLocationKey(key)) {
				return null;
			}
			Location location = ((ColoplApplication)getApplication()).getLatestLocation();
			String result = null;
			if (location != null) {
				try {
					JSONObject json = new JSONObject();
					json.put("latitude", location.getLatitude());
					json.put("longitude", location.getLongitude());
					json.put("time", location.getTime());
					result = json.toString();
				} catch (JSONException e) {
					e.printStackTrace();
				}
			}
			return result;
		}

		
		@SuppressWarnings("unused")
		public void inappbillingAgree(final String commodityCode) {
			if (billingService.checkBillingSupported()) {
				//billingService.requestPurchase("android.test.purchased", null);
				final String itemId = "jp.colopl." + commodityCode.toLowerCase();
				final String payload = String.valueOf(System.currentTimeMillis());
				List<NameValuePair> postData = new ArrayList<NameValuePair>(3);
				postData.add(new BasicNameValuePair("mainToken",getConfig().getSession().getSid()));
				postData.add(new BasicNameValuePair("payload", payload));
				postData.add(new BasicNameValuePair("itemId", itemId));
				HttpPostAsyncTask task = new HttpPostAsyncTask(StartActivity.this, getConfig().getUrlOfInAppBillingRequest(), postData);
				task.setListener(new HttpRequestListener() {
					@Override
					public void onReceiveResponse(HttpPostAsyncTask request, String response) {
						int statusCode = 0;
						try {
							JSONObject json = new JSONObject(response);
							statusCode = json.getInt("code");
						} catch (JSONException e) {
							new AlertDialog.Builder(StartActivity.this)
			        		.setTitle(R.string.payment_server_error_title)
			        		.setMessage(R.string.payment_server_error_message)
			        		.setPositiveButton(R.string.ok, null).create().show();
						}
						if (statusCode == 100) {
							billingService.requestPurchase(itemId, payload);
						} else {
							new AlertDialog.Builder(StartActivity.this)
			        		.setTitle(R.string.payment_server_error_title)
			        		.setMessage(R.string.payment_server_error_message)
			        		.setPositiveButton(R.string.ok, null).create().show();
						}
					}
					@Override
					public void onReceiveError(HttpPostAsyncTask request, Exception e) {
						new AlertDialog.Builder(StartActivity.this)
		        		.setTitle(R.string.network_error)
		        		.setMessage(R.string.network_error_occurred)
		        		.setPositiveButton(R.string.ok, null).create().show();
					}
				});
				task.execute();
			}
		}
		
		@SuppressWarnings("unused")
		public void reloadErrorPage() {
			if (((ColoplApplication)getApplication()).networkIsConnected()) {
				String url = (String)webView.getTag();
				webView.loadUrl(url);
			} else {
				handler.post(new Runnable() {
	                @Override
	                public void run() {
	                	AlertDialog alertDialog = new AlertDialog.Builder(StartActivity.this)
	        			.setIcon(R.drawable.error_kuma)
	        			.setTitle(R.string.network_error)
	        			.setMessage(R.string.network_error_occurred)
	        			.setCancelable(true)
	        			.setPositiveButton(R.string.ok, null )
	        			.show();
	                }
	            });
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
			Log.e("devicePixcelRatio",Float.toString(getConfig().getDevicePixcelRatio()));
		}
		
		@SuppressWarnings("unused")
		public void createAppMenu(String url) {
			if(url == null || url.equals("") ){
				return;
			}
			url = url.replaceAll("\n", "");
						
			setMenuButtonEnabled(!url.equals(""));
			
			if (!url.equals(urlOfMenuAtLast)) {
				
				//ratioパラメーターを追加
				String ratioParameter = "?ratio=" + Float.toString(getConfig().getDevicePixcelRatio());
				String menuSettingsUrl = url + ratioParameter;
				
				String cacheKey = CacheHelper.getFileNameFromUrl(menuSettingsUrl);
				String response = CacheUtil.get(cacheKey);
				boolean shouldSaveJson = false;
				if (response == null) {
					response = HTTP.get(menuSettingsUrl, HTTP.createCookies(getConfig()));
					shouldSaveJson = true;
				}
				
				if (response == null) {
					shouldSaveJson = false;
				}
				else {
					//json解析
					try {
						JSONObject json = new JSONObject(response);
						JSONObject statusJson = json.getJSONObject("status");
						//jsonが正常でない場合はメニューをdisableに
						if (statusJson.getInt("code") != 100) {
							setMenuButtonEnabled(false);
							return;
						}
							
						//画像のURL
						final String imageUrl = json.getString("imageUrl");
						final JSONArray menuesJsonArray = json.getJSONArray("menues");
						
						handler.post(new Runnable() {
							@Override
							public void run() {
								if (menuGridAdapter == null) {
									menuGridAdapter = new MenuGridAdapter(StartActivity.this);
								}
								menuGridAdapter.clear();
								menuGridAdapter.setImageUrl(imageUrl, JavascriptInterface.this);
								for (int i = 0; i < menuesJsonArray.length(); i++) {
									try {
										JSONObject o = (JSONObject)menuesJsonArray.get(i);
										menuGridAdapter.add(o);
									} catch (JSONException e) {
										e.printStackTrace();
									}
								}
								menuGridView.setAdapter(menuGridAdapter);
							}
						});
						urlOfMenuAtLast = url;
					} catch (JSONException e) {
						e.printStackTrace();
						return;
					}
				}

				if( shouldSaveJson ){
					CacheUtil.save(cacheKey, response);
				}
			}
		}
				
		@SuppressWarnings("unused")
		public void enableFooterMenuButton(String defined) {
			final boolean existsFooterMenu = Boolean.valueOf(defined);
			// Menu Button
			if (menuButton == null) {
				return;
			}
			handler.post(new Runnable() {
				@Override
				public void run() {
					setBottomBarState(existsFooterMenu ? BottomBarState.FOOTER_VISIBLE : BottomBarState.GONE);
				}
			});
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
					int displayHeight = (int) getResources().getDimension(R.dimen.toolbar_height);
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
							// special case: if image times out, then remove the
							// button and start again
/*
							Bitmap bmp = ImageLoader.getImageCache().getBitmap(iconUrl);
							if (button != null && bmp == null) {
								layout.removeView(button);
								button = null;
							}
*/
							if (button == null) {
								button = new FooterButtonContainer( StartActivity.this, title, iconUrl, targetUrl);
								button.setLayoutParams(new FrameLayout.LayoutParams(width, displayHeight));
								button.setOnFooterButtonClickListener(StartActivity.this);
								layout.addView(button, i);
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

		@SuppressWarnings("unused")
		public void showLoadingPanel() {
			if( loadingPanel.isShown() ){
				return;
			}
			handler.post(new Runnable(){
				@Override
				public void run() {
					if( loadingPanel.showLoadingPanel(R.string.loading) ){
						setAuthenticationCookies(false);
					}
				}
			});
		}

		@SuppressWarnings("unused")
		public void dismissLoadingPanel() {
			if( ! loadingPanel.isShown() ){
				return;
			}
			handler.post(new Runnable(){
				@Override
				public void run() {
					loadingPanel.dismissLoadingPanel();
				}
			});
		}

		@Override
		public void loadedMenuImage() {
			handler.post(new Runnable(){
				@Override
				public void run() {
					menuGridAdapter.notifyDataSetChanged();
				}			
			});
		}
		
		@SuppressWarnings("unused")
		public void openWithBrowser(String url){
			if( url != null && url.length() != 0 ){
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
			}
		}

		@SuppressWarnings("unused")
		public String getRandomToken() {
			// この関数があれば新しいアプリであると認定する
			// （古い apk のバージョンをバイナリエディタで変更してもこの関数が無かったら古い apk だと分かる）
			// 返り値に意味は無い。チェックサムでもなんでもない単なるランダムな文字列。
			return UUID.randomUUID().toString();
		}
		
	}
	
	private void setMenuButtonEnabled(final Boolean enabled) {
		handler.post(new Runnable() {
			@Override
			public void run() {
				menuButton.setEnabled(enabled);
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

	private void clickHandlerWhenLocationRegisterUrl(String checkinUrl){
		if( getConfig().isAutoRegisterSettingON() && ((ColoplApplication)getApplication()).getNowAccuracy() <= LocationUtil.THRESHOLD_ACCURACY_TO_STOP ){
//		if( getConfig().isAutoRegisterSettingON() 
//				&& ((ColoplApplication)getApplication()).hasSuitableLocationForAutoRegister() ){
			sendLocations(checkinUrl, true);
		}
		else {
			startActivityForLocationConfirm(checkinUrl);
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
			loadingPanel.showLoadingPanel(R.string.loading);
		}

		@Override
		public boolean shouldOverrideUrlLoading(WebView wv, String url) {
//			Log.e(TAG, "shouldOverrideUrlLoading: url = " + url);

			if( url.startsWith("http://www.jalan.net") ){
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
				startActivity(intent);
				return true;
			}

			if ( url.startsWith("http") && !StringUtil.isSameHost(wv.getUrl(), url) ) {
				setBottomBarState(BottomBarState.GONE);
			}
			setAuthenticationCookies();
			if ( getApplicationContext().isUpdateRequired() ) {
				if( ! StringUtil.isMarketUrl(url) ){ // アップデートを誘導するために、マーケットへの遷移は有効にしておく
					loadUpdatePage(wv);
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
				String checkinUrl = getConfig().getUrlOfSingleCheckInPost()
						+ url.replace(getConfig().getUrlOfSingleCheckInLink(), "");
				clickHandlerWhenLocationRegisterUrl(checkinUrl);
				return true;
			}
			if (url.startsWith(getConfig().getUrlOfMulticastCheckInLink())) {
				// まとめて位置登録のwebリンクを押下した場合
				String checkinUrl = getConfig().getUrlOfMulticastCheckInPost()
						+ url.replace(getConfig().getUrlOfMulticastCheckInLink(), "");
				clickHandlerWhenLocationRegisterUrl(checkinUrl);
				return true;
			}
			if (url.startsWith(getConfig().getUrlOfProfileCameraButton())) {
				showImagePickerDialog();
				return true;
			}
			// httpとhttps,javascript
			if ((url.startsWith("http") && !url.contains("youtube.com")) || url.startsWith("javascript:")) {
				return false;
			}
	
			boolean result = StartActivity.this.onClickOtherSchemeLink(webView, url);
			return result;
		}		
		
		@Override
		public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
			super.doUpdateVisitedHistory(view, url, isReload);
			loadingPanel.dismissLoadingPanel();//ページをレンダリングし始めたら宇宙犬のプログレスをストップ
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
			view.loadUrl("javascript:android.createAppMenu(document.getElementById('spMenuUrl') ? document.getElementById('spMenuUrl').innerText : '' )");
			switchState(AppState.LOADED);
			
			view.loadUrl("javascript:android.enableFooterMenuButton(typeof footermenu == 'object' && typeof footermenu.getData == 'function')");
			loadingPanel.dismissLoadingPanel();//戻る、進むボタンの場合、ここで宇宙犬のプログレスバをストップする
			
			if (url.equals("file:///android_asset/")) {
				forwardButton.setEnabled(false);
				reloadButton.setEnabled(false);
				backButton.setEnabled(false);
			}
			
//			clearWebViewCacheIfTimePassed();

		}
		
		@Override
		public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
			super.onReceivedError(view, errorCode, description, failingUrl);
			if (errorCode == -2 || errorCode == -6 || errorCode == -8) {
				switchState(AppState.ERROR);
				view.setTag(failingUrl);
				view.loadDataWithBaseURL("file:///android_asset/", getErrorPageHtml(view, errorCode, failingUrl), "text/html", "utf-8", failingUrl);
			} else {
				Log.e(TAG, "ErrorCode:" + errorCode + " Description:" + description + " URL:" + failingUrl);
			}
		}
		
		private String getErrorPageHtml(WebView view, int errorCode, String failingUrl) {
			AssetManager as = getResources().getAssets();
			BufferedReader br = null;  
	        StringBuilder sb = new StringBuilder(); 
	        InputStream is = null;
	        try {
				is = as.open("error.html");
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
				if( is != null) {
					try { is.close(); } catch (IOException e) {}
				}
			}
			WebHistoryItem historyItem = view.copyBackForwardList().getItemAtIndex(0);
			String backUrl = historyItem != null ? historyItem.getUrl() : null;
			String str = sb.toString();
			if( backUrl != null && ! backUrl.equals(failingUrl)){
				str = str.replaceAll("%DISPLAY%", "inline");
				str = str.replaceAll("%BACKURL%", backUrl);
			}
			else{
				str = str.replaceAll("%DISPLAY%", "none");
			}
			str = str.replaceAll("%ERRORURL%", failingUrl);
			str = str.replaceAll("%MYPASSPORTURL%", getConfig().getUrlOfPlTop());
			String hintText = getApplicationContext().isMobileConnectivity()
								? getString(R.string.error_asset_hinttext_3g)
								: getString(R.string.error_asset_hinttext_wifi);
			str = str.replaceAll("%HINTTEXT%", hintText);

			return str;
		}
	}
	
	public boolean onClickOtherSchemeLink(WebView wv, String url){
		if (url.startsWith("tel:")) {
			// 電話番号
			Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse(url));
			startActivity(intent);
			return true;
		} else if (url.startsWith("mailto:") && url.matches(getConfig().getMailToPhotoSubmit())) {
			mailToPhotoSubmit = url;
			showPhotoSubmitDialog();
			return true;
		} else {
			// mailto:とかmarket:その他インテント
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
			startActivity(intent);
			return true;
		}
	}

		// url が pl のトップ(ドーム一覧) の場合、かざすフォルダIDのパラメータを付与した URL を返す。
		// かざすフォルダのID がない場合は null を返す
		private String getFelicaNewComerUrl(String url){
			String path = null;
			List<NameValuePair> params = null;
			String plStartUrl = getConfig().getUrlOfStart();
			String plStartPath = getConfig().getPathOfPlStart();
			try {
				URI uri = new URI(url);
				path = uri.getPath();
				params = null;
				params = URLEncodedUtils.parse( uri, "UTF-8");
			} catch (URISyntaxException e) {
				// TODO Auto-generated catch block
				Log.e(TAG, "failed to new URI object. url = " + url + ", Exception = " + e.toString());
				return null;
			} catch ( IllegalArgumentException e ){
				Log.i(TAG, "failed to parse. url = " + url);
				return null;
			}
			if( path != null && plStartPath != null && path.equals(plStartPath) ){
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
					// felica チップから ID を読み取る 
					String encryptedFelicaKazasuID = getApplicationContext().getEncryptedFelicaKazasuID();
					if( encryptedFelicaKazasuID != null ){ // encryptedFelicaKazasuID が正しく値が取れたときのみパラメータを付与する。
						// encryptedFelicaKazasuID が null の時は felica 非対応、felica read エラー、かざすフォルダのエリア情報がない場合、など。
						newNvpList.add(new BasicNameValuePair("c", getConfig().getFelicaAllianceCode() ));
						newNvpList.add(new BasicNameValuePair("a", encryptedFelicaKazasuID));
						String newQueryString = URLEncodedUtils.format(newNvpList, "UTF-8");
						String newUrl = plStartUrl + "?" + newQueryString;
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

	/*
	 * webViewでページを読み込むときに、横スライドのアニメーションをつける
	 */
	public void loadWithSlideAnimation(String url) {
		appPicker.setAnimation(AnimationUtils.loadAnimation(this, R.anim.menu_rightout));
		setBottomBarStateRunnable(BottomBarState.FOOTER_VISIBLE);
		menuGridView.hide();
		loadUrlWithCheckRequiredVersion(webView, url);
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
	
	private void clearWebViewCacheIfTimePassed(){
		long now = System.currentTimeMillis();
		if( now - lastClearTimeMillisClearWebViewCache > MIN_INTERVAL_FOR_CLEAR_WEBVIEW_CACHE ){
			webView.clearCache(true);
			lastClearTimeMillisClearWebViewCache = now;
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
		cancelPostLocationAsyncTask();
	}

	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		startActivityForResult(new Intent(this, SplashActivity.class), ColoplApplication.REQUEST_SHOW_LOADING_SCREEN);
		setContentView(R.layout.webview);
		
		DetectableKeyboardEventLayout rootView = (DetectableKeyboardEventLayout)findViewById(R.id.panel_root);
		rootView.setKeyboardListener(this);
		
		bottomBarState = BottomBarState.GONE;
		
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

		//宇宙犬の読込中パネル
		loadingPanel = (LoadingPanel) findViewById(R.id.loadingPanel);
		
		//AppPicker
		appPicker = (AppPicker) findViewById(R.id.app_picker);
		
		//menu用
		menuGridView = (MenuGridView) findViewById(R.id.menu_grid_view); 
		menuGridView.setOnItemClickListener(this);
		
		// Location Register
		checkinButton = (ImageButton) findViewById(R.id.button_checkin);
		checkinButton.setOnClickListener(this);

		titleView = (TextView) findViewById(R.id.text_title);
		
		notificationText = (TextView)findViewById(R.id.text_notification);
		notificationBar = findViewById(R.id.notificationbar);
		notificationButton = (Button)findViewById(R.id.button_notification);
		notificationButton.setOnClickListener(this);
		
		webView = (WebView) findViewById(R.id.webview);

		if( mAd == null ){
			mAd = new AdManager(this);
		}
		LtvManager ltv = new LtvManager(mAd);
		ltv.setLtvCookie();

		webView.clearCache(true);
		webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
		webView.getSettings().setDefaultFontSize(20);
		webView.getSettings().setPluginsEnabled(true);
		webView.getSettings().setJavaScriptEnabled(true);
//		setWebViewAppCacheMaxSize(webView);
		webView.setWebViewClient(new ColoplWebViewClient());
		webView.setOnTouchListener(new View.OnTouchListener() {
			public boolean onTouch(View v, MotionEvent event) {
				return (isAppPickerVisible() && event.getAction() == MotionEvent.ACTION_MOVE);
				/*
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					webView.getSettings().setBuiltInZoomControls(true);
				}
				return false ;
				*/
			}
		});
		// Android 2.3 以降のみテキストのコピーに対応
		if(Build.VERSION.SDK_INT >= 9) {
			webView.setOnLongClickListener(new View.OnLongClickListener() {
				@Override
				public boolean onLongClick(View v) {
					KeyEvent shiftPressEvent = new KeyEvent(0,0,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_SHIFT_LEFT,0,0);
			        shiftPressEvent.dispatch(webView);
					return false;
				}
			});
		}
		
		//WebSettings wb = webView.getSettings();
		//wb.setRenderPriority(WebSettings.RenderPriority.HIGH);

		// この設定がないとJavascriptのAlertやConfirmが表示できない
		webView.setWebChromeClient(new ColoplWebChromeClient(this));
		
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
		
		purchaseObserver = new ColoplPurchaseObserver(handler);
        billingService = new BillingService();
        billingService.setContext(this);
        
        ResponseHandler.register(purchaseObserver);
	}

	private void setWebViewAppCacheMaxSize(WebView wv) {
		if(Build.VERSION.SDK_INT < 7) {
			return;
		}
		
		WebSettings ws = wv.getSettings();
		Method method = null;
		try {
			method = ws.getClass().getMethod("setAppCacheMaxSize", new Class[]{ long.class });
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (NoSuchMethodException e) {
			e.printStackTrace();
		}

		if( method == null ){
			return;
		}
		try {
			method.invoke(ws, new Object[]{ new Long(5*1024*1024) });
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		} catch (InvocationTargetException e) {
			e.printStackTrace();
		}
	}

	private void startNotificationService() {
		IntentFilter filter = new IntentFilter(NotificationService.ACTION_CHANGED_NOTIFICATION);
		if( notificationReceiver == null ){
			notificationReceiver = getNotificationReceiver();
		}
		registerReceiver(notificationReceiver, filter);
		if( !ColoplApplication.isAvailableC2DM() ) {
			startService(new Intent(this, NotificationService.class));
		}
	}

	private void stopNotificationService() {
		try{
			unregisterReceiver(notificationReceiver);
		} catch (IllegalArgumentException e ){
			Log.e(TAG, "stopNotificationService catch exception.");
			e.printStackTrace();
		}
		if( !ColoplApplication.isAvailableC2DM() ) {
			stopService(new Intent(this, NotificationService.class));
		}
	}
	
	/*
	 * Menuアイコンが押されたときのクリックリスナー
	 */
	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		String url = ((MenuGridAdapter.MenuItemHolder) view.getTag()).getTargetUrl();
		loadWithSlideAnimation(url);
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
		} else if (intent.getData() != null && intent.getData().getScheme().equals("colopl")) {
			onNewColoplSchemeIntent(intent);
		}
	}

	private void onNewColoplSchemeIntent(Intent intent) {
		Uri data = intent.getData();
		String path = data.getPath();
		String host = data.getHost();
		if( path.equals("/notification") && host.equals("colopl.jp") ){ // お知らせの Intent は NotificationService から発行されるので、 host は常に colopl.jp
			startNotificationActivity();
		} else if ( host.endsWith("colopl.jp") ){
			loadUrlInLaunch();
		}
		
	}

	private void startNotificationActivity(){
		startActivityForResult(new Intent(this, NotificationListActivity.class), ColoplApplication.REQUEST_SHOW_NOTIFICATION);
		NotificationManager manager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
		manager.cancel(R.string.app_name);
	}
	
	@Override
	protected void onStart() {
		super.onStart();
		ResponseHandler.register(purchaseObserver);
		if( shouldShowFirstLaunchDialog ) {
			int versionCode = getConfig().getVersionCode();
			if( versionCode == 52 && getConfig().isFirstLaunchOfThisVersion()
					|| versionCode != 52 && getConfig().isUpdatedAndFirstLaunchOfThisVersion() ){
				shouldShowFirstLaunchDialog = false;
				handler.post(new RunnableToShowInformIconChangeDialog());
				if( versionCode == 52 ){ // 49, 52(au) は「コロプラ＋」を「コロプラ」に変更した時のバージョン
					CacheUtil.removeAllMenuCache();
					new Thread(new Runnable() {
						@Override
						public void run() {
							ImageCache imageCache = ImageLoader.getImageCache();
							CacheUtil.removeAllWithStringPrefix(imageCache, "http");
						}
					}).start();
				}
			}
			else{
				getConfig().updateVersionCodeOfLastLaunch();
			}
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
		ResponseHandler.unregister(purchaseObserver);
		if( ! isToContinuingLocationFetch ){
			Log.e(TAG, "onStop: remove updates");
			stopLocationMeasurement();
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		billingService.unbind();
		webView.clearCache(true);
		handler.removeCallbacksAndMessages(null);
		if (getConfig().acceptNotification()) {
			stopNotificationService();
		}
		stopLocationMeasurement();
		cancelAsyncTasks();
		dismissDialogOnStartLocation();
		dialogOnStartLocation = null;
		webView.destroy();
		webView = null;
	}

	private void dismissDialogOnStartLocation(){
		if( dialogOnStartLocation != null && dialogOnStartLocation.isShowing() ){
			dialogOnStartLocation.dismiss();
		}
	}

	@Override
	public void onKeyboardShown() {
		showFooter(false);
		showAppPicker(false);
	}

	@Override
	public void onKeyboardHidden() {
		setBottomBarState(bottomBarState);
	}

	private void loadUrlInLaunch() {
		
		setAuthenticationCookies();

		String mainUrl = getConfig().getUrlOfStart() + "?" + getConfig().getReferrerAtInstalled();
		// url が "http://pl.colopl.jp/c/c/smartphone/mediate" かつ a, c, p パラメータがない場合は felica かざすフォルダの パラメータ付きの url へ移動する
		//  広告などを踏んでインストールした場合はすでに a, c, p のいずれかまたはすべてがすでに付いているのでその場合は urlWithFelicaParam は null が返る。 
		String urlWithFelicaParam = getFelicaNewComerUrl(mainUrl); 
		if( urlWithFelicaParam != null ){
			mainUrl = urlWithFelicaParam;
		}

		boolean isStartNotification = false;
		String mkey = null;
		if ( getApplicationContext().isUpdateRequired() ) {
			mainUrl = getConfig().getUrlOfUpgrade();
		} else if (Intent.ACTION_VIEW.equals(getIntent().getAction())) {
			Uri data = getIntent().getData();
			if( data != null ){
				String scheme = data.getScheme();
				String host = data.getHost();
				String path = data.getPath();
				if( ! scheme.equals("colopl") ){ // スキームが colopl:// でないとき(http のとき)
					mainUrl = data.toString();
					if( path.equals("/c/c/platformUsers/signup") ){
						mkey = data.getQueryParameter("mkey");
						String done = data.getQueryParameter("_done"); // _done パラメータがあればそのまま loadUrl させる
						if ( mkey != null && done == null ){
							if( host.startsWith("stg.pl.colopl.jp") ){
								mainUrl = "http://s.colo.pl/ad/signup_cstg.php?mkey=" + mkey;
								Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mainUrl));
								startActivity(intent);
								return;
							}
							else if( host.startsWith("pl.colopl.jp") ){
								mainUrl = "http://s.colo.pl/ad/signup.php?mkey=" + mkey;								
								Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mainUrl));
								startActivity(intent);
								return;
							}
						}
					}
				}
				else if( host.endsWith("colopl.jp") ){ // スキームが colopl のとき
					if( path.equals("/notification") ){
						isStartNotification = true;
					}
					else if( path.equals("/nomove") ){
						return;
					}
					else{
						// colopl:// スキームで入れ替えられるのは pl.colopl.jp ドメインだけ (stg 設定の時は stg.pl.colopl.jp だけ)
						if( (host.equals("stg.pl.colopl.jp") && Config.URL_SETTINGS.startsWith("http://stg.pl.colopl.jp") )
								|| (host.equals("pl.colopl.jp") && Config.URL_SETTINGS.startsWith("http://pl.colopl.jp") ) ){
							mainUrl = data.toString().replaceFirst("^colopl://", "http://");
						}
					}
				}
			}
		} else if (Intent.ACTION_MAIN.equals(getIntent().getAction())) {
			// ログインしていない時のメイン起動は
			String mainToken = getConfig().getSession().getSid();
			if( mainToken == null || mainToken.length() == 0 ){
				String queryString = "";
				if( urlWithFelicaParam != null ){
					Uri felicaUri = Uri.parse(urlWithFelicaParam);
					queryString = felicaUri.getQuery();
				}
				String urlOfStartForNotLogin = getConfig().getUrlOfStartForNotLogin();
				if (urlOfStartForNotLogin != null && !urlOfStartForNotLogin.equals("")) {
					mainUrl = urlOfStartForNotLogin + "?" + queryString;
					if( mAd == null ){
						mAd = new AdManager(this);
					}
					mAd.openConversionPage(mainUrl);
//					Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mainUrl));
//					startActivity(intent);
					return;
				}
			}
		}
//		Log.e(TAG, "loadUrlInLaunch = " + mainUrl);
		setBottomBarState(BottomBarState.GONE);
		if (getConfig().acceptNotification()) {
			startNotificationService();
		}
		if( Config.debuggable ){
			if( mainUrl.indexOf("://pl.colopl.jp/") != -1 ){
				showProductionWarningDialog();
			}
		}
		webView.loadUrl(mainUrl);
		if( isStartNotification ){
			startNotificationActivity();
		}
	}

	private void showProductionWarningDialog(){
		new AlertDialog.Builder(this)
			.setTitle(R.string.confirm)
			.setMessage(R.string.dialog_message_production_warning)
			.setPositiveButton(R.string.ok, null)
			.show();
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
			stopLocationMeasurement();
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
			loadUrlWithCheckRequiredVersion(webView, getConfig().getUrlOfMulticastCheckIn());
			break;
		case R.id.button_notification:
			Intent intent = new Intent(this, NotificationListActivity.class);
			startActivityForResult(intent, ColoplApplication.REQUEST_SHOW_NOTIFICATION);
			break;
		default:
			FooterButton b = (FooterButton) v;
			String targetUrl = b.getTargetUrl();
			if( targetUrl != null ){
				if (isAppPickerVisible()) {
					loadWithSlideAnimation(targetUrl);
				} else {
					if( targetUrl.startsWith("mailto:") ){
						onClickOtherSchemeLink(webView, targetUrl);
					}
					else {
						loadUrlWithCheckRequiredVersion(webView, targetUrl);
					}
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
	protected void onSaveInstanceState(Bundle outState) {  
		super.onSaveInstanceState(outState);  
		webView.saveState(outState);
		outState.putString(KEY_SAVE_PHOTO_SUBMIT_MAIL_ADDRESS, mailToPhotoSubmit);
	}  
	
	@Override
	protected void onRestoreInstanceState(Bundle savedInstanceState) {
		super.onRestoreInstanceState(savedInstanceState);
		webView.restoreState(savedInstanceState);
		mailToPhotoSubmit = savedInstanceState.getString(KEY_SAVE_PHOTO_SUBMIT_MAIL_ADDRESS);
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
			startActivityForResult(new Intent(this, ColoplPreferenceActivity.class), ColoplApplication.REQUEST_SHOW_PREFERENCE);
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
		if (imagePickerDialog == null) {
			imagePickerDialog = (new ImagePickerDialogBuilder(this, webView)).create(this);
		}
		if (!imagePickerDialog.isShowing()) {
			imagePickerDialog.show();
		}
	}

	private void dismissImagePickerDialog() {
		if (imagePickerDialog != null ){
			imagePickerDialog.dismiss();
		}
	}

	private void showPhotoSubmitDialog() {
		if (photoSubmitDialog == null) { 
			photoSubmitDialog = (new PhotoSubmitPickerDialogBuilder(StartActivity.this, webView)).create(StartActivity.this);
		}
		
		if (!photoSubmitDialog.isShowing()) {
			photoSubmitDialog.show();
		}
	}	
	
	private void dismissPhotoSubmitDialog() {
		if (photoSubmitDialog != null ){
			photoSubmitDialog.dismiss();
		}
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

	private synchronized void startActivityForLocationConfirm(String checkinUrl) {
/*
		if (sentData) return;
		sentData = true;
		if (progressDialog != null && progressDialog.isShowing()) {
			progressDialog.dismiss();
		}
*/
		// 位置情報の取得を継続する
		isToContinuingLocationFetch = true;
		// Location locForMap = LocationUtil.getMostAccurateLocation(getLocations());
		transitionActivityToLocationConfirm(null, checkinUrl);
	}

	private synchronized void sendLocations(String url, boolean isAutoRegistered) {
		// 位置情報のアップデート中止
		stopLocationMeasurement();
		showBlockingLoadingPanel(isAutoRegistered ? R.string.sending_location_auto : R.string.sending_loaction, true);
		startPostLocationAsyncTask(url, new HashMap<String, Location>(getLocations()));
	}
	
	@Override
	public void onPostLocation(String response) {
		final String postResponse = response;
		dismissBlockingLoadingPanel();

		if (postResponse == null) {
			// UIスレッドで実行
			handler.post(new Runnable() {
				@Override
				public void run() {
					if( StartActivity.this.isFinishing() ){
						return;
					}
					handler.post(new Runnable() {
						@Override
						public void run() {
							NetworkErrorDialog.create(StartActivity.this, 
									new DialogInterface.OnClickListener() {
												@Override
												public void onClick(DialogInterface dialog,	int whichButton) {
													sendLocations(postResponse, false);
												}
									}, 		
									new DialogInterface.OnClickListener() {
												@Override
												public void onClick(DialogInterface dialog, int whichButton) {}
									});
						}
					});
				}
			});
		} else if (postResponse.startsWith("http://")) {
			webView.loadUrl(postResponse);
		} else {
			// 位置情報取得失敗
			getColoplApplication().getAnalyticsUtil().trackPageView("/error/location/a/" + getConfig().getVersionName());
			webView.loadDataWithBaseURL(getConfig().getBaseUrl(), postResponse, "text/html", "UTF-8", null);
		}
	}
	
	private void loadUrlWithCheckRequiredVersion(WebView wv, String url){
		if( getApplicationContext().isUpdateRequired() ){
			loadUpdatePage(wv);
		} else {
			wv.loadUrl(url);
		}
	}

	private void loadUpdatePage(WebView wv){
		String updateUrl = getConfig().getUrlOfUpgrade();
		webView.loadUrl(updateUrl);
	}
	
	private void transitionActivityToLocationConfirm(Location locationForMap, String checkinUrl) {
		Location locationToBeSent = (locationForMap != null) ? new Location(locationForMap) : null;
		Intent intent = new Intent(this, LocationConfirmActivity.class);
		intent.putExtra(LocationConfirmActivity.EXTRAS_KEY_LOCATION, locationToBeSent);
		intent.putExtra(LocationConfirmActivity.EXTRAS_POST_LOCATION_URL, checkinUrl);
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
			clearNotificationView();
			if (resultCode == RESULT_OK) {
				setAuthenticationCookies();
				if (data.getStringExtra("url").equals(webView.getOriginalUrl())) {
					webView.reload();
				} else {
					loadUrlWithCheckRequiredVersion(webView, data.getStringExtra("url"));
				}
			}
		} else if ( requestCode == ColoplApplication.REQUEST_CHOICE_IMAGE) {
			onActivityResultChoiceImage(requestCode, resultCode, data);
		} else if ( requestCode == ColoplApplication.REQUEST_CAMERA_CAPTURE) {
			onActivityResultCameraCapture(requestCode, resultCode, data);
		} else if (requestCode == ColoplApplication.REQUEST_CHOICE_IMAGE_FOR_SUBMIT
				|| requestCode == ColoplApplication.REQUEST_CAMERA_CAPTURE_FOR_SUBMIT) {

			dismissPhotoSubmitDialog();

			if (resultCode == RESULT_OK) {
				Intent i = new Intent(this, PhotoSubmit2Activity.class);
				if (data != null) {
					i.setData(data.getData());
				}
				i.putExtra(PhotoSubmit2Activity.EXTRA_KEY_MAILADDRESS, mailToPhotoSubmit);
				i.putExtra(PhotoSubmit2Activity.EXTRA_ORIG_REQ_CODE, requestCode);
				startActivityForResult(i, ColoplApplication.REQUEST_PHOTO_SUBMIT);
			}
		} else if (requestCode == ColoplApplication.REQUEST_SHOW_PREFERENCE) {
			onActivityResultShowPreference(requestCode, resultCode, data);
		} else if (requestCode == ColoplApplication.REQUEST_SORTING_APP) {
			onActivityResultSortingApp(requestCode, resultCode, data);
		} else if (requestCode == ColoplApplication.REQUEST_PHOTO_SUBMIT) {
			onActivityResultPhotoSubmit(requestCode, resultCode, data);
		}
	}

	private void onActivityResultPhotoSubmit(int requestCode, int resultCode, Intent data) {
		if( resultCode == RESULT_CANCELED ){
			int reason = PhotoSubmit2Activity.CANCEL_FOR_BACK;
			if( data != null ){
				reason = data.getIntExtra(PhotoSubmit2Activity.EXTRA_CANCEL_REASON, PhotoSubmit2Activity.CANCEL_FOR_BACK);
			}
			if( reason == PhotoSubmit2Activity.CANCEL_FOR_AGAIN ){
				int origReqCode = data.getIntExtra(PhotoSubmit2Activity.EXTRA_ORIG_REQ_CODE, ColoplApplication.REQUEST_CAMERA_CAPTURE_FOR_SUBMIT);
				if( origReqCode == ColoplApplication.REQUEST_CAMERA_CAPTURE_FOR_SUBMIT ){
					PhotoSubmitPickerDialogBuilder.startActivityForCameraCaptureForSubmit(this);
				}
				else{
					PhotoSubmitPickerDialogBuilder.startActivityForChoiceImageForSubmit(this);
				}
			}
		}
		else if( resultCode == RESULT_OK ){
			String photoUrl = null;
			if( data != null ){
				photoUrl = data.getStringExtra(PhotoSubmit2Activity.EXTRA_PHOTO_URL);
			}
			if( !TextUtils.isEmpty(photoUrl) ){
				webView.loadUrl(photoUrl);
			}
		}
	}

	private void onActivityResultShowPreference(int requestCode, int resultCode, Intent data) {
		if (resultCode == RESULT_OK) {
			boolean notificationSettingChanged = data.getBooleanExtra(ColoplPreferenceActivity.EXTRA_CHANGED_NOTIFICATION, false);
			if (notificationSettingChanged) {
				boolean newNotificationSetting = data.getBooleanExtra(ColoplPreferenceActivity.EXTRA_NOTIFICATION_SETTING_VALUE, false);
				if (newNotificationSetting) {
					C2DMessaging.register(this, Config.C2DM_SENDER_ID);
					startNotificationService();
				} else {
					stopNotificationService();
					C2DMessaging.unregister(this);
				}
			}
			boolean sortingAppChanged = data.getBooleanExtra(ColoplPreferenceActivity.EXTRA_CHANGED_SORTINGAPP, false);
			if( sortingAppChanged ) {
				populateApps();
			}
		}
	}
	
	private void onActivityResultShowLoadingScreen(int requestCode, int resultCode, Intent data) {
		if (resultCode == RESULT_OK) {
			loadUrlInLaunch();
			shouldShowFirstLaunchDialog = true;
		} else if (resultCode == RESULT_CANCELED) {
			finish();
		}
	}

	private void onActivityResultShowLocaitonConfirm (int requestCode, int resultCode, Intent data){
		if( resultCode == RESULT_OK ) {
			Log.d("StartActivity", "onActivityResult: RESULT_OK");
			isResultOKBackFromLocationConfirmActivity = true;

			String result = data.getStringExtra(LocationConfirmActivity.EXTRAS_POST_RESULT);
			if (result.startsWith("http://")) {
				webView.loadUrl(result);
			} else {
				// 位置情報取得失敗
				getColoplApplication().getAnalyticsUtil().trackPageView("/error/location/a/" + getConfig().getVersionName());
				webView.loadDataWithBaseURL(getConfig().getBaseUrl(), result, "text/html", "UTF-8", null);
			}
			 
		} else if (resultCode == RESULT_CANCELED) {
			if( data != null ){
				boolean manuallyCancelled = data.getBooleanExtra(LocationConfirmActivity.EXTRAS_MANUALLY_CANCELED, false);
				if( manuallyCancelled ){
					isToShowLocationRetryDialog = true;
				}
			}
		}
	}

	private void onActivityResultChoiceImage(int requestCode, int resultCode, Intent data) {
		dismissImagePickerDialog();
		if (resultCode != RESULT_OK) { 
			return;
		}
		
		showBlockingLoadingPanel(R.string.upload_profile_image, false);
		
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
			dismissBlockingLoadingPanel();
			DialogUtil.showImageReadErrorDialog(this);
			return;
		}
		
		uploadProfileImage(croppedImage);
	}
	
	private void onActivityResultSortingApp(int requestCode, int resultCode, Intent data) {
		if (resultCode != RESULT_OK) { 
			return;
		}
		ArrayList<Parcelable> newAppList = (ArrayList<Parcelable>) data.getParcelableArrayListExtra(SortingAppActivity.KEY_APP_LIST);
		getAppConfig().updateAppSorting(getConfig(), newAppList);
		populateApps();
	}
	
	@Override
	public void photoUploadSuccess(String photoUrl) {
		dismissProgressDialog();
		webView.reload();
	}

	@Override
	public void photoUploadFailure() {
		dismissBlockingLoadingPanel();
		DialogUtil.showImageUploadErrorDialog(this);
	}

	@Override
	public void photoCropSuccess() {
		uploadProfileImage(ImageUtil.getTempFile(this.getApplicationContext()));
	}
	
	@Override
	public void photoCropFailure(Exception e) {
		dismissBlockingLoadingPanel();
		if (e instanceof ImageReadException) {
			DialogUtil.showImageReadErrorDialog(this);
		} else {
			DialogUtil.showImageResizeErrorDialog(this);
		}
	}

	private void onActivityResultCameraCapture(int requestCode, int resultCode, Intent data) {
		imagePickerDialog.dismiss();
		if (resultCode == RESULT_OK) {
			showBlockingLoadingPanel(R.string.upload_profile_image, false);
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
	
	private void startPostLocationAsyncTask(String postUrl, HashMap<String, Location> locations) {
		postLocationAsyncTask = new PostLocationAsyncTask(this, postUrl, locations);
		postLocationAsyncTask.setDelegate(this);
		postLocationAsyncTask.execute((Void[])null);
	}
	
	private void cancelPostLocationAsyncTask() {
		if (postLocationAsyncTask != null) {
			postLocationAsyncTask.cancel(true);
		}
	}
	
	private void uploadProfileImage(File croppedImage) {
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("mainToken", getConfig().getSession().getSid()));
		List<String> cookies = new ArrayList<String>();
		cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
		cookies.add(getConfig().getAppVersionCookieName() + "=" + getConfig().getVersionCode());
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
		if (appPicker != null)
			visible = appPicker.getVisibility() != View.GONE;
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
		notificationBar.setVisibility(show ? View.VISIBLE : View.GONE);
		if (appPicker != null) {
			appPicker.setVisibility(show ? View.VISIBLE : View.GONE);
			if(show) {
				appPicker.setAnimation(AnimationUtils.loadAnimation(this, R.anim.menu_rightin));
			}
		}
	}
	
	private void populateApps() {
		
		List<ColoplApp> apps = getAppConfig().getApps();
		if (apps != null) {
			LinearLayout root = (LinearLayout) findViewById(R.id.panel_root);
			appPicker.populateApps(this, root, this, apps, webView.getUrl());
		}
	
	}

	private void showLocationRetryDialog() {
		new AlertDialog.Builder(this)
				.setTitle(R.string.dialog_title_location_retry)
				.setIcon(R.drawable.kuma)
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
			webView.setVerticalScrollBarEnabled(true);
			webView.setHorizontalScrollBarEnabled(true);
			reloadButton.setVisibility(View.VISIBLE);
			stopButton.setVisibility(View.GONE);
			backButton.setEnabled(webView.canGoBack());
			forwardButton.setEnabled(webView.canGoForward());
			if (state == AppState.LOADED) {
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

	private HashMap<String, Location> getLocations() {
		return ((ColoplApplication) getApplication()).getLocations();
	}
	
	private void clearNotificationView() {
		notificationText.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
		notificationText.setTextColor(Color.LTGRAY);
	}
	
	private AlertDialog dialogOnStartLocation;
	private void startLocationMeasurement() {
		startLocationMeasurementCheck(true);
	}
	private int startLocationMeasurementCheck(boolean isShowDialog) {
		int started = ((ColoplApplication) getApplication()).startLocationMeasurement();
		if ( started != ColoplApplication.LOCATION_MEASUREMENT_OK
				&& started != ColoplApplication.LOCATION_MEASUREMENT_NG_ALREADY_START
				&& isShowDialog ) {
			String message;
			int title;
			int neutralButtonText;
			int iconRid;
			if( started == ColoplApplication.LOCATION_MEASUREMENT_NOT_ALLOWED_MOCK){
				return started;
			}
			else if( started == ColoplApplication.LOCATION_MEASUREMENT_NG ) {
				iconRid = R.drawable.error_kuma;
				title = R.string.location_error_title;
				neutralButtonText = R.string.cancel;
				String[] wording = getConfig().getLocationSettingWording();
				message = ( wording == null )
					? getString(R.string.cannot_access_location)
					: String.format(getString(R.string.cannot_access_location2), wording[0], wording[1]);
			}
			else if( started == ColoplApplication.LOCATION_MEASUREMENT_NG_REQUIRED_BOTH_PROVIDER ) {
				iconRid = R.drawable.error_kuma;
				title = R.string.location_error_title;
				neutralButtonText = R.string.cancel;
				message = getString(R.string.required_both_location_provider);
			}
			else{
				iconRid = R.drawable.kuma;
				title = R.string.location_error_more;
				neutralButtonText = R.string.location_continue;
				message = getString(
						started == ColoplApplication.LOCATION_MEASUREMENT_ONLY_CELLLOCATION 
							? R.string.cannot_access_location3
							: R.string.cannot_access_location4 );
			}

			final Intent intent;
			if( started == ColoplApplication.LOCATION_MEASUREMENT_ONLY_SPMODE ){
				intent = new Intent(this, ColoplPreferenceActivity.class);
			}
			else{
				intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
			}
			
			dismissDialogOnStartLocation();
			
			dialogOnStartLocation = new AlertDialog.Builder(StartActivity.this)
					.setTitle(title)
					.setMessage( message )
					.setIcon(iconRid)
					.setCancelable(true)
					.setNeutralButton(neutralButtonText, null)
					.setPositiveButton(R.string.location_settings,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog, int whichButton) {
									startActivity(intent);
									dialog.dismiss();
								}
							}).create();
			dialogOnStartLocation.show();
		}
		return started;
	}

	private void setAuthenticationCookies() {
		setAuthenticationCookies(true);
	}
	
	private void setAuthenticationCookies(boolean forceUpdate){
		long currentTime = System.currentTimeMillis();
		if( !forceUpdate && currentTime - lastUpdateAuthenticationCookies < LAST_UPDATE_AUTH_COOKIES_MAX_INTERVAL ){
			return;
		}
		lastUpdateAuthenticationCookies = currentTime;
		setCookie(getConfig().getCookieDomain(), getConfig()
				.getAndroidTokenCookieName(), getConfig().generateToken());
		setCookie(getConfig().getCookiePlDomain(), getConfig().getTrackingCookieName(), getConfig().getReferrerAtInstalled());
		setCookie(getConfig().getCookiePlDomain(), getConfig().getPseudoTermIdCookieName(), getConfig().getPseudoTermIdCookieString());
		if (Config.debuggable) {
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
				setCookie(getConfig().getCookieDomain(), "_dyhsiuj", value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			setCookie(getConfig().getCookieDomain(), "_yomr", String.valueOf(currentTime));
		}
	}
	
	/*
	 * ユーザーに操作させないように、中身なしのdialogを表示させ、読込中のメッセージを変更する。
	 * （例:位置情報送信中は、ユーザーにボタン操作させたくないため）
	 */
   	private void showBlockingLoadingPanel(int  messageId, boolean cancelable) {
	    dialog = new Dialog(this, R.style.Dialog);
	    dialog.setCancelable(cancelable);
	    loadingPanel.showLoadingPanel(messageId);
		dialog.show();
	}

   	private void dismissBlockingLoadingPanel() {
   		handler.post(new Runnable() {
			@Override
			public void run() {
				loadingPanel.dismissLoadingPanel();//リロードしないときもあるため、LoadingPanelも消す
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
    			.setIcon(R.drawable.kuma)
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
	
	private class RunnableToShowInformIconChangeDialog implements Runnable{

		@Override
		public void run() {
			ColoplDialog.Builder builder = new ColoplDialog.Builder(StartActivity.this);
			ColoplDialog dialog = ( getConfig().getVersionCode() == 52)
					? builder.createIconChangeDialog()
					: builder.createInformChangeDialog();
			if( dialog != null ){
				dialog.show();
			}
		}
	}
	
	private static final int CONTEXT_MENU_ID_NONE = -1;
	private static final int CONTEXT_MENU_ID_ACCESS = 0;
	private static final int CONTEXT_MENU_ID_SORT_APP_PICKER = 1;
	private static final int CONTEXT_MENU_ID_CREATE_SHORTCUT = 2;
	private View contextView;
	
	public void onCreateContextMenu(ContextMenu menu, View v, ContextMenuInfo menuInfo) {
		if( v.getClass() == FooterButtonContainer.class ){
			FooterButtonContainer fbc = (FooterButtonContainer) v;
			super.onCreateContextMenu(menu, v, menuInfo);
			menu.setHeaderTitle(fbc.getTitle());
//			menu.add(0, CONTEXT_MENU_ID_ACCESS, 0, getString(R.string.access_to_app));
			menu.add(0, CONTEXT_MENU_ID_SORT_APP_PICKER, 0, getString(R.string.sort_app_picker));
			menu.add(0, CONTEXT_MENU_ID_CREATE_SHORTCUT, 0, getString(R.string.create_short_cut));
			menu.add(0, CONTEXT_MENU_ID_NONE, 0, getString(R.string.cancel));
			contextView = v;
		}
	}

	public boolean onContextItemSelected(MenuItem item) {
		FooterButtonContainer fbc = ((FooterButtonContainer) contextView);
		contextView = null;
		switch (item.getItemId()) {
//		case CONTEXT_MENU_ID_ACCESS:
//			onClick(button);
//			contextView = null;
//			return true;
		case CONTEXT_MENU_ID_SORT_APP_PICKER:
			Intent intent = new Intent(this, SortingAppActivity.class);
			intent.putParcelableArrayListExtra(SortingAppActivity.KEY_APP_LIST, (ArrayList<ColoplApp>) getAppConfig().getApps());
			startActivityForResult(intent, ColoplApplication.REQUEST_SORTING_APP);
			return true;
		case CONTEXT_MENU_ID_CREATE_SHORTCUT:
			int iconId = ShortCutIcon.getAppIcon(this, fbc.getAppId() );
			ShortCutIcon.createShortCutIcon(this, fbc.getTitle(), fbc.getTargetUrl(), iconId );
			return true;
		case CONTEXT_MENU_ID_NONE:
			return true;
		default:
			return super.onContextItemSelected(item);
		}
	}

	private ColoplApplication getColoplApplication() {
		return (ColoplApplication) getApplication();
	}
}
