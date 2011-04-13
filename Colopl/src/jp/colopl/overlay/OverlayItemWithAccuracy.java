package jp.colopl.overlay;

import com.google.android.maps.GeoPoint;
import com.google.android.maps.OverlayItem;

public class OverlayItemWithAccuracy extends OverlayItem {
	private int mAccuracyRadius;
	
	public OverlayItemWithAccuracy(GeoPoint point, String markerText, String snippet, int AccuracyRadius) {
		super(point, markerText, snippet);
		mAccuracyRadius = AccuracyRadius;
	}

	public int getAccuracyRadius() {
		return mAccuracyRadius;
	}

}
