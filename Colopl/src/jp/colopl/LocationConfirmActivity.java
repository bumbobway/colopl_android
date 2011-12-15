package jp.colopl;

import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jp.colopl.R;
import jp.colopl.api.docomo.DoCoMoAPI;
import jp.colopl.config.Config;
import jp.colopl.dialog.NetworkErrorDialog;
import jp.colopl.libs.CSpan;
import jp.colopl.network.PostLocationAsyncTask;
import jp.colopl.network.PostLocationAsyncTaskDelegate;
import jp.colopl.overlay.PinItemizedOverlay;
import jp.colopl.util.LocationUtil;
import jp.colopl.view.LoadingPanel;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.maps.GeoPoint;
import com.google.android.maps.MapActivity;
import com.google.android.maps.MapController;
import com.google.android.maps.MapView;
import com.google.android.maps.MyLocationOverlay;

public class LocationConfirmActivity extends MapActivity implements View.OnClickListener, CSpan.OnClickListener, PostLocationAsyncTaskDelegate {
	
	private static final String TAG = "LocationConfirmActivity";
	
	static final String EXTRAS_KEY_LOCATION = "location";
	public static final String EXTRAS_POST_LOCATION_URL = "postLocationUrl";
	public static final String EXTRAS_POST_RESULT = "postResult";
	public static final String EXTRAS_MANUALLY_CANCELED = "manuallyCanceled";
	
	
	static final int DEFAULT_MAP_ZOOM_LEVEL = 18;
	static final int DELAY_TO_RELEASE_WAKELOCK = 5; // seconds
	static private final int TIMER_COUNT_TO_FIRST_LOCATION = 120; // seconds
	static private final int MESSAGE_CHANGE_INTERVAL = 10;
	static private final int TIME_TO_GET_LOCATION = 60; //seconds

	private static final double LAT_WHEN_NO_LOCATION = 40.177751;
	private static final double LON_WHEN_NO_LOCATION = 137.702637;
	private static final int ZOOM_WHEN_NO_LOCATION = 6;
	private static final int THRESHOLD_DOCOMOAPI = 20000;  // 20 秒 
	private static final int THRESHOLD_DEFAULT = 20000;    // 20 秒(本当はもっと短くしたいけど、携帯の時刻が自動調整でも117の時報と比べて15秒ぐらいずれてる時がある)

	protected Handler handler = new Handler();
	
	private Dialog mDialog;
	private LoadingPanel mLoadingPanel;
	
	private MapView map;
	private Button bottomButton;
	private ImageButton cancelButton;
	private ImageButton resetButton;
	
	private MyLocationOverlay overlay;
	private PinItemizedOverlay overlayPins;
	private Timer timer;
	private Timer wakeLockReleaseTimer;
	private int timerCounter = 0;

	private TextView leftTimeView;
	private int timeToGetLocation = TIME_TO_GET_LOCATION;
	private int timerInterval = 5; // sec
	private Location locationToRegister = null;
	private boolean isReceiverRegistered = false;
	private boolean isFirstOnStart = false;
	private TextView locationTextView;

	private RelativeLayout mapTopInfo;
	private LinearLayout waitingIconFrame;
	private ImageView waitingIcon;
	private TextView infoMessageTextView;
	
	private AlertDialog dialogToBack;
	private CSpan mClickableSpan;
	private Button mFakeChkInButton;
	private PostLocationAsyncTask mPostLocationAsyncTask;
	
	private String mPostLocationUrl;
		
	protected Config getConfig() {
		return ((ColoplApplication) getApplication()).getConfig();
	}

	private BroadcastReceiver receiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			Location location = intent.getParcelableExtra(ColoplApplication.UPDATE_LOCATION_KEY_LOCATION);
			boolean forceToUpdate = intent.getBooleanExtra(ColoplApplication.UPDATE_LOCATION_KEY_FORCE_TO_UPDATE, false);
			boolean adoptLatterLocation = intent.getBooleanExtra(ColoplApplication.UPDATE_LOCATION_KEY_ADOPT_LATTER_LOCATION, false);
			boolean isDoubtfulLocation = intent.getBooleanExtra(ColoplApplication.UPDATE_LOCATION_KEY_DOUBTFUL_LOCATION, false);
			Log.d("LocationConfirmActivity", "onReceive");
			boolean isDoCoMOAPILocation = location.getProvider().equals(DoCoMoAPI.PSEUDO_NAME_AS_LOCATION_PROVIDER);
			long threshold = isDoCoMOAPILocation ? THRESHOLD_DOCOMOAPI : THRESHOLD_DEFAULT; // ドコモAPI の位置情報の時は API の通信にかかる時間を見越して少し余裕を持たせる
			if ((System.currentTimeMillis() - location.getTime()) > threshold) {
				Log.d("LocationConfirmActivity", "onReceive: time is old");
				return;
			}
			if( ! location.hasAccuracy() ){
				Log.d("LocationConfirmActivity", "onReceive: no Accuracy");
				return;
			}
			updateMap(location, forceToUpdate, adoptLatterLocation, isDoubtfulLocation);
		}
	};
	
	private void updateMap(Location location, boolean forceToUpdate, boolean adoptLatterLocation, boolean isDoubtfulLocation){
		if( locationToRegister == null ){
			locationToRegister = location;
			updateLocationOnMap(locationToRegister);
			overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
			updateViewToShowMap();
			showLeftTime(timeToGetLocation);
			startLeftTimeCountdownTimer();
			showLocationRegisterMessage();
			return;
		}

		String providerToReister = locationToRegister.getProvider();
		String provider = location.getProvider();
		if( forceToUpdate
				|| ! locationToRegister.hasAccuracy()
				|| location.getAccuracy() < locationToRegister.getAccuracy()
				|| (adoptLatterLocation && provider != null && providerToReister != null && provider.equals(providerToReister)) ){
			
			Log.d("LocationConfirmActivity", "updateMap: update location");
			locationToRegister = location;
			updateLocationOnMap(locationToRegister);
			overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
			
//			boolean isAutoRegisterON = config.isAutoRegisterSettingON();
//			if( isAutoRegisterON && LocationUtil.isSuitableForAutoRegister(location) ){
//				finishToRegisterLocation(); // 一発位置登録処理
//			}
			if( !isDoubtfulLocation && hasEnoughAccuracy() ){
				stopLocationReceiver(false);
				releaseWakeLockWithDelay(DELAY_TO_RELEASE_WAKELOCK);
				showGotLocationWithEnoughAccuracy();
				if( getConfig().isAutoRegisterSettingON() ){ // 精度が取れたから自動で位置登録する
					startPostLocationAsyncTask(mPostLocationUrl, getLocations());
				}
			}
		}
	}
	

	// isReceiverRegistered を排他制御したいので synchronized
	synchronized private void registerLocationReceiver(){ 
		if( isReceiverRegistered ){
			return;
		}
		isReceiverRegistered = true;
		IntentFilter filter = new IntentFilter(ColoplApplication.ACTION_CHANGED_LOCATION);
		Log.d("LocationConfirmActivity", "registerLocationReceiver");
		registerReceiver(receiver, filter);
	}
	
	// isReceiverRegistered を排他制御したいので synchronized
	synchronized private void unregisterLocationReceiver(){
		if( ! isReceiverRegistered ){
			return;
		}
		Log.d("LocationConfirmActivity", "unregisterLocationReceiver");
		unregisterReceiver(receiver);
		isReceiverRegistered = false;
	}
	
	private void startLocationReceiver() {
		int started = getColoplApplication().startLocationMeasurement();
		if ( started == ColoplApplication.LOCATION_MEASUREMENT_NG ) {
			String[] wording = getConfig().getLocationSettingWording();
			new AlertDialog.Builder(LocationConfirmActivity.this)
					.setTitle(getString(R.string.location_error_title))
					.setMessage( wording == null
									? getString(R.string.cannot_access_location)
									: String.format(getString(R.string.cannot_access_location2), wording[0], wording[1]) )
					.setIcon(R.drawable.error_kuma)
					.setCancelable(true)
					.setPositiveButton(R.string.location_settings,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog, int whichButton) {
									Intent i = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
									startActivity(i);
									dialog.dismiss();
								}
							}).show();
		}
		else{
			registerLocationReceiver();
		}
	}
	
	private void stopLocationReceiver(boolean isReleaseWakeLock){
		stopTimer();
		Log.d("LocationConfirmActivity", "timer stop");
		getColoplApplication().stopLocationMeasurement(isReleaseWakeLock);
		unregisterLocationReceiver();
	}
	
	private void updateLocationOnMap(Location location){
		setLocationText(location);
		addPin(location);
	}
	
	private class MessageChangeTask extends TimerTask {
		@Override
		public void run() {
			handler.post(new Runnable() {
				@Override
				public void run() {
					if (timerCounter <= 0) {
						timerCounter = 0;
						stopLocationReceiver(false);
						releaseWakeLockWithDelay(DELAY_TO_RELEASE_WAKELOCK);
						dismissAlertDialogToBackIfShowing();
						String[] wording = getConfig().getLocationSettingWording();
						AlertDialog.Builder builder = new AlertDialog.Builder( LocationConfirmActivity.this)
								.setTitle( getString(R.string.location_error_title))
								.setIcon(R.drawable.error_kuma)
								.setCancelable(true)
								.setPositiveButton(
									R.string.retry,
									new DialogInterface.OnClickListener() {
										@Override
										public void onClick( DialogInterface dialog, int whichButton) {
											dialog.dismiss();
											startLocationReceiver();
											showLocationWaitingInfo();
										}
									});
						final String urlForAuthorizeDoCoMoAPI = getColoplApplication().getUrlForAuthorizeDoCoMoAPI();
						if( urlForAuthorizeDoCoMoAPI != null ){
							builder.setMessage( R.string.cannot_get_location3 )
								.setNeutralButton(
										R.string.goto_sp_mode_site,
										new DialogInterface.OnClickListener() {
											@Override
											public void onClick( DialogInterface dialog, int whichButton) {
												dialog.dismiss();
												startActivity(new Intent( Intent.ACTION_VIEW, Uri.parse( urlForAuthorizeDoCoMoAPI )));
												clearDoCoMoLocationInfo();
											}
										});
						}
						else{
							builder.setMessage(
									(wording == null)
										? getString(R.string.cannot_get_location)
										: String.format(getString(R.string.cannot_get_location2), wording[0] ))
								.setNeutralButton(
										R.string.location_settings,
										new DialogInterface.OnClickListener() {
											@Override
											public void onClick( DialogInterface dialog, int whichButton) {
												dialog.dismiss();
												startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
											}
										});
						}
						AlertDialog alert = builder.setNegativeButton(
							R.string.cancel,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick( DialogInterface dialog, int whichButton) {
									dialog.dismiss();
									setCancelResult();
									finish();
								}
							})
							.create();
						alert.show();
						
					} else {
						showLeftTimeForFirstLocation( timerCounter );
						showDoCoMoSPModeSettingLink();
						timerCounter -= MESSAGE_CHANGE_INTERVAL;
					}
				}
			});
		}
	}
	
	
	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		mPostLocationUrl = getIntent().getStringExtra(EXTRAS_POST_LOCATION_URL);
		mPostLocationAsyncTask = null;
		
		setTitle(getString(R.string.app_name));
		setContentView(R.layout.locationconfirm);

		setupFakeCheckinButton();
		
		// view stub is replaced with appropriate mapview for build mode.
		ViewStub stub = (ViewStub) findViewById(R.id.mapview_stub);
        if( getColoplApplication().isReleaseBuild() ){
        	Log.v(TAG, "release");
            stub.setLayoutResource(R.layout.mapview_release);
        }else{
        	Log.v(TAG, "debug");
            stub.setLayoutResource(R.layout.mapview_debug);
        }
        map = (MapView) stub.inflate();
		map.getController().setZoom(DEFAULT_MAP_ZOOM_LEVEL);
		map.setBuiltInZoomControls(true);
        
		
		// Cancel Button
		cancelButton = (ImageButton) findViewById(R.id.button_location_cancel);
		cancelButton.setOnClickListener(this);
		
		// 画面下部の Button
		bottomButton = (Button) findViewById(R.id.bottom_button);
		bottomButton.setOnClickListener(this);
				
		// Map reset Button
		resetButton = (ImageButton) findViewById(R.id.button_map_reset);
		resetButton.setOnClickListener(this);

		locationTextView = (TextView) findViewById(R.id.text_location_title);
				
		mapTopInfo = (RelativeLayout) findViewById(R.id.map_top_info);
		
		// アンテナアイコン表示時の widget
		waitingIcon = (ImageView) findViewById(R.id.waiting_icon);
		waitingIconFrame = (LinearLayout) findViewById(R.id.waiting_icon_frame);
		infoMessageTextView = (TextView) findViewById(R.id.info_message);
		infoMessageTextView.setMovementMethod(LinkMovementMethod.getInstance());
		
		leftTimeView = (TextView) findViewById(R.id.show_left_time);
//		leftTimeView.setMovementMethod(LinkMovementMethod.getInstance());
		
		timer = new Timer();

		// 現在の位置情報を取得
		locationToRegister = LocationUtil.getMostAccurateLocation(getLocations());
		if( locationToRegister == null ){
			MapController controller = map.getController();
			controller.setCenter( new GeoPoint((int)(LAT_WHEN_NO_LOCATION*1E6), (int)(LON_WHEN_NO_LOCATION*1E6)) );
			controller.setZoom(ZOOM_WHEN_NO_LOCATION);
		}
		
		if( locationToRegister != null ){
			updateViewToShowMap();
			updateLocationOnMap(locationToRegister);
			showLeftTime(timeToGetLocation);
		}
		else {
			updateViewForNonLocation();
		}
		
		showLocationRegisterMessage();
		
		isFirstOnStart = true;
		
		mLoadingPanel = (LoadingPanel) findViewById(R.id.loadingPanel);
		
	}

	private void setupFakeCheckinButton(){
		if( Config.isSuitableSettingForFakeCheckin() ){
			LinearLayout parent = (LinearLayout) findViewById(R.id.bottom_button_container);
			mFakeChkInButton = new Button(this);
			mFakeChkInButton.setText("fc");
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
			mFakeChkInButton.setLayoutParams(lp);
			mFakeChkInButton.setOnClickListener(this);
			parent.addView(mFakeChkInButton);
		}
	}
	
	private void setMapVisibility(int visibility, boolean isInfoVisible){
		if(map != null){
			map.setVisibility(visibility);
			map.setClickable( isInfoVisible ? true : false );
		}
		visibility = isInfoVisible ? View.VISIBLE : View.GONE;
		if(leftTimeView != null){
			boolean clickable = false;
			mapTopInfo.setBackgroundColor( getResources().getColor(
					visibility == View.VISIBLE ? R.color.text_in_map_yellow : R.color.text_in_map_yellow_opaque
				));
			CharSequence text = "";
			if( visibility == View.VISIBLE) {
				text = "";
			}
			else{
				text = getDoCoMoSPModeSettingLink();
				if( text == null ){
					text = getString(getHintStringId());
				}
				else{
					clickable = true;
				}
			}
			setLeftTimeViewText(text, clickable);
		}
		if(resetButton != null){
			resetButton.setVisibility(visibility);
		}
		if(locationTextView != null){
			locationTextView.setVisibility( Config.debuggable ? View.VISIBLE : View.GONE );
		}
		if(cancelButton != null){
			cancelButton.setVisibility(visibility);
		}
	}
	
	private void setWaitingIconFrameVisibility(int visibility){
		if(waitingIconFrame != null){
			waitingIconFrame.setVisibility(visibility);
		}
	}

	private void updateViewForNonLocation(){
		setMapVisibility(View.VISIBLE, false);
		bottomButton.setText(R.string.back_to_previous);
		setWaitingIconFrameVisibility(View.VISIBLE);
		showLocationWaitingInfo();
	}
	
	private void updateViewToShowMap(){
		setMapVisibility(View.VISIBLE, true);
		bottomButton.setText(R.string.check_in_at_pin);
		setWaitingIconFrameVisibility(View.GONE);
		if( overlayPins != null ){
			overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
		}
	}
	
	private void showLocationWaitingInfo(){
		// 10秒ごとにメッセージを変更する
		timerCounter = TIMER_COUNT_TO_FIRST_LOCATION;
		if(timer != null){
			timer.cancel(); // カウントダウンタイマーと同時に走ることはない！
			timer = new Timer(); 
		}
		timer.schedule(new MessageChangeTask(), 0, MESSAGE_CHANGE_INTERVAL * 1000);
		timer.schedule(new AntennaIconChangeTask(), 1000, 1000);
	}
	
	private class AntennaIconChangeTask extends TimerTask {
		private static final int NUM_OF_ICONS = 4;
		private int iconNo = 0;
		@Override
		public void run() {
			final int resId = getResources().getIdentifier("antenna" + iconNo, "drawable", getPackageName());
			iconNo = ++iconNo % NUM_OF_ICONS;
			handler.post(new Runnable() {
				@Override
				public void run() {
					waitingIcon.setImageResource(resId);
				}
			});
		}
	}
	
	@Override
	protected void onStart(){
		super.onStart();
		Log.d("LocationConfirmActivity", "onStart");

		if( hasEnoughAccuracy() ){
			stopLocationReceiver(true);
			showGotLocationWithEnoughAccuracy();
		}
		else {
			if( getColoplApplication().isResultInFailureDoCoMOAPI() ){
				getColoplApplication().requestDoCoMoLocationInfo();
			}
			if ( isFirstOnStart ){
				isFirstOnStart = false;
				registerLocationReceiver();
			}
			else if( locationToRegister == null ){
				updateViewForNonLocation();
				startLocationReceiver();
			}
			else if( !hasEnoughAccuracy() && timeToGetLocation > 0 ){
				// todo update text
				showLeftTime(timeToGetLocation);
				startLocationReceiver();
			}
		}
		showLocationRegisterMessage();

	}

	@Override
	protected void onStop(){
		super.onStop();
		Log.d("LocationConfirmActivity", "onStop");
		stopLocationReceiver(true);
	}
	
	@Override
	protected void onDestroy(){
		super.onDestroy();
		dismissBlockingLoadingPanel();
		Log.d("LocationConfirmActivity", "onDestroy");
		if (Config.debuggable) {
			if( overlay != null ){
				overlay.disableMyLocation();
			}
		}
		if( mClickableSpan != null ){
			mClickableSpan.setOnClickListener(null);
			mClickableSpan = null;
		}
		if( mFakeChkInButton != null ){
			mFakeChkInButton.setOnClickListener(null);
			mFakeChkInButton = null;
		}
		
		cancelPostLocationAsyncTask();
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		Log.d("LocationConfirmActivity", "onWindowFocusChanged: hasFocus = " + hasFocus);
		super.onWindowFocusChanged(hasFocus);

		if( !hasFocus ){
			return;
		}
		
		if( overlayPins != null ){
			overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
		}

		if( locationToRegister != null && (!hasEnoughAccuracy() && timeToGetLocation > 0) ){
			startLeftTimeCountdownTimer();
		}
		
	}
	
	private void setLocationText(Location location) {

		String date = android.text.format.DateFormat.format("yyyy年MM月dd日 kk時mm分", location.getTime()).toString();

		String format = getString(R.string.location_confirm);
		String latStr = formatDegMinSec(location.getLatitude());
		String lonStr = formatDegMinSec(location.getLongitude());
		//int ceiledAccuracy =  (int)Math.ceil(location.getAccuracy()); // 精度は小数点以下切り上げ
		String text = String.format(format, latStr, lonStr, date );

		if (Config.debuggable) {
			text += "(" + location.getProvider() + ")";
		}
		
		TextView tv = (TextView) findViewById(R.id.text_location_title);
		tv.setText(text);

	}

	// 小数表現の座標を度分秒表現の文字列に変換する
	private String formatDegMinSec(double coordinate){
		String str = Location.convert(coordinate, Location.FORMAT_SECONDS);
		String deg = "";
		String min = "";
		String sec = "";
		int endOfDegree = str.indexOf(':');
		deg = str.substring(0, endOfDegree);
		int endOfMinute = str.indexOf(':', endOfDegree + 1);
		min = str.substring(endOfDegree + 1, endOfMinute);
		int endOfSecond = str.indexOf('.', endOfMinute + 1);
		if( endOfSecond == -1 ){ // 秒に小数点以下がないとき
			endOfSecond = str.length();
		}
		sec = str.substring(endOfMinute + 1, endOfSecond);
		return String.format("%s°%02d'%02d\"", deg, Integer.parseInt(min), Integer.parseInt(sec) );
	}

	private void addPin(Location location) {
		GeoPoint point = new GeoPoint((int)(location.getLatitude() * 1E6), (int)(location.getLongitude() * 1E6));
		Drawable pin = getResources().getDrawable(R.drawable.pin);
		if( overlayPins == null ){
			overlayPins = new PinItemizedOverlay(pin);
			map.getOverlays().add(overlayPins);
		}
		int accuracy = LocationUtil.getAccuracyForPin(location);
		overlayPins.add(point, "", "", accuracy);
		map.getController().animateTo(point);
		if (Config.debuggable) {
			overlay = new MyLocationOverlay(this, map);
			overlay.enableMyLocation();
			map.getOverlays().add(overlay);
		}
		map.invalidate();
	}
	
	private void resetMap(){
		if( overlayPins == null || overlayPins.size() == 0 ){
			return;
		}
		GeoPoint point = overlayPins.getItem(0).getPoint();
		map.getController().animateTo(point);
//		map.getController().setZoom(DEFAULT_MAP_ZOOM_LEVEL);
	}
	
	@Override
	public void onClick(View v) {
		if( v == null ){
			return;
		}
		if( v == cancelButton ){
			showConfirmDialogToBack();
		}
		else if( v == bottomButton ){
			if( locationToRegister == null ){
				showConfirmDialogToBack();
			}
			else{
				startPostLocationAsyncTask(mPostLocationUrl, getLocations());
			}
		}
		else if( v == resetButton ){
			resetMap();
		}
		else if( v == leftTimeView ){
			final String urlForAuthorizeDoCoMoAPI = getColoplApplication().getUrlForAuthorizeDoCoMoAPI();
			if( urlForAuthorizeDoCoMoAPI != null ){
				startActivity(new Intent( Intent.ACTION_VIEW, Uri.parse( urlForAuthorizeDoCoMoAPI ) ));
				timeToGetLocation = TIME_TO_GET_LOCATION;
			}
		}
		else if( v == mFakeChkInButton){
			doFakecCheckin();
		}
 	}

	private void doFakecCheckin(){
		if( Config.isSuitableSettingForFakeCheckin() ){
			GeoPoint centerPoint = map.getMapCenter();
			double latitude = centerPoint.getLatitudeE6() / 1E6;
			double longitude = centerPoint.getLongitudeE6() / 1E6;
			Location fakeLocation = new Location(LocationManager.GPS_PROVIDER);
			fakeLocation.setLatitude(latitude);
			fakeLocation.setLongitude(longitude);
			fakeLocation.setAccuracy(300.0f);
			fakeLocation.setTime(System.currentTimeMillis());
			HashMap<String, Location> fakeLocations = new HashMap<String, Location>();
			fakeLocations.put(LocationManager.GPS_PROVIDER, fakeLocation);
			startPostLocationAsyncTask(mPostLocationUrl, fakeLocations);
		}
	}
	
	private void finishToRegisterLocation(String result){
		Intent data = new Intent();
		data.putExtra(EXTRAS_POST_RESULT, result);
		setResult(RESULT_OK, data);
		
		
		if (Config.debuggable) {
			overlay.disableMyLocation();
		}
		setResult(RESULT_OK, data);
		finish();		
	}
	
	// キー押下時
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) { // 戻るボタンはキャンセル扱い
			showConfirmDialogToBack();
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}


	private void showConfirmDialogToBack(){
		if (Config.debuggable && overlay != null) {
			overlay.disableMyLocation();
		}
		dialogToBack = new AlertDialog.Builder(this)
			.setTitle(R.string.confirm)
			.setIcon(R.drawable.kuma)
			.setMessage(R.string.confirm_to_main)
			.setPositiveButton(R.string.button_to_goback_to_main, new DialogInterface.OnClickListener(){
				@Override
				public void onClick(DialogInterface dialog, int which) {
					setCancelResult();
					finish();
				}
			})
			.setNegativeButton(R.string.button_to_stay, null)
			.create();
		dialogToBack.show();
	}

	private void setCancelResult(){
		Intent data = new Intent();
		data.putExtra(EXTRAS_MANUALLY_CANCELED, true);
		setResult(RESULT_CANCELED, data);
	}
	
	private void dismissAlertDialogToBackIfShowing(){
		if( dialogToBack != null && dialogToBack.isShowing() ){
			dialogToBack.dismiss();
		}
	}
	
	@Override
	public void finish(){
		Log.d("LocationConfirmActivity", "finish");
		stopTimer();
		unregisterLocationReceiver();
		getColoplApplication().stopLocationMeasurement(true);
		super.finish();
	}

	@Override
	protected boolean isRouteDisplayed() {
		return false;
	}
	
	private void startLeftTimeCountdownTimer(){
		if(timer != null){
			timer.cancel(); // メッセージタイマーと同時に走ることはない！
			timer = new Timer(); 
		}
		int millSecTimerInterval = timerInterval * 1000;
		timer.schedule(new TimerTask(){
			@Override
			public void run() {
				timeToGetLocation -= timerInterval;
				if( timeToGetLocation <= 0 ){
					stopLocationReceiver(false);
					releaseWakeLockWithDelay(DELAY_TO_RELEASE_WAKELOCK);
				}
				handler.post(new Runnable(){
					@Override
					public void run() {
						if( timeToGetLocation <= 0){
							showLocationTimerStop();
							String urlForAuthorizeDoCoMoAPI = getColoplApplication().getUrlForAuthorizeDoCoMoAPI();
							if( urlForAuthorizeDoCoMoAPI != null && !hasGPSLocation() ){
								// SP モードの同意がまだかつ、GPS で位置が取れなかった
								showDialogToDoCoMoSpAPION();
							}
						}
						else{
							showLeftTime( timeToGetLocation );
						}
					}
				});
			}
		}, millSecTimerInterval, millSecTimerInterval);
	}

	private void stopTimer(){
		if( timer == null ){
			return;
		}
		Log.d("LocationConfirmActivity", "stopTimer");
		timer.cancel();
	}

	private void releaseWakeLockWithDelay(int delay){
		if( wakeLockReleaseTimer != null ){
			wakeLockReleaseTimer.cancel();
		}
		wakeLockReleaseTimer = new Timer();
		wakeLockReleaseTimer.schedule(new TimerTask(){
			@Override
			public void run() {
				((ColoplApplication) getApplication()).releaseWakeLock();
			}
		}, delay * 1000 );
	}
	
	private boolean hasEnoughAccuracy(){
		return LocationUtil.hasEnoughAccuracy(locationToRegister);
	}

	private void showLeftTime(int leftTime){
		setLeftTimeViewText( Html.fromHtml( String.format( getString(R.string.show_left_time), leftTime) ), false );
	}
	
	private boolean hasGPSLocation(){
		if( locationToRegister == null || locationToRegister.getProvider() != LocationManager.GPS_PROVIDER ){
			return false;
		}
		return true;
	}
	
	private int getHintStringId(){
		return !getColoplApplication().isNetworkLocationEnabled()
				? R.string.please_network_on
				: getColoplApplication().isGPSLocationEnabled()
					? R.string.please_stand_under_the_sky
					: R.string.please_gps_on;
	}
	
	private void showLocationTimerStop(){
		setLeftTimeViewText( getString(R.string.show_location_timer_stop), false );
	}

	private void setLeftTimeViewText(CharSequence text, boolean clickable){
		leftTimeView.setText(text);
		leftTimeView.setClickable(clickable);
		leftTimeView.setOnClickListener(clickable ? this : null);
	}
	
	private void showLeftTimeForFirstLocation(int leftTime){
		Spanned text = Html.fromHtml( String.format( getString(R.string.waiting_location_info), leftTime) );
		infoMessageTextView.setText( text );
	}
	
	private CharSequence getDoCoMoSPModeSettingLink(){
		CharSequence text = null;
		if( DoCoMoAPI.isAvailableDoCoMoAPI(getColoplApplication()) ){
			final String urlForAuthorizeDoCoMoAPI = getColoplApplication().getUrlForAuthorizeDoCoMoAPI();
			if( urlForAuthorizeDoCoMoAPI != null ){
				text = Html.fromHtml( String.format( getString(
						urlForAuthorizeDoCoMoAPI.equals(DoCoMoAPI.SETTING_SITE_URL)
							? R.string.goto_spmode_settings
							: R.string.goto_spmode_settings2),
						urlForAuthorizeDoCoMoAPI) );
			}
		}
		return text;
	}
	
	private void showDoCoMoSPModeSettingLink(){
		CharSequence text = getDoCoMoSPModeSettingLink();
		if( text != null ){
			setLeftTimeViewText(text, true);
		}
	}
	
	private void showGotLocationWithEnoughAccuracy(){
		setLeftTimeViewText( getString(R.string.show_got_enough_accuracy), false );
		Resources res = getResources();
		mapTopInfo.setBackgroundColor( res.getColor(R.color.text_in_map_green) );
	}
	
	private void showLocationRegisterMessage(){
		WifiManager wm = (WifiManager)getSystemService(WIFI_SERVICE);
		String text = null;
		Pattern pattern = null;
		int type = CSpan.TYPE_UNKNOWN;
		if( getColoplApplication().isCarrierSoftBank() && wm != null && !wm.isWifiEnabled() ){
			text = getString(R.string.message_to_set_on_wifi);
			pattern = Pattern.compile(getString(R.string.wifi_setting_regex_pattern));
			type = CSpan.TYPE_WIFI_SETTING;
		}
		else{
			text = String.format(getString(R.string.message_to_register_location), getConfig().isAutoRegisterSettingON() ? "する" : "しない");
			pattern = Pattern.compile(getString(R.string.register_skip_setting_regex_pattern));
			type = CSpan.TYPE_REGISTER_SETTING;
		}

		if( text != null && pattern != null && type != CSpan.TYPE_UNKNOWN ){
			Spanned spanned = Html.fromHtml(text);
			SpannableString spannable = new SpannableString(spanned);
			Matcher matcherId = pattern.matcher(spanned);
			if( mClickableSpan == null ){
				mClickableSpan = new CSpan(type);
				mClickableSpan.setOnClickListener(this);
			}
			else{
				mClickableSpan.setType(type);
			}
			while(matcherId.find()){
				spannable.setSpan(mClickableSpan, matcherId.start(0), matcherId.end(0), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
			}

			infoMessageTextView.setText(spannable);
		}

	}

	private void clearDoCoMoLocationInfo(){
		getColoplApplication().clearDoCoMoLocationInfo();
	}
		
	protected void showDialogToDoCoMoSpAPION() {
		final String urlForAuthorizeDoCoMoAPI = getColoplApplication().getUrlForAuthorizeDoCoMoAPI();
		if( urlForAuthorizeDoCoMoAPI == null ){
			return;
		}
		dismissAlertDialogToBackIfShowing();
		AlertDialog alert = new AlertDialog.Builder(this)
				.setTitle( getString(R.string.docomo_apion_title))
				.setMessage( getString(R.string.docomo_apion_message) )
				.setIcon(R.drawable.kuma)
				.setCancelable(true)
				.setPositiveButton(
					R.string.goto_sp_mode_site,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick( DialogInterface dialog, int whichButton) {
							dialog.dismiss();
							startActivity(new Intent( Intent.ACTION_VIEW, Uri.parse( urlForAuthorizeDoCoMoAPI ) ));
							clearDoCoMoLocationInfo();
							timeToGetLocation = TIME_TO_GET_LOCATION; // onStart で位置取得処理を再開するためにタイマカウンタを元に戻す
						}
					})
				.setNegativeButton(
					R.string.cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick( DialogInterface dialog, int whichButton) {
							dialog.dismiss();
						}
					})
				.create();
			alert.show();
	}

	private ColoplApplication getColoplApplication(){
		return (ColoplApplication) super.getApplication();
	}

	private synchronized void sendLocations(String url, boolean isAutoRegistered) {
		startPostLocationAsyncTask(url, new HashMap<String, Location>(getLocations()));
	}

	@Override
	public void onClick(View v, int type) {
		if( v != infoMessageTextView ) {
			return;
		}
		if( type == CSpan.TYPE_WIFI_SETTING ){
			startActivity(new Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS));
		}
		else if ( type == CSpan.TYPE_REGISTER_SETTING ){
			Intent intent = new Intent(this, ColoplPreferenceActivity.class);
			intent.putExtra(ColoplPreferenceActivity.EXTRA_ONLY_AUTO_REGISTER, true);
			startActivity(intent);
		}
	}
	
	private void startPostLocationAsyncTask(String postUrl, HashMap<String, Location> locations) {		
		if (mPostLocationAsyncTask == null) {
			showBlockingLoadingPanel(R.string.sending_loaction, true);
			bottomButton.setEnabled(false);
			mPostLocationAsyncTask = new PostLocationAsyncTask(this, postUrl, locations);
			mPostLocationAsyncTask.setDelegate(this);
			mPostLocationAsyncTask.execute((Void[])null);
		}	
	}

	private void cancelPostLocationAsyncTask() {
		if (mPostLocationAsyncTask != null) {
			mPostLocationAsyncTask.cancel(true);
			mPostLocationAsyncTask = null;
		}
	}

	@Override
	public void onPostLocation(String response) {
		dismissBlockingLoadingPanel();
		mPostLocationAsyncTask = null;
		if (response == null) {
			handler.post(new Runnable() {
				@Override
				public void run() {
					bottomButton.setEnabled(true);
					NetworkErrorDialog.create(LocationConfirmActivity.this, 
							new DialogInterface.OnClickListener() {
										@Override
										public void onClick(DialogInterface dialog,	int whichButton) {
											sendLocations(LocationConfirmActivity.this.mPostLocationUrl, false);
										}
							}, 		
							new DialogInterface.OnClickListener() {
										@Override
										public void onClick(DialogInterface dialog, int whichButton) {}
							});
				}
			});
		} else {
			finishToRegisterLocation(response);
		}
	}
	
	private HashMap<String, Location> getLocations() {
		return ((ColoplApplication) getApplication()).getLocations();
	}
	
	private void showBlockingLoadingPanel(int messageId, boolean cancelable) {
		mDialog = new Dialog(this, R.style.Dialog);
		mDialog.setCancelable(cancelable);
	    mLoadingPanel.showLoadingPanel(messageId);
	    mDialog.show();
	}
	
	private void dismissBlockingLoadingPanel() {
   		handler.post(new Runnable() {
			@Override
			public void run() {
				mLoadingPanel.dismissLoadingPanel();//リロードしないときもあるため、LoadingPanelも消す
				if (mDialog != null && mDialog.isShowing()) {
					mDialog.dismiss();
				}
			}
		});
   	}
}
