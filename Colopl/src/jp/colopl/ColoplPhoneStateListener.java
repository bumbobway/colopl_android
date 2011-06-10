package jp.colopl;

import java.lang.reflect.Method;

import android.content.Context;
import android.telephony.CellLocation;
import android.telephony.PhoneStateListener;
import android.util.Log;
import android.widget.Toast;


public class ColoplPhoneStateListener extends PhoneStateListener {

	public final static int INVALID_LAT_LONG = Integer.MAX_VALUE;
	
	private Context context;
	public ColoplPhoneStateListener(Context context){
		super();
		this.context = context;
	}
	
	@Override
	public void onCellLocationChanged(CellLocation location){
		if( true ){
			@SuppressWarnings("rawtypes")
			Class clazz;
			try {
				clazz = Class.forName("android.telephony.cdma.CdmaCellLocation");
				if( clazz.isInstance(location) ){
					Method method_getBaseStationId = clazz.getMethod("getBaseStationId", null);
					int stationId = (Integer) method_getBaseStationId.invoke(location, null);
					Method method_getBaseStationLatitude = clazz.getMethod("getBaseStationLatitude", null);
					int latitude = (Integer) method_getBaseStationLatitude.invoke(location, null);
					Method method_getBaseStationLongitude = clazz.getMethod("getBaseStationLongitude", null);
					int longitude = (Integer) method_getBaseStationLongitude.invoke(location, null);
					if( latitude == INVALID_LAT_LONG || longitude == INVALID_LAT_LONG ){
						Log.d("ColoplPhoneStateListener", "Location is invalid. stationId = " + stationId + ", latitude = " + latitude + ", longitude = " + longitude);
					}
					else{
						/*
						Latitude is a decimal number as specified in 3GPP2 C.S0005-A v6.0.It is represented 
						in units of 0.25 seconds and ranges from -1296000 to 1296000, both values inclusive
						 (corresponding to a range of -90 to +90 degrees). Integer.MAX_VALUE is considered invalid value.

						Longitude is a decimal number as specified in 3GPP2 C.S0005-A v6.0. It is represented
						in units of 0.25 seconds and ranges from -2592000 to 2592000, both values inclusive
						(corresponding to a range of -180 to +180 degrees). Integer.MAX_VALUE is considered invalid value.
						 */

						double degLatitude = (float) latitude / 3600 / 4;
						double degLongitude = (float) longitude / 3600 / 4;
						Log.d("ColoplPhoneStateListener", "stationId = " + stationId 
								+ ", latitude = " + latitude + "(" + degLatitude + ")" 
								+ ", longitude = " + longitude + "(" + degLongitude + ")" );
						Toast.makeText(context, "CdmaCellLocation: base:"+stationId+ ", lat:" + degLatitude + ", lon" + degLongitude, Toast.LENGTH_LONG).show();
					}
					
				}
			} catch (Exception e) {
				Log.d("ColoplPhoneStateListener", e.toString());
			}
		}
		Log.d("MainActivity", "cellLocation = " + location.toString());
	}
}