package jp.colopl;

import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

import jp.colopl.R;
import jp.colopl.config.Config;
import jp.colopl.overlay.PinItemizedOverlay;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.maps.GeoPoint;
import com.google.android.maps.MapActivity;
import com.google.android.maps.MapView;
import com.google.android.maps.MyLocationOverlay;

public class LocationConfirmActivity extends MapActivity implements OnClickListener {

	static final String EXTRAS_KEY_LOCATION = "location";
	static final int DEFAULT_MAP_ZOOM_LEVEL = 18;

	protected Handler handler = new Handler();

	private MapView map;
	private Button okButton;
	private Button cancelButton;
	private Button resetButton;
	
	private MyLocationOverlay overlay;
	private PinItemizedOverlay overlayPins;
	
	// 画面作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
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

		// Map reset Button
		resetButton = (Button) findViewById(R.id.button_map_reset);
		resetButton.setOnClickListener(this);
		
		// 起動元から位置情報を取得
		Intent intent = getIntent();
		Location location = intent.getParcelableExtra(EXTRAS_KEY_LOCATION);
		
		if( location == null ){
			location = new Location("dummy");
			location.setLatitude(35.6699877372057);
			location.setLongitude(139.70266342163086);
			location.setTime((new Date().getTime()));
			location.setAccuracy(1234.0f);
		}
		
		setLocationText(location);
		
		addPin(location);
				
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);

		// テキストとボタンの領域は確保しておいて残りの領域はすべて mapView にする
		LinearLayout rootContainer = (LinearLayout)findViewById(R.id.root_location_confirm);
		int rootHeight = rootContainer.getHeight();

		LinearLayout infoContainer = (LinearLayout)findViewById(R.id.info_container_location_confirm);
		int infoHeight = infoContainer.getHeight();	

		View mapFrame = findViewById(R.id.map_frame_location_confirm);
		int heightForMap = rootHeight - infoHeight;
		LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) mapFrame.getLayoutParams();
		mapFrame.getLayoutParams().height = heightForMap - lp.topMargin - lp.bottomMargin;
		rootContainer.requestLayout();
		
		// handler に post している理由：
		//  初回実行時、この時点では MapView のサイズ(高さ)が変更されていないので
		//  getSuitableZoomLevelForAccuracyRadius を直接書くとズームレベルがうまく設定できないから。
		handler.post(new Runnable(){
			@Override
			public void run() {
				if( overlayPins != null ){
					overlayPins.setSuitableZoomLevelForAccuracyRadius(map);
				}
			}
		});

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
		return String.format("%s°%s'%s\"", deg, min, sec);
	}

	private void addPin(Location location) {
		GeoPoint point = new GeoPoint((int)(location.getLatitude() * 1E6), (int)(location.getLongitude() * 1E6));
		Drawable pin = getResources().getDrawable(R.drawable.pin);
		overlayPins = new PinItemizedOverlay(pin);
		map.getOverlays().add(overlayPins);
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
			if (Config.debuggable) {
				overlay.disableMyLocation();
			}
			setResult(RESULT_CANCELED);
			finish();
		}
		else if( v == resetButton ){
			resetMap();
		}
	}

	// キー押下時
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) { // 戻るボタンはキャンセル扱い
			setResult(RESULT_CANCELED);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	protected boolean isRouteDisplayed() {
		return false;
	}
}
