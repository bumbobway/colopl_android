package jp.colopl.libs;

import jp.colopl.util.LogUtil;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;

public class LocationExtras {

	private static final String TAG = "LocationExtras";
		
	public static final int NW_LOCATION_SOURCE_UNKNOWN = 0;
	public static final int NW_LOCATION_SOURCE_SERVER = 1;
	public static final int NW_LOCATION_SOURCE_CACHED = 2;

	public static final int NW_LOCATION_TYPE_UNKNOWN = 0;
	public static final int NW_LOCATION_TYPE_CELL = 1;
	public static final int NW_LOCATION_TYPE_WIFI = 2;

	private static final String NW_LOCATION_SOURCE_SERVER_STRING = "server";
	private static final String NW_LOCATION_SOURCE_CACHED_STRING = "cached";
	private static final String NW_LOCATION_TYPE_WIFI_STRING = "wifi";
	private static final String NW_LOCATION_TYPE_CELL_STRING = "cell";
	private static final float ACCURACY_THRESHOLD = 500.f;
	
	private int locationSource = NW_LOCATION_SOURCE_UNKNOWN;
	private int locationType = NW_LOCATION_TYPE_UNKNOWN;

	public LocationExtras(){
	}
	
	public LocationExtras(Location location) {
		setLocation(location);
	}
	
	public void setLocation(Location location){
		if( location == null ){
			return;
		}
		String provider = location.getProvider();
		if( ! provider.equals(LocationManager.NETWORK_PROVIDER) ){
			return;
		}
		// bundle があればそこから networkLocationSource と networkLocationType を取得する
		Bundle bundle = location.getExtras();
		if( bundle == null ){
			return;
		}
		
		String locationSourceString = null;
		String locationTypeString = null;
		for( String key : bundle.keySet() ){
			String value = bundle.getString(key);
			if( key.equals("networkLocationSource") ){
				locationSourceString = value;
			}
			else if( key.equals("networkLocationType") ){
				locationTypeString = value;
			}
		}
		LogUtil.v(TAG, "networkLocationSource = " + (locationSourceString == null ? "" : locationSourceString)
					+ " networkLocationType = " + (locationTypeString == null ? "" : locationTypeString) );
		
		//  wifi と思われる Location に networkLocationSource=server の時に networkLocationType=wifi の
		// 付加情報が入っていないことがあるので、その対策。 500m 以下は wifi と見なす
		if( locationTypeString == null
			&& locationSourceString != null
			&& locationSourceString.equals(NW_LOCATION_SOURCE_SERVER_STRING)
			&& location.hasAccuracy() 
			&& location.getAccuracy() < ACCURACY_THRESHOLD ){
			locationTypeString = NW_LOCATION_TYPE_WIFI_STRING;
		}
		
		if( locationSourceString != null ){
			if( locationSourceString.equals(NW_LOCATION_SOURCE_SERVER_STRING) ){
				locationSource = NW_LOCATION_SOURCE_SERVER;
			}
			else if( locationSourceString.equals(NW_LOCATION_SOURCE_CACHED_STRING) ){
				locationSource = NW_LOCATION_SOURCE_CACHED;
			}
		}
		if( locationTypeString != null ){
			if( locationTypeString.equals(NW_LOCATION_TYPE_CELL_STRING) ){
				locationType = NW_LOCATION_TYPE_CELL;
			}
			else if( locationTypeString.equals(NW_LOCATION_TYPE_WIFI_STRING) ){
				locationType = NW_LOCATION_TYPE_WIFI;
			}
		}
	}
	
	public int getLocationSource(){
		return locationSource;
	}
	
	public int getLocationType(){
		return locationType;
	}
}
