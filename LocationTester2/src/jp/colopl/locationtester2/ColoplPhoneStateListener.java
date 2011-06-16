package jp.colopl.locationtester2;

import java.lang.reflect.Method;

import android.content.Context;
import android.location.Location;
import android.telephony.CellLocation;
import android.telephony.PhoneStateListener;
import android.util.Log;
import android.widget.Toast;


public class ColoplPhoneStateListener extends PhoneStateListener {

	public final static int INVALID_LAT_LONG = Integer.MAX_VALUE;
	
	public static final float PSEUDO_ACCURACY = 80.0f;  // CdmaCellLocation は精度がないので便宜上精度を付ける必要がある

	private static final String TAG = "ColoplPhoneStateListener";
	
	private Context context;
	private static boolean hasCdmaCellLocation = true;
	
	private ColoplPhoneStateListenerCallback callback = null;

	private static class CdmaCellLocationRef{

		private CellLocation location;

		@SuppressWarnings("rawtypes")
		private Method getBaseStationId;
		private Method getBaseStationLatitude;
		private Method getBaseStationLongitude;
		
		public boolean isValid = false;
		
		static public CdmaCellLocationRef getCastedInstance(CellLocation location){
			CdmaCellLocationRef instance = new CdmaCellLocationRef(location);
			hasCdmaCellLocation = instance.isValid;
			return instance.isValid ? instance : null;
		}
		
		public CdmaCellLocationRef(CellLocation location){
			this.location = location;
			try {
				@SuppressWarnings("rawtypes")
				Class clazz = Class.forName("android.telephony.cdma.CdmaCellLocation");
				if( clazz.isInstance(location) ){
					getBaseStationId = clazz.getMethod("getBaseStationId", (Class[]) null);
					getBaseStationLatitude = clazz.getMethod("getBaseStationLatitude", (Class[]) null);
					getBaseStationLongitude = clazz.getMethod("getBaseStationLongitude", (Class[]) null);
					isValid = true;
				}
			} catch (Exception e) {
			}
		}
		
		public int getBaseStationId() throws Exception {
			return (Integer) getBaseStationId.invoke(location, (Object[]) null);
		}
		
		public int getBaseStationLatitude() throws Exception {
			return (Integer) getBaseStationLatitude.invoke(location, (Object[]) null);
		}
		
		public int getBaseStationLongitude() throws Exception {
			return (Integer) getBaseStationLongitude.invoke(location, (Object[]) null);
		}
	}
	
	public ColoplPhoneStateListener(Context context){
		super();
		this.context = context;
	}
	
	@Override
	public void onCellLocationChanged(CellLocation cellLocation){
		if( hasCdmaCellLocation ){
			try {
				CdmaCellLocationRef cdmaCellLocation = CdmaCellLocationRef.getCastedInstance(cellLocation);
				if( cdmaCellLocation == null ){
					if( callback != null ){
						callback.onOtherThanCdmaCellLocationGiven(this);
					}
				}
				int stationId = cdmaCellLocation.getBaseStationId();
				int latitude = cdmaCellLocation.getBaseStationLatitude();
				int longitude = cdmaCellLocation.getBaseStationLongitude();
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
					if( callback != null ){
						Location location = cdmaCellLocation2Location( cdmaCellLocation );
						if( location != null ){
							callback.onCellLocationChanged(location);
						}
					}
				}
			} catch (Exception e) {
				Log.d("ColoplPhoneStateListener", e.toString());
			}
		}
		else{
			if( callback != null ){
				callback.onOtherThanCdmaCellLocationGiven(this);
			}
		}
		Log.d("ColoplPhoneStateListener", "cellLocation = " + cellLocation.toString());
	}
	
	public Location cdmaCellLocation2Location(CdmaCellLocationRef cellLocation) throws Exception{
		if( cellLocation == null ){
			Log.e(TAG, "cellLocation is null.");
			return null;
		}
		int latitude = cellLocation.getBaseStationLatitude();
		int longitude = cellLocation.getBaseStationLongitude();
		double degLatitude = (float) latitude / 3600 / 4;
		double degLongitude = (float) longitude / 3600 / 4;

		Location location = new Location("CdmaCellLocation");
		location.setLatitude(degLatitude);
		location.setLongitude(degLongitude);
		location.setAccuracy(PSEUDO_ACCURACY);
		location.setTime(System.currentTimeMillis() );
		
		return location;
	}
	
	public void setCallback(ColoplPhoneStateListenerCallback callback){
		this.callback = callback;
	}
}