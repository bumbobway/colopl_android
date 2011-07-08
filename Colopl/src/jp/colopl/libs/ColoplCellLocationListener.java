package jp.colopl.libs;

import android.content.Context;
import android.location.Location;
import android.telephony.CellLocation;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;


public class ColoplCellLocationListener extends PhoneStateListener {

	public static final int ERROR_TYPE_NO_ERROR = 0;
	public static final int ERROR_TYPE_FAIL_REFLECTION = 1;
	public static final int ERROR_TYPE_NULL_LOCATION = 2;

	private ColoplCellLocationListenerCallback callback = null;
	private int errorType = ERROR_TYPE_NO_ERROR;

	public static void startListenCellLocationChange(Context context, ColoplCellLocationListener listener){
		TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
		telephonyManager.listen(listener, PhoneStateListener.LISTEN_CELL_LOCATION);
	}
	
	public static void stopListenCellLocationChange(Context context, ColoplCellLocationListener listener){
		TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
		telephonyManager.listen(listener, PhoneStateListener.LISTEN_NONE);
	}
	
	public ColoplCellLocationListener(ColoplCellLocationListenerCallback callback){
		super();
		this.callback = callback;
	}
	
	@Override
	public void onCellLocationChanged(CellLocation cellLocation){
		CdmaCellLocationRef cdmaCellLocation = CdmaCellLocationRef.getCastedInstance(cellLocation);
		if( cdmaCellLocation == null ){
			// リフレクション失敗
			if( callback != null ){
				errorType = ERROR_TYPE_FAIL_REFLECTION;
				callback.receiveFailedCdmaCellLocation(this);
			}
			return;
		}
		Location location = cdmaCellLocation.getLocation();
		if( callback != null ){
			if( location == null ){
				errorType = ERROR_TYPE_NULL_LOCATION;
				callback.receiveFailedCdmaCellLocation(this);
			}
			else{
				callback.receiveSuccessCdmaCellLocation(this, location);
			}
		}
	}

	public int getErrorType(){
		return errorType;
	}
}