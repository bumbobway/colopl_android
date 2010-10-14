package jp.colopl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.app.Activity;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.location.GpsStatus;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.widget.LinearLayout;
import android.widget.TextView;

public class LocationStatusActivity extends Activity implements LocationListener, GpsStatus.Listener {

	private static final int ID_LOCATION_PROVIDER_ENABLED = 0;
	private static final int ID_LOCATION_PROVIDER_STATUS = 1;
	private static final String PROVIDER_ENABLED = " + ";
	private static final String PROVIDER_DISABLED = " - ";
	
	private LocationManager locationManager;
	private Map<String, LinearLayout> layoutMap = new HashMap<String, LinearLayout>();
	private WakeLock wakelock;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setTitle(getString(R.string.app_name_long));	
		setContentView(R.layout.location_status);
		locationManager = (LocationManager)getSystemService(LOCATION_SERVICE);
		locationManager.addGpsStatusListener(this);
		List<String> providers = locationManager.getAllProviders();
		LinearLayout layout = (LinearLayout)findViewById(R.id.layout);
		for (String provider : providers) {
			LinearLayout row = new LinearLayout(this);
			layoutMap.put(provider, row);
			TextView label = new TextView(this);
			TextView providerName = new TextView(this);
			TextView enabled = new TextView(this);
			enabled.setId(ID_LOCATION_PROVIDER_ENABLED);
			String e = locationManager.isProviderEnabled(provider)? PROVIDER_ENABLED : PROVIDER_DISABLED;
			enabled.setText(e);
			TextView status = new TextView(this);
			status.setId(ID_LOCATION_PROVIDER_STATUS);
			status.setText("AVAILABLE");
			label.setText("Provider Status:");
			providerName.setText(provider);
			row.addView(label);
			row.addView(providerName);
			row.addView(enabled);
			row.addView(status);
			layout.addView(row);
		}
	}

	@Override
	protected void onResume() {
		super.onResume();
		PowerManager pm = (PowerManager)getSystemService(Context.POWER_SERVICE);
		wakelock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, this.getClass().getName());
		wakelock.acquire();
		List<String> providers = locationManager.getProviders(true);
		for (String provider : providers) {
			locationManager.requestLocationUpdates(provider, 1000, 1, this);
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
		locationManager.removeUpdates(this);
		wakelock.release();
	}
	
	@Override
	public void onLocationChanged(Location location) {
		TextView logText = (TextView)findViewById(R.id.longitude);
		logText.setText(String.valueOf(location.getLongitude()));
		TextView latText = (TextView)findViewById(R.id.latitude);
		latText.setText(String.valueOf(location.getLatitude()));
		TextView accText = (TextView)findViewById(R.id.accuracy);
		accText.setText(String.valueOf(location.getAccuracy()));
		TextView proText = (TextView)findViewById(R.id.provider);
		proText.setText(String.valueOf(location.getProvider()));
		TextView timeText = (TextView)findViewById(R.id.time);
		Date d = new Date(location.getProvider());
		timeText.setText(d.toLocaleString());
	}

	@Override
	public void onProviderDisabled(String provider) {
		LinearLayout row = layoutMap.get(provider);
		TextView tv = (TextView)row.findViewById(ID_LOCATION_PROVIDER_ENABLED);
		tv.setText(PROVIDER_DISABLED);
	}

	@Override
	public void onProviderEnabled(String provider) {
		LinearLayout row = layoutMap.get(provider);
		TextView tv = (TextView)row.findViewById(ID_LOCATION_PROVIDER_ENABLED);
		tv.setText(PROVIDER_ENABLED);
	}

	/**
	 * このメソッドは、プロバイダの場所を取得することができない場合、
	 * または最近使用不能の期間後に利用可能となっている場合に呼び出されます。
	 */
	@Override
	public void onStatusChanged(String provider, int status, Bundle extras) {
		LinearLayout row = layoutMap.get(provider);
		TextView tv = (TextView)row.findViewById(ID_LOCATION_PROVIDER_STATUS);
		String statusString = "";
		if (status == LocationProvider.AVAILABLE) {
			statusString = "AVAILABLE";
		} else if (status == LocationProvider.OUT_OF_SERVICE) {
			statusString = "OUT OF SERVICE";
		} else if (status == LocationProvider.TEMPORARILY_UNAVAILABLE) {
			statusString = "TEMP UNAVAILABLE";
		}
		tv.setText(statusString);
	}
	
	@Override
	public void onGpsStatusChanged(int event) {
		TextView tv = (TextView)findViewById(R.id.gps_status);
		String status = "";
		if (event == GpsStatus.GPS_EVENT_FIRST_FIX) {
			status = "FIRST FIX";
		} else if (event == GpsStatus.GPS_EVENT_SATELLITE_STATUS) {
			status = "SATELLITE STATUS";
		} else if (event == GpsStatus.GPS_EVENT_STARTED) {
			status = "STARTED";
		} else if (event == GpsStatus.GPS_EVENT_STOPPED) {
			status = "STOPPED";
		}
		tv.setText(status);
	}
	
}
