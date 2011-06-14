package jp.colopl.locationtester2;

import android.location.Location;

public interface ColoplPhoneStateListenerCallback {
	abstract public void onCellLocationChanged( Location location );

	public abstract void onOtherThanCdmaCellLocationGiven(
			ColoplPhoneStateListener coloplPhoneStateListener);
}
