package jp.colopl.libs;

import android.location.Location;

public interface ColoplCellLocationListenerCallback {
	public void receiveSuccessCdmaCellLocation(ColoplCellLocationListener listener, Location location);
	public void receiveFailedCdmaCellLocation(ColoplCellLocationListener listener);
}
