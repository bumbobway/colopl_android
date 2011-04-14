package jp.colopl;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.provider.Settings;
import android.widget.Toast;

import com.github.droidfu.DroidFuApplication;


public class ColoplApplication extends DroidFuApplication implements LocationListener {

	static final String ACTION_CHANGED_LOCATION = "jp.colopl.action.CHANGED_LOCATION";
	private LocationManager locationManager;
	private WakeLock wakelock;
	private List<Location> locations = new ArrayList<Location>();
	
	public List<Location> getLocations() {
		return locations;
	}

	@Override
	public void onCreate() {
		super.onCreate();
		locationManager = (LocationManager)getSystemService(Context.LOCATION_SERVICE);
		PowerManager pm = (PowerManager)getSystemService(Context.POWER_SERVICE);
		wakelock = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, this.getClass().getName());
	}

	public boolean startLocationMeasurement() {
		List<String> providers = locationManager.getProviders(true);
		if (!validate()) {
			return false;
		}
		// WakeLockを有効にする
		wakelock.acquire();
		for (String provider : providers) {
			locationManager.requestLocationUpdates(provider, 0, 0, this);
		}
		return true;
	}
	
	public void stopLocationMeasurement() {
		if (wakelock != null && wakelock.isHeld()) {
			wakelock.release();
		}
		if (locationManager != null) {
			locationManager.removeUpdates(this);
		}
	}
	
	@Override
	public void onLocationChanged(Location location) {
		locations.add(location);
		Intent intent = new Intent(ACTION_CHANGED_LOCATION);
		intent.putExtra("location", location);
		sendBroadcast(intent);
	}

	@Override
	public void onProviderDisabled(String provider) {
	}

	@Override
	public void onProviderEnabled(String provider) {
	}

	@Override
	public void onStatusChanged(String provider, int status, Bundle extras) {
		String providerJp = provider;
		if (provider.equals(LocationManager.NETWORK_PROVIDER)) {
			providerJp = "ネットワークを使った位置情報サービス";
		}
		String message;
		if (status == 0) {
			message = "使用できなく";
		} else if (status == 1) {
			message = "一時的に使用できなく";
		} else {
			message = "使用できるように";
		}
		Toast.makeText(this, providerJp + "が" + message + "なりました", Toast.LENGTH_LONG).show();
	}

	private boolean validate() {
		if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
				&& !locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
			new AlertDialog.Builder(this)
			.setTitle(getString(R.string.location_error_title))
			.setMessage(getString(R.string.cannot_access_location))
			.setIcon(R.drawable.error_dog)
			.setCancelable(true)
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
			return false;
		}
		return true;
	}
	
	public int getVersionCode(){
		int versionCode = 0;
		String packegeName = getPackageName();
		try {
			versionCode = getPackageManager().getPackageInfo(packegeName, PackageManager.GET_META_DATA).versionCode;
		} catch (NameNotFoundException e) {
		}
		return versionCode;
	}


	/**
	 * デバイスがエミュレーターかどうかを判定
	 * 
	 * @return true if the current device is an emulator and false otherwise
	 */
	public static boolean isEmulator() {
		return (Build.PRODUCT.equals("sdk") || Build.PRODUCT
				.equals("google_sdk"));
	}

	/**
	 * ネットワークに接続されているかどうかをboolで返す
	 * 
	 * @return true if network is connected and false otherwise
	 */
	public boolean networkIsConnected() {
		ConnectivityManager con = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo net = con.getActiveNetworkInfo();
		return (net != null && net.isConnected());
	}
	
}
