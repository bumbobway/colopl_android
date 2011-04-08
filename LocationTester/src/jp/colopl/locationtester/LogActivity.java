package jp.colopl.locationtester;

import java.sql.Date;
import java.util.List;

import jp.colopl.locationtester.overlay.PinItemizedOverlay;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.location.Location;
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
		for (Location location : locations) {
			GeoPoint point = new GeoPoint((int)(location.getLatitude() * 1E6), 
					(int)(location.getLongitude() * 1E6));
			Drawable pin = getResources().getDrawable(R.drawable.pin);
			PinItemizedOverlay overlay = new PinItemizedOverlay(pin) {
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
			map.getOverlays().add(overlay);
			overlay.addPin(point,
					"位置情報:" + new Date(location.getTime()).toLocaleString(),
					"緯度:" + location.getLatitude()  + "経度:" + location.getLongitude() + "\n精度(" + location.getProvider() + "):±" + location.getAccuracy() + "m");
			map.getController().setCenter(point);
		}
		map.invalidate();
	}
}
