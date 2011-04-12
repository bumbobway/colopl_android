package jp.colopl;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Toast;

public class LocationListenerImpl implements LocationListener {

	static final String ACTION_CHANGED_LOCATION = "jp.colopl.action.CHANGED_LOCATION";
	private Context context;
	
	public LocationListenerImpl(Context context) {
		super();
		this.context = context;
	}
	
	@Override
	public void onLocationChanged(Location location) {
		Intent intent = new Intent(ACTION_CHANGED_LOCATION);
		intent.putExtra("location", location);
		context.sendBroadcast(intent);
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
		Toast.makeText(context, providerJp + "が" + message + "なりました", Toast.LENGTH_LONG).show();
	}

}
