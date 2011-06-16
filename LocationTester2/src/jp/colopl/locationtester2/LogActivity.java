package jp.colopl.locationtester2;

import java.sql.Date;
import java.util.List;

import jp.colopl.locationtester2.overlay.PinItemizedOverlay;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;

import com.google.android.maps.GeoPoint;
import com.google.android.maps.MapActivity;
import com.google.android.maps.MapView;
import com.google.android.maps.MyLocationOverlay;
import com.google.android.maps.OverlayItem;

public class LogActivity extends MapActivity {

	static final String EXTRAS_KEY_LOCATIONS = "locations";
	private MapView map;
	private List<Location> locations;
	private MyLocationOverlay overlay;
	
	@Override
	protected boolean isRouteDisplayed() {
		return false;
	}

	@Override
	protected void onCreate(Bundle icicle) {
		super.onCreate(icicle);
		setContentView(R.layout.log);
		map = (MapView)findViewById(R.id.map);
		map.getController().setZoom(18);
		Intent intent = getIntent();
		locations = intent.getParcelableArrayListExtra(EXTRAS_KEY_LOCATIONS);
	}
	
	@Override
	protected void onStart() {
		super.onStart();
		overlay = new MyLocationOverlay(this, map);
		overlay.enableMyLocation();
		map.getOverlays().add(overlay);
		addPin();
	}

	@Override
	protected void onStop() {
		super.onStop();
		overlay.disableMyLocation();
	}

	private void addPin() {
		Drawable pin = getResources().getDrawable(R.drawable.pin);
		Drawable pin_cyan = getResources().getDrawable(R.drawable.pin_cyan);
		Drawable pin_green = getResources().getDrawable(R.drawable.pin_green);
		Drawable pin_yellow = getResources().getDrawable(R.drawable.pin_yellow);
		PinItemizedOverlay overlay_gps = new PinItemizedOverlay(pin_green) {
			@Override
			protected boolean onTap(int index) {
				OverlayItem item = (OverlayItem)getItem(index);
				TextView title = (TextView)findViewById(R.id.text_location_title);
				title.setText(item.getTitle());
				TextView snippet = (TextView)findViewById(R.id.text_location_snippet);
				snippet.setText(item.getSnippet());
				map.getController().setCenter(item.getPoint());
				return super.onTap(index);
			}
		};
		PinItemizedOverlay overlay_network = new PinItemizedOverlay(pin) {
			@Override
			protected boolean onTap(int index) {
				OverlayItem item = (OverlayItem)getItem(index);
				TextView title = (TextView)findViewById(R.id.text_location_title);
				title.setText(item.getTitle());
				TextView snippet = (TextView)findViewById(R.id.text_location_snippet);
				snippet.setText(item.getSnippet());
				map.getController().setCenter(item.getPoint());
				return super.onTap(index);
			}
		};
		PinItemizedOverlay overlay_placeengine = new PinItemizedOverlay(pin_cyan) {
			@Override
			protected boolean onTap(int index) {
				OverlayItem item = (OverlayItem)getItem(index);
				TextView title = (TextView)findViewById(R.id.text_location_title);
				title.setText(item.getTitle());
				TextView snippet = (TextView)findViewById(R.id.text_location_snippet);
				snippet.setText(item.getSnippet());
				map.getController().setCenter(item.getPoint());
				return super.onTap(index);
			}
		};
		PinItemizedOverlay overlay_cdmacelllocation = new PinItemizedOverlay(pin_yellow) {
			@Override
			protected boolean onTap(int index) {
				OverlayItem item = (OverlayItem)getItem(index);
				TextView title = (TextView)findViewById(R.id.text_location_title);
				title.setText(item.getTitle());
				TextView snippet = (TextView)findViewById(R.id.text_location_snippet);
				snippet.setText(item.getSnippet());
				map.getController().setCenter(item.getPoint());
				return super.onTap(index);
			}
		};
		for (Location location : locations) {
			GeoPoint point = new GeoPoint((int)(location.getLatitude() * 1E6),  (int)(location.getLongitude() * 1E6));
			String provider = location.getProvider();
			PinItemizedOverlay overlay = provider.equals( LocationManager.GPS_PROVIDER) ? overlay_gps
	    									: provider.equals( "PLACE_ENGINE") ? overlay_placeengine 
	    									: provider.equals(LocationTester2Application.PROVIDER_CDMACELL) ? overlay_cdmacelllocation
	    									: overlay_network;  
			overlay.addPin(point,
					"位置情報:" + new Date(location.getTime()).toLocaleString(),
					"緯度:" + location.getLatitude()  + "経度:" + location.getLongitude() + "\n精度(" + location.getProvider() + "):±" + location.getAccuracy() + "m");
			if( !map.getOverlays().contains( overlay ) ){
				map.getOverlays().add( overlay );
			}
			map.getController().setCenter(point);
		}
		map.invalidate();
	}
}
