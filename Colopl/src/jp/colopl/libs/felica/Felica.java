package jp.colopl.libs.felica;

import com.felicanetworks.mfc.AppInfo;
import com.felicanetworks.mfc.FelicaEventListener;
import com.felicanetworks.mfc.FelicaException;

import jp.colopl.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.util.Log;

public class Felica implements FelicaServiceConnectionCallback, MobileFelicaClientCallback {

	private static final String TAG = "jp.colopl.libs.Felica";
	
	private Activity activity;
	private Handler handler;
	private FelicaCallback callback;
	private AlertDialog showingDialog;
	
	private class ErrorDialogRunnable implements Runnable{
		String message;
		String title;
		
		public ErrorDialogRunnable(int titleRid, int messageRid){
			this(activity.getString(titleRid), activity.getString(messageRid));
		}
		
		public ErrorDialogRunnable(String title, String message) {
			this.title = title;
			this.message = message;
		}

		@Override
		public void run() {
			if( activity.isFinishing() ){
				return;
			}
			new AlertDialog.Builder(activity)
				.setTitle(title)
				.setIcon(R.drawable.error_dog)
				.setMessage(message)
				.setNeutralButton(R.string.ok, null)
				.show();
		}	
	}
	
	public Felica(Activity activity, Handler handler){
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
	
	
	
	/*----- Felica サービスとの接続を制御するメソッド -----------------------------*/
	
	// Felica サービスへの接続する。接続に成功すると、onFelicaServiceConnected が実行される。
	public void connectToFelicaService(){
		final FelicaServiceConnection felicaConnection = FelicaServiceConnection.getInstance();
		if( felicaConnection.isConnected() ){
			Log.d(TAG, "already connected.");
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
			handler.post(
					new ErrorDialogRunnable(R.string.felica_dialog_title_connect_error,
									R.string.felica_dialog_message_connect_error)
				);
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
			// TODO お持ちの端末がおサイフケータイ対応であることを確認して管際のダイアログ
			handler.post(new ErrorDialogRunnable(R.string.felica_dialog_title_activate_error, R.string.felica_dialog_msg_activate_error));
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
			String title = activity.getString(R.string.felica_dialog_title_open_error);
			String	message = activity.getString(R.string.felica_dialog_msg_open_error_not_formatting);
			handler.post(new ErrorDialogRunnable(title, message));
			mfc.open();
		} catch ( Exception e ){
			String title = activity.getString(R.string.felica_dialog_title_open_error);
			String message;
			if( e instanceof FelicaException && ((FelicaException) e).getType() == FelicaException.TYPE_NOT_IC_CHIP_FORMATTING ) {
				message = activity.getString(R.string.felica_dialog_msg_open_error_not_formatting);
			}
			else {
				message = activity.getString(R.string.felica_dialog_msg_open_error);
			}
			handler.post(new ErrorDialogRunnable(title, message));
			
        	if( callback != null ){
    			// callback が 存在する時は closeFelicaAndDisconnectService を行うのは callback の責任
        		callback.failedOpenFelica(this, mfc, e);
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
		String title = activity.getString(R.string.felica_dialog_title_activate_error);
		String message;
		if( id == FelicaEventListener.TYPE_USED_BY_OTHER_APP ){
			// 他のアプリが Felica を利用中の場合はプロセス名を含んだメッセージを表示する
			message = activity.getString(R.string.felica_dialog_msg_activate_callback_error_otherapp);
		}
		else if( id == FelicaEventListener.TYPE_HTTP_ERROR ){
			message = activity.getString(R.string.felica_dialog_msg_activate_callback_error_http);
		}
		else {
			message = activity.getString(R.string.felica_dialog_msg_activate_callback_error);
		}
		handler.post(new ErrorDialogRunnable(title, message));
		disconnectFelicaService();
	    return;
	}

	/*---- Felica ライブラリの接続を切断し、チップを inactivate して Felica 関連機能を完全に OFF にする ------------*/
	public void closeFelicaAndDisconnectService(){
		MobileFelicaClient mfc = MobileFelicaClient.getInstance();
		mfc.close();
		mfc.inactivateFelica();
		disconnectFelicaService();
	}

}
