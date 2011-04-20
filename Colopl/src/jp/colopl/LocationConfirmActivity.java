package jp.colopl;

import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

import jp.colopl.R;
import jp.colopl.config.Config;
import jp.colopl.overlay.PinItemizedOverlay;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.Html;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.maps.GeoPoint;
import com.google.android.maps.MapActivity;
import com.google.android.maps.MapView;
import com.google.android.maps.MyLocationOverlay;

public class LocationConfirmActivity extends MapActivity implements OnClickListener {

	static final String EXTRAS_KEY_LOCATION = "location";
	static final int DEFAULT_MAP_ZOOM_LEVEL = 18;
	static final float THRESHOLD_ACCURACY_TO_STOP = 20.0f;
	static final int DELAY_TO_RELEASE_WAKELOCK = 5; // seconds

	protected Handler handler = new Handler();
	protected ProgressDialog progressDialog;
	
	private Config config;
	
	private MapView map;
	private Button okButton;
	private Button cancelButton;
	private Button resetButton;
	
	private MyLocationOverlay overlay;
	private PinItemizedOverlay overlayPins;
	private Timer timer;
	private Timer wakeLockReleaseTimer;
	private int timerCounter = 0;

	private TextView leftTimeView;
	private int timeToGetLocation = 60;
	private int timerInterval = 5; // sec
	private Location locationToRegister = null;
	private boolean isReceiverRegistered = false;
	private boolean isFirstOnStart = false;
	private FrameLayout mapFrame;
	private LinearLayout locationConfirmInfo;
	
	protected Config getConfig() {
		return config;
	}
	
	private BroadcastReceiver receiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			Location location = intent.getParcelableExtra("location");
			Log.d("LocationConfirmActivity", "onReceive");
			if ((System.currentTimeMillis() - location.getTime()) > 5000) {
				Log.d("LocationConfirmActivity", "onReceive: time is old");
				return;
			}
			if( ! location.hasAccuracy() ){
				Log.d("LocationConfirmActivity", "onReceive: no Accuracy");
				return;
			}
			if( locationToRegister == null ){
				locationToRegister = location;
				dismissProgressDialogIfShowing();
				updateViewToShowMap();
				updateLocationOnMap(locationToRegister);
				showLeftTime(timeToGetLocation);
				startLeftTimeCountdownTimer();
			}
			else if( ! locationToRegister.hasAccuracy() || location.getAccuracy() < locationToRegister.getAccuracy() ){
				Log.d("LocationConfirmActivity", "onReceive: update location");
				locationToRegister = location;
				updateLocationOnMap(locationToRegister);
				overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
				if( hasEnoughAccuracy() ){
					stopLocationReceiver(false);
					releaseWakeLockWithDelay(DELAY_TO_RELEASE_WAKELOCK);
					showGotLocationWithEnoughAccuracy();
				}
			}
		}
	};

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
					if (progressDialog.isShowing()) {
						if (timerCounter > 0 && (timerCounter % 12) == 0) {
							timerCounter = 0;
							progressDialog.dismiss();
							stopLocationReceiver(false);
							releaseWakeLockWithDelay(DELAY_TO_RELEASE_WAKELOCK);
							String[] wording = getConfig().getLocationSettingWording();
							AlertDialog alert = new AlertDialog.Builder( LocationConfirmActivity.this)
									.setTitle(
											getString(R.string.location_error_title))
									.setMessage(
											(wording == null)
												? getString(R.string.cannot_get_location)
												: String.format(getString(R.string.cannot_get_location2), wording[0] ))
									.setIcon(R.drawable.error_dog)
									.setCancelable(true)
									.setPositiveButton(
											R.string.retry,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick( DialogInterface dialog, int whichButton) {
													dialog.dismiss();
													startLocationReceiver();
													showProgressDialog();
												}
											})
									.setNeutralButton(
											R.string.location_settings,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick( DialogInterface dialog, int whichButton) {
													dialog.dismiss();
													startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
												}
											})
									.setNegativeButton(
											R.string.cancel,
											new DialogInterface.OnClickListener() {
												@Override
												public void onClick( DialogInterface dialog, int whichButton) {
													dialog.dismiss();
													setResult(RESULT_CANCELED);
													finish();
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
	
	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		config = new Config(this.getApplicationContext());
		
		setTitle(getString(R.string.app_name));
		setContentView(R.layout.locationconfirm);

		// Cancel Button
		cancelButton = (Button) findViewById(R.id.button_location_cancel);
		cancelButton.setOnClickListener(this);
		
		// OK Button
		okButton = (Button) findViewById(R.id.button_location_ok);
		okButton.setOnClickListener(this);
		
		// Map
		map = (MapView)findViewById(R.id.map_location_confirm);
		map.getController().setZoom(DEFAULT_MAP_ZOOM_LEVEL);

		// MapFrame
		mapFrame = (FrameLayout)findViewById(R.id.map_frame_location_confirm);
		
		// Map reset Button
		resetButton = (Button) findViewById(R.id.button_map_reset);
		resetButton.setOnClickListener(this);
		
		// 画面下部の位置登録ボタン、キャンセルボタン表示 ViewGroup
		locationConfirmInfo = (LinearLayout) findViewById(R.id.info_container_location_confirm);
		
		leftTimeView = (TextView) findViewById(R.id.show_left_time);

		timer = new Timer();

		// 起動元から位置情報を取得
		Intent intent = getIntent();
		locationToRegister = intent.getParcelableExtra(EXTRAS_KEY_LOCATION);
		
		/*
		if( locationToRegister == null ){
			locationToRegister = new Location("dummy");
			locationToRegister.setLatitude(35.6699877372057);
			locationToRegister.setLongitude(139.70266342163086);
			locationToRegister.setTime((new Date().getTime()));
			locationToRegister.setAccuracy(1234.0f);
		}
		*/
		
		if( locationToRegister != null ){
			updateLocationOnMap(locationToRegister);
			showLeftTime(timeToGetLocation);
		}
		else {
			updateViewForNonLocation();
		}
		
		isFirstOnStart = true;
		
	}

	private void setMapFrameVisibility(int visibility){
		if(mapFrame != null){
			mapFrame.setVisibility(visibility);
		}
	}
	
	private void setLocationConfirmInfoVisibility(int visibility){
		if(locationConfirmInfo != null){
			locationConfirmInfo.setVisibility(visibility);
		}
	}
	
	private void updateViewForNonLocation(){
		setMapFrameVisibility(View.GONE);
		setLocationConfirmInfoVisibility(View.GONE);
		showProgressDialog();
	}
	
	private void updateViewToShowMap(){
		setMapFrameVisibility(View.VISIBLE);
		setLocationConfirmInfoVisibility(View.VISIBLE);
	}
	
	private void showProgressDialog(){
		Log.d("LocationConfirmActivity", "showProgressDialog");
		progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);
		progressDialog.setMessage(getString(R.string.getting_loaction_0));
		progressDialog.setCancelable(false);
		progressDialog.setButton2(getString(R.string.cancel),
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int whichButton) {
						setResult(RESULT_CANCELED);
						finish();
					}
				});
		progressDialog.show();
		// 10秒ごとにメッセージを変更する
		timerCounter = 0;
		if(timer != null){
			timer.cancel(); // カウントダウンタイマーと同時に走ることはない！
			timer = new Timer(); 
		}
		timer.schedule(new MessageChangeTask(), 0, 10000);
	}
	
	private void dismissProgressDialogIfShowing(){
		if (progressDialog != null && progressDialog.isShowing()) {
			progressDialog.dismiss();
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
		else if ( isFirstOnStart ){
			isFirstOnStart = false;
			registerLocationReceiver();
		}
		else if( locationToRegister == null ){
			updateViewForNonLocation();
		}
		else if( !hasEnoughAccuracy() && timeToGetLocation > 0 ){
			startLocationReceiver();
		}

	}

	@Override
	protected void onStop(){
		super.onStop();
		Log.d("LocationConfirmActivity", "onStop");
		stopLocationReceiver(true);
		dismissProgressDialogIfShowing();
	}
	
	@Override
	protected void onDestroy(){
		super.onDestroy();
		Log.d("LocationConfirmActivity", "onDestroy");
		if (Config.debuggable) {
			overlay.disableMyLocation();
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
		int accuracy = 0;
		if( location.hasAccuracy() ){
			accuracy = Math.round(location.getAccuracy());
			if( accuracy < PinItemizedOverlay.ACCURACY_THRESHOLD ){
				accuracy = PinItemizedOverlay.ACCURACY_THRESHOLD;
			}
		}
		overlayPins.add(point, "", "", accuracy);
		map.getController().setCenter(point);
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
		map.getController().setCenter(point);
//		map.getController().setZoom(DEFAULT_MAP_ZOOM_LEVEL);
	}
	
	@Override
	public void onClick(View v) {
		if( v == okButton ){
			if (Config.debuggable) {
				overlay.disableMyLocation();
			}
			setResult(RESULT_OK);
			finish();
		}
		else if( v == cancelButton ){
			showConfirmDialogToBack();
		}
		else if( v == resetButton ){
			resetMap();
		}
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
		if (Config.debuggable) {
			overlay.disableMyLocation();
		}
		new AlertDialog.Builder(this)
			.setTitle(R.string.confirm)
			.setMessage(R.string.confirm_to_main)
			.setPositiveButton(R.string.button_to_goback_to_main, new DialogInterface.OnClickListener(){
				@Override
				public void onClick(DialogInterface dialog, int which) {
					setResult(RESULT_CANCELED);
					finish();
				}
			})
			.setNegativeButton(R.string.button_to_stay, null)
			.show();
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
		return locationToRegister != null && locationToRegister.hasAccuracy() && locationToRegister.getAccuracy() <= THRESHOLD_ACCURACY_TO_STOP;
	}

	private void showLeftTime(int leftTime){
		leftTimeView.setText( Html.fromHtml( String.format( getString(R.string.show_left_time), leftTime) ));
	}
	
	private void showLocationTimerStop(){
		leftTimeView.setText( getString(R.string.show_location_timer_stop) );
	}

	private void showGotLocationWithEnoughAccuracy(){
		leftTimeView.setText( getString(R.string.show_got_enough_accuracy) );
		Resources res = getResources();
		leftTimeView.setBackgroundColor( res.getColor(R.color.test_in_map_green) );
	}
}
