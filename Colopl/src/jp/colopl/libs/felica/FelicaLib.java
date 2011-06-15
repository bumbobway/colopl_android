package jp.colopl.libs.felica;

import com.felicanetworks.mfc.AppInfo;
import com.felicanetworks.mfc.Felica;
import com.felicanetworks.mfc.FelicaEventListener;
import com.felicanetworks.mfc.FelicaException;

import jp.colopl.R;
import jp.colopl.dialog.ErrorDialogBuilder;
import jp.colopl.util.Util;
import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;

public class FelicaLib implements FelicaServiceConnectionCallback, MobileFelicaClientCallback {

	private static final String TAG = "FelicaLib";
	
	private static final int ERROR_TYPE_CONNECT_FAILED = 0;   // サービスへの接続エラー
	private static final int ERROR_TYPE_ACTIVATE_ERROR = 1;   // activateFelica の返り値がエラー
	private static final int ERROR_TYPE_ACTIVATE_ERROR2 = 2;  // activateFelica で errorOccured がコールバックされた
	private static final int ERROR_TYPE_OPEN_ERROR = 3;       // mfc の open エラー
	
	private Activity activity;
	private Handler handler;
	private FelicaCallback callback;
	private boolean showDialogOnError = false;
	
	public FelicaLib(Activity activity, Handler handler){
		this.activity = activity;
		this.handler = handler;
	}

	/*----- Felica 機能を利用する クラスから呼ばれることを想定しているメソッド --------*/
	public void openFelicaClient(FelicaCallback callback){
		this.callback = callback;
		connectToFelicaService();
	}
	
	public void closeFelicaClient(){
		closeFelicaAndDisconnectService();
	}
	
	public void setShowDialogOnError(boolean show){
		showDialogOnError = show;
	}
	
	// null が返ればおサイフケータイ非対応
	public String getMFCVersion(){
		String versionCode = null;
		try{
			versionCode = Felica.getMFCVersion(activity);
		} catch (Exception e ){
		}
		return versionCode;
	}
	
	/*----- Felica サービスとの接続を制御するメソッド -----------------------------*/
	
	// Felica サービスへの接続する。接続に成功すると、onFelicaServiceConnected が実行される。
	public void connectToFelicaService(){
		final FelicaServiceConnection felicaConnection = FelicaServiceConnection.getInstance();
		if( felicaConnection.isConnected() ){
			Log.d(TAG, "already connected.");
			// すでに service に接続済みの場合は明示的に onFelicaServiceConnected を呼ぶ
			onFelicaServiceConnected();
			return;
		}
		boolean connected = false;
		try {
			// FelicaService への接続
			felicaConnection.setContext(activity.getApplicationContext());
			felicaConnection.setCallback(this);
			felicaConnection.connect();
			connected = true;
		} catch (Exception e) { 
			Log.e(TAG,e.toString());
			// 接続要求に失敗した場合、エラーメッセージを表示して終了
			if( showDialogOnError && activity != null && handler != null ){
				handler.post( ErrorDialogBuilder.generateRunnable( activity, R.string.felica_dialog_title_connect_error, R.string.felica_dialog_message_connect_error) );
			}
			if( callback != null ){
				callback.failedOpenFelica(this, ERROR_TYPE_CONNECT_FAILED, e);
			}
		} finally {
			if (!connected) {
				try {
					felicaConnection.disconnect();
				} catch (Exception e) { 
					// 無視する
				}    
			}    
		}    
	}

	// Felica サービスへの接続断。接続断に成功すると onFelicaServiceDisconnected が呼ばれる。
	public void disconnectFelicaService(){
		try {
			final FelicaServiceConnection felicaConnection = FelicaServiceConnection.getInstance();
			felicaConnection.disconnect(); 
		} catch (Exception e) {
			Log.e(TAG,e.toString());
		}
		Log.d(TAG, "disconnectFelicaService done");

	}
	
	
	
	/*----- FelicaServiceConnectin からのコールバック -------------------*/
	
	@Override
	public void onFelicaServiceConnected() {
		Log.d(TAG, "onFelicaServiceConnected"); 
		MobileFelicaClient mfc = MobileFelicaClient.getInstance();
		mfc.setCallback(this);
		int result = mfc.activateFelica(); // activate の結果で successActivateFelica か failedActivateFelica がコールバックされる
		if( result == MobileFelicaClient.ACTIVATE_ERROR ){
			Log.e(TAG, "activate error.");
			// TODO お持ちの端末がおサイフケータイ対応であることを確認してください、のダイアログ
			if( showDialogOnError && activity != null && handler != null ){
				handler.post(ErrorDialogBuilder.generateRunnable(activity, R.string.felica_dialog_title_activate_error, R.string.felica_dialog_msg_activate_error));
			}
			if( callback != null ){
				callback.failedOpenFelica(this, ERROR_TYPE_ACTIVATE_ERROR, null);
			}
			disconnectFelicaService();
		}
		else if( result == MobileFelicaClient.ACTIVATE_ALREADY ){
			// すでに activate 済みの場合は明示的に successActivateFelica を呼ぶ
			Log.d(TAG, "already activated.");
			successActivateFelica();
		}
	}

	@Override
	public void onFelicaServiceDisconnected() {
		Log.d(TAG, "onFelicaServiceDisconnected");
	}

	
	
	/*----- MobileFelicaClient からのコールバック -------------------*/
	
	@Override
	public void successActivateFelica() {
		final MobileFelicaClient mfc = MobileFelicaClient.getInstance();
		try{
			mfc.open();
		} catch ( Exception e ){
			if( showDialogOnError && activity != null && handler != null ){
				boolean isChipNotFormattingError = ( (e instanceof FelicaException) && (((FelicaException) e).getType() == FelicaException.TYPE_NOT_IC_CHIP_FORMATTING) );
				String title = activity.getString(R.string.felica_dialog_title_open_error);
				String message = activity.getString( isChipNotFormattingError ? R.string.felica_dialog_msg_open_error_not_formatting
														: R.string.felica_dialog_msg_open_error );
				handler.post(ErrorDialogBuilder.generateRunnable(activity, title, message));
			}
        	if( callback != null ){
    			if( callback != null ){
    				callback.failedOpenFelica(this, ERROR_TYPE_OPEN_ERROR, null);
    			}
        		closeFelicaAndDisconnectService();
        	}
        	else{
        		closeFelicaAndDisconnectService();
        	}
        	return;

		}

		if( callback != null ){
			// callback が 存在する時は closeFelicaAndDisconnectService を行うのは callback の責任
			callback.successOpenFelica(this, mfc);
		}
		else{
			closeFelicaAndDisconnectService();
		}
	}

	@Override
	public void failActivateFelica(int id, String msg, AppInfo otherAppInfo) {
		if( showDialogOnError && activity != null && handler != null ){
			String title = activity.getString(R.string.felica_dialog_title_activate_error);
			String message = activity.getString(
							id == FelicaEventListener.TYPE_USED_BY_OTHER_APP ? R.string.felica_dialog_msg_activate_callback_error_otherapp
									: id == FelicaEventListener.TYPE_HTTP_ERROR ? R.string.felica_dialog_msg_activate_callback_error_http
									: R.string.felica_dialog_msg_activate_callback_error );
			handler.post(ErrorDialogBuilder.generateRunnable(activity, title, message));
		}
		if( callback != null ){
			callback.failedOpenFelica(this, ERROR_TYPE_ACTIVATE_ERROR2, null);
		}
		disconnectFelicaService();
	    return;
	}

	/*---- Felica ライブラリの接続を切断し、チップを inactivate して Felica 関連機能を完全に OFF にする ------------*/
	public void closeFelicaAndDisconnectService(){
		MobileFelicaClient mfc = MobileFelicaClient.getInstance();
		if( mfc != null ){
			mfc.close();
			Log.d(TAG, "close mfc");
			mfc.inactivateFelica();
		}
		disconnectFelicaService();
	}

	public String getIDm() {
		MobileFelicaClient mfc = MobileFelicaClient.getInstance();
		byte[] result = null;
		if( mfc != null ){
			result = mfc.getIDm();
		}
		result = new byte[]{(byte)0x01,(byte)0x0a,(byte)0xfa};
		return result == null ? null : Util.asHex(result);
	}
	
	public String readKZSId() {
		// TODO: read kazasu id;
		byte[] result = new byte[]{0x01, 0x02, 0x03, 0x04, 0x05};
		return result == null ? null : Util.asHex(result);
	}

	public boolean pushToSendIntent(Intent intent){
		MobileFelicaClient mfc = MobileFelicaClient.getInstance();
		boolean result = false;
		if( mfc != null ){
			result = mfc.pushToSendIntent(intent);
		}
		return result;
	}

}
