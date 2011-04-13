package jp.colopl.util;

import com.google.android.maps.GeoPoint;

public class GeoPointWithAccuracy {

	public GeoPoint  mGeoPoint;
	public int  mAccuracy;

	public GeoPointWithAccuracy(GeoPoint geoPoint, int accuracy) {
		mGeoPoint = geoPoint;
		mAccuracy = accuracy;
	}
	
}
