package jp.colopl.libs.felica;

import java.util.Date;

import jp.colopl.ColoplApplication;
import jp.colopl.util.Crypto;
import jp.colopl.util.Util;
import android.app.Activity;
import android.os.AsyncTask;
import android.os.Handler;
import android.util.Log;

public class FelicaReadKZSTask extends AsyncTask<String,Integer,Boolean> implements FelicaCallback {

	private static final String TAG ="FelicaReadKZSTask";
	
	public enum Status{
		busy,    // 処理中
		ok,      // 完了
		error,   // エラー
		cancel   // キャンセル
	}

	private Activity activity;
	private Handler handler;
	private FelicaLib felica;
	private Status status;

	private static final int WATCH_DOG_COUNT = 5000; // msec
	private static final int SLEEP_INTERVAL = 100; // msec
	private int watchDogCounter;
	
	public FelicaReadKZSTask(Activity activity, Handler handler){
		this.activity = activity;
		this.handler = handler;
	}
	
	@Override
	protected Boolean doInBackground(String... params) {
		try {
			status = Status.busy;
			felica = new FelicaLib(activity, handler);
			String versionCode = felica.getMFCVersion();
			if( versionCode == null ){
				Log.d(TAG, "Non-felica device.");
				return Boolean.FALSE;
			}
			felica.openFelicaClient(this);
			watchDogCounter = WATCH_DOG_COUNT;
			while (status == Status.busy) {
				watchDogCounter -= SLEEP_INTERVAL;
				if( isCancelled() || watchDogCounter < 0 ){
					status = isCancelled() ? Status.cancel : Status.error;
					felica.closeFelicaAndDisconnectService();
					Log.e(TAG, "doInBackground: canceled");
					break;
				}
				Thread.sleep(SLEEP_INTERVAL);
			}
		} catch (InterruptedException e) {
			Log.e(TAG, "doInBackground: Exception:" + e.toString());
			return Boolean.FALSE;
		}
		
		return status == Status.ok;
	}

	@Override
	public void successOpenFelica(FelicaLib felicaLib, MobileFelicaClient mfc) {
		String kazasuID = felicaLib.readKZSId();
		String IDm = felicaLib.getIDm();
		felicaLib.closeFelicaAndDisconnectService();
		if( kazasuID != null && IDm != null){
			// IDm と かざすフォルダID を取得できれば日付をカンマ区切りで連結する
			String date = Util.getDateTimeFormat(new Date(), "yyyyMMddHHmmss");
			String raw = new StringBuffer(kazasuID).append(",")
								.append(IDm).append(",")
								.append(date).toString();
			String encrypted = "";
			try {
				encrypted = Crypto.encrypt(kazasuID);
			} catch (Exception e) {
				Log.e(TAG, "failed to encrypt");
				status = Status.error;
				return;
			}
			((ColoplApplication) activity.getApplicationContext()).setFelicaKazasuID(encrypted);
			status = Status.ok;
		}
		else{
			Log.e(TAG, "failed to readKZSId");
			status = Status.error;
		}
	}

	@Override
	public void failedOpenFelica(FelicaLib felicaLib, int errorType, Exception e) {
		status = Status.error;		
	}

	@Override
	protected void onPostExecute (Boolean result){
		Log.d(TAG, "onPostExecute: result = " + result );
		if( result == false ) {
			return;
		}
		else {
		}
	}

}
