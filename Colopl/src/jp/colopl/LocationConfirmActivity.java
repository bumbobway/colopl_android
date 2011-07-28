package jp.colopl;

import java.util.Timer;
import java.util.TimerTask;

import jp.colopl.R;
import jp.colopl.api.docomo.DoCoMoAPI;
import jp.colopl.api.docomo.DoCoMoAsyncTask;
import jp.colopl.api.docomo.DoCoMoAsyncTaskDelegate;
import jp.colopl.api.docomo.DoCoMoLocationInfo;
import jp.colopl.api.docomo.Feature;
import jp.colopl.api.docomo.ResultInfo;
import jp.colopl.config.Config;
import jp.colopl.libs.CdmaCellLocationRef;
import jp.colopl.libs.ColoplCellLocationListener;
import jp.colopl.libs.ColoplCellLocationListenerCallback;
import jp.colopl.overlay.PinItemizedOverlay;
import jp.colopl.util.LocationUtil;

import android.app.AlertDialog;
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
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.Html;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewStub;
import android.widget.Button;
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

public class LocationConfirmActivity extends MapActivity implements OnClickListener, DoCoMoAsyncTaskDelegate, ColoplCellLocationListenerCallback {
	
	private static final String TAG = "LocationConfirmActivity";
	
	static final String EXTRAS_KEY_LOCATION = "location";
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
	
	private Config config;
	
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
	
	private DoCoMoLocationInfo docomoLocationInfo = null;
	private DoCoMoAsyncTask docomoAsyncTask = null;
	private String urlForAuthorizeDoCoMoAPI = null;
	
	private ColoplCellLocationListener cellLocationListener = null;

	protected Config getConfig() {
		return config;
	}
	
	private BroadcastReceiver receiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			Location location = intent.getParcelableExtra("location");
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
			updateMap(location);
		}
	};
	
	private void updateMap(Location location){
		if( locationToRegister == null ){
			locationToRegister = location;
			updateLocationOnMap(locationToRegister);
			overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
			updateViewToShowMap();
			showLeftTime(timeToGetLocation);
			startLeftTimeCountdownTimer();
			showLocationRegisterMessage();
		}
		else if( ! locationToRegister.hasAccuracy() || location.getAccuracy() < locationToRegister.getAccuracy() ){
			Log.d("LocationConfirmActivity", "updateMap: update location");
			locationToRegister = location;
			updateLocationOnMap(locationToRegister);
			overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
			if( hasEnoughAccuracy() ){
				stopLocationReceiver(false);
				releaseWakeLockWithDelay(DELAY_TO_RELEASE_WAKELOCK);
				showGotLocationWithEnoughAccuracy();
				if( config.isAutoRegisterSettingON() ){
					finishToRegisterLocation();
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
		boolean started = ((ColoplApplication) getApplication()).startLocationMeasurement();
		if (!started) {
			String[] wording = getConfig().getLocationSettingWording();
			new AlertDialog.Builder(LocationConfirmActivity.this)
					.setTitle(getString(R.string.location_error_title))
					.setMessage( wording == null
									? getString(R.string.cannot_access_location)
									: String.format(getString(R.string.cannot_access_location2), wording[0], wording[1]) )
					.setIcon(R.drawable.error_dog)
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
		((ColoplApplication)getApplication()).stopLocationMeasurement(isReleaseWakeLock);
		ColoplCellLocationListener.stopListenCellLocationChange(this, cellLocationListener);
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
								.setIcon(R.drawable.error_dog)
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
									setResult(RESULT_CANCELED);
									finish();
								}
							})
							.create();
						alert.show();
						
					} else {
						showLeftTimeForFirstLocation( timerCounter );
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
		
		config = new Config(this.getApplicationContext());
		
		setTitle(getString(R.string.app_name));
		setContentView(R.layout.locationconfirm);

		// view stub is replaced with appropriate mapview for build mode.
		ViewStub stub = (ViewStub) findViewById(R.id.mapview_stub);
        if( ((ColoplApplication) getApplicationContext()).isReleaseBuild() ){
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
		
		leftTimeView = (TextView) findViewById(R.id.show_left_time);

		timer = new Timer();

		// 起動元から位置情報を取得
		Intent intent = getIntent();
		locationToRegister = intent.getParcelableExtra(EXTRAS_KEY_LOCATION);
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
		
		cellLocationListener = new ColoplCellLocationListener(this);
		
		isFirstOnStart = true;
		
	}

	private void setMapVisibility(int visibility, boolean isInfoVisible){
		if(map != null){
			map.setVisibility(visibility);
			map.setClickable( isInfoVisible ? true : false );
		}
		visibility = isInfoVisible ? View.VISIBLE : View.GONE;
		if(leftTimeView != null){
			mapTopInfo.setBackgroundColor( getResources().getColor(
					visibility == View.VISIBLE ? R.color.text_in_map_yellow : R.color.text_in_map_yellow_opaque
				));
			leftTimeView.setText(
					visibility == View.VISIBLE ? "" : getString(getHintStringId())
				);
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
			if( docomoLocationInfo == null ){
				requestDoCoMoLocationInfo();
			}
			if ( isFirstOnStart ){
				isFirstOnStart = false;
				registerLocationReceiver();
				ColoplCellLocationListener.startListenCellLocationChange(this, cellLocationListener);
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

	}

	@Override
	protected void onStop(){
		super.onStop();
		Log.d("LocationConfirmActivity", "onStop");
		stopLocationReceiver(true);
		cleanDoCoMoAsyncTask();
	}
	
	@Override
	protected void onDestroy(){
		super.onDestroy();
		Log.d("LocationConfirmActivity", "onDestroy");
		if (Config.debuggable) {
			if( overlay != null ){
				overlay.disableMyLocation();
			}
		}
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
	
	private void requestDoCoMoLocationInfo() {
		if( !DoCoMoAPI.isAvailableDoCoMoAPI( (ColoplApplication) getApplicationContext() ) ){
			return;
		}
		cleanDoCoMoAsyncTask();
		docomoAsyncTask = new DoCoMoAsyncTask(getApplicationContext());
		docomoAsyncTask.setDelegate(this);
		docomoAsyncTask.execute();
	}
	
	private void cleanDoCoMoAsyncTask(){
		if( docomoAsyncTask != null ){
			docomoAsyncTask.cancel(true);
			docomoAsyncTask.setDelegate(null);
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
		if( v == cancelButton ){
			showConfirmDialogToBack();
		}
		else if( v == bottomButton ){
			if( locationToRegister == null ){
				showConfirmDialogToBack();
			}
			else{
				finishToRegisterLocation();
			}
		}
		else if( v == resetButton ){
			resetMap();
		}
	}

	private void finishToRegisterLocation(){
		if (Config.debuggable) {
			overlay.disableMyLocation();
		}
		setResult(RESULT_OK);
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
			.setIcon(R.drawable.spacedog)
			.setMessage(R.string.confirm_to_main)
			.setPositiveButton(R.string.button_to_goback_to_main, new DialogInterface.OnClickListener(){
				@Override
				public void onClick(DialogInterface dialog, int which) {
					setResult(RESULT_CANCELED);
					finish();
				}
			})
			.setNegativeButton(R.string.button_to_stay, null)
			.create();
		dialogToBack.show();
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
		((ColoplApplication)getApplication()).stopLocationMeasurement(true);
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
		leftTimeView.setText( Html.fromHtml( String.format( getString(R.string.show_left_time), leftTime) ));
	}
	
	private boolean hasGPSLocation(){
		if( locationToRegister == null || locationToRegister.getProvider() != LocationManager.GPS_PROVIDER ){
			return false;
		}
		return true;
	}
	
	private int getHintStringId(){
		return !((ColoplApplication) getApplication()).isNetworkLocationEnabled()
				? R.string.please_network_on
				: ((ColoplApplication) getApplication()).isGPSLocationEnabled()
					? R.string.please_stand_under_the_sky
					: R.string.please_gps_on;
	}
	
	private void showLocationTimerStop(){
		leftTimeView.setText( getString(R.string.show_location_timer_stop) );
	}

	private void showLeftTimeForFirstLocation(int leftTime){
		infoMessageTextView.setText( Html.fromHtml( String.format( getString(R.string.waiting_location_info), leftTime) ));
	}
	
	private void showGotLocationWithEnoughAccuracy(){
		leftTimeView.setText( getString(R.string.show_got_enough_accuracy) );
		Resources res = getResources();
		mapTopInfo.setBackgroundColor( res.getColor(R.color.text_in_map_green) );
	}
	
	private void showLocationRegisterMessage(){
		infoMessageTextView.setText(
				Html.fromHtml( String.format( getString(R.string.message_to_register_location), config.isAutoRegisterSettingON() ? "する" : "しない" ) )
			);		
	}

	private void clearDoCoMoLocationInfo(){
		urlForAuthorizeDoCoMoAPI = null;
		docomoLocationInfo = null;
	}
	
	@Override
	public void receiveSuccessDoCoMoLocationInfo(DoCoMoLocationInfo docomoLocationInfo) {
		Log.d("LocationConfirmActivity", "receiveSuccessDoCoMoLocationInfo");
		this.docomoLocationInfo = docomoLocationInfo;
		Feature feature = docomoLocationInfo.getFeature();
		Location location = feature.getLocation();
		((ColoplApplication) getApplicationContext()).onLocationChanged(location); // LocationManager から位置が取れた時と同じ処理をする。
	}

	@Override
	public void receiveErrorDoCoMoLocationInfo(DoCoMoLocationInfo docomoLocationInfo) {
		this.docomoLocationInfo = docomoLocationInfo;
		ResultInfo resultInfo = docomoLocationInfo.getResultInfo();
		if( resultInfo.isNeedToAuthroize() || resultInfo.isNeedToAuthroizeAll() ){
			urlForAuthorizeDoCoMoAPI = resultInfo.getUrlForAuthorize();
		}
		// isNeedToAuthorize 以外のエラーの時はなにもしない
	}
	
	protected void showDialogToDoCoMoSpAPION() {
		if( urlForAuthorizeDoCoMoAPI == null ){
			return;
		}
		dismissAlertDialogToBackIfShowing();
		AlertDialog alert = new AlertDialog.Builder(this)
				.setTitle( getString(R.string.docomo_apion_title))
				.setMessage( getString(R.string.docomo_apion_message) )
				.setIcon(R.drawable.spacedog)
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

	@Override
	public void receiveSuccessCdmaCellLocation( ColoplCellLocationListener listener, Location location) {		
		ColoplCellLocationListener.stopListenCellLocationChange(this, listener);
		((ColoplApplication) getApplicationContext()).onLocationChanged(location); // LocationManager から位置が取れた時と同じ処理をする。
	}

	@Override
	public void receiveFailedCdmaCellLocation( ColoplCellLocationListener listener) {
		ColoplCellLocationListener.stopListenCellLocationChange(this, listener);
	}

}
