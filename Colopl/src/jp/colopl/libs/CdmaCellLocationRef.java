package jp.colopl.libs;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;

import android.location.Location;
import android.telephony.CellLocation;
import android.util.Log;

public class CdmaCellLocationRef{

	private static final String TAG = "CdmaCellLocationRef";
	
	private static final String CDMA_CELL_LOCATION_CLASS_NAME = "android.telephony.cdma.CdmaCellLocation";
	public static final String PSEUDO_NAME_AS_LOCATION_PROVIDER = "CdmaCellLocationProvider";
	private static final float PSEUDO_ACCURACY = 350.0f;  // CdmaCellLocation は精度を持たないので便宜上精度を付ける必要がある(位置登録はこの精度を使う)
	public static final float PSEUDO_ACCURACY_FOR_PIN = 1500.0f;  // CdmaCellLocation は精度を持たないので便宜上精度を付ける必要がある(ピン表示はこの精度を使う)
	                                                               // 基地局情報は精度が曖昧なのでピン表示する時は大きめの精度の円を描画してお客さんに違和感を与えないようにする
	private static final int INVALID_LAT_LON = Integer.MAX_VALUE; // described at Javadoc of CdmaCellLocation
	
	private CellLocation location;
	
	private Method getBaseStationLatitude;
	private Method getBaseStationLongitude;
	
	public boolean isValid = false;
	
	static Class<?> cdmaCellLocationClass = null;
	
	static private Class<?> getCdmaCellLocationClass(){
		if( cdmaCellLocationClass == null ){
			try {
				cdmaCellLocationClass = Class.forName(CDMA_CELL_LOCATION_CLASS_NAME);
			} catch (ClassNotFoundException e) {
				// CdmaCellLocation クラスは API Level5 なので os1.6 はここに来る
			}
		}
		return cdmaCellLocationClass;
	}
	
	static private boolean isCdmaCellLocationInstance(CellLocation instance){
		Class<?> clazz = getCdmaCellLocationClass();
		if( clazz != null && clazz.isInstance(instance) ){
			return true;
		}
		return false;
	}
	
	static public CdmaCellLocationRef getCastedInstance(CellLocation location){
		if( ! isCdmaCellLocationInstance(location) ){
			return null;
		}
		CdmaCellLocationRef instance = new CdmaCellLocationRef(location);
		return instance.isValid ? instance : null;
	}
	
	public CdmaCellLocationRef(CellLocation location){
		if( isCdmaCellLocationInstance(location) ){
			Class<?> clazz = getCdmaCellLocationClass();
			try{
				getBaseStationLatitude = clazz.getMethod("getBaseStationLatitude", (Class[]) null);
				getBaseStationLongitude = clazz.getMethod("getBaseStationLongitude", (Class[]) null);
				this.location = location;
				isValid = true;
			} catch (NoSuchMethodException e ) {
				// clazz が CdmaCellLocation クラスであることは確定済みのため、ここに来ることはないはず
			}
		}
	}
		
	public int getBaseStationLatitude() {
		int lat = INVALID_LAT_LON;
		try {
			lat = (Integer) getBaseStationLatitude.invoke(location, (Object[]) null);
		} catch (NullPointerException e){
		} catch (IllegalAccessException e){
		} catch (IllegalArgumentException e){
		} catch (InvocationTargetException e ){
		}
		return lat;
	}
	
	public int getBaseStationLongitude()  {
		int lon = INVALID_LAT_LON;
		try {
			lon = (Integer) getBaseStationLongitude.invoke(location, (Object[]) null);
		} catch (NullPointerException e){
		} catch (IllegalAccessException e){
		} catch (IllegalArgumentException e){
		} catch (InvocationTargetException e ){
		}
		return lon;
	}
	
	public Location getLocation(){
		int latitude = getBaseStationLatitude();
		int longitude = getBaseStationLongitude();
		if( latitude == INVALID_LAT_LON || longitude == INVALID_LAT_LON ){
			Log.i(TAG, "Location is invalid. latitude = " + latitude + ", longitude = " + longitude);
			return null;
		}
		/*
		 3600 / 4 で緯度と経度が求まる理由
		
		Latitude is a decimal number as specified in 3GPP2 C.S0005-A v6.0.It is represented 
		in units of 0.25 seconds and ranges from -1296000 to 1296000, both values inclusive
		 (corresponding to a range of -90 to +90 degrees). Integer.MAX_VALUE is considered invalid value.

		Longitude is a decimal number as specified in 3GPP2 C.S0005-A v6.0. It is represented
		in units of 0.25 seconds and ranges from -2592000 to 2592000, both values inclusive
		(corresponding to a range of -180 to +180 degrees). Integer.MAX_VALUE is considered invalid value.
		 */
		double degLatitude = (float) latitude / 3600 / 4;
		double degLongitude = (float) longitude / 3600 / 4;
		
		// (+/-0, +/-0) is not a valid location (in the Indian ocean)
		if (Math.abs(degLatitude) < 0.1 || Math.abs(degLongitude) < 0.1) {
			return null;
		}
		
		long time = new Date().getTime();
		Location result = new Location(PSEUDO_NAME_AS_LOCATION_PROVIDER);
		result.setLatitude(degLatitude);
		result.setLongitude(degLongitude);
		result.setTime(time);
		result.setAccuracy(PSEUDO_ACCURACY);
		return result;
	}
}