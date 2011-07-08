package jp.colopl.libs.felica;

import com.felicanetworks.mfc.Felica;

import jp.colopl.libs.felica.MobileFelicaClient;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.util.Log;

/**
 * Felicaとの接続(ServiceConnection)を管理するクラス
 * 
 */
public class FelicaServiceConnection implements ServiceConnection {

    private static final FelicaServiceConnection instance = new FelicaServiceConnection();
    private FelicaServiceConnectionCallback callback = null;
    
    private Context context = null;

    /**
     * 接続状態
     */
    private boolean connected = false;

    private FelicaServiceConnection() {

    };

    public static FelicaServiceConnection getInstance() {
        return instance;
    }

    public void setContext(Context context) {

        this.context = context;
    }

    public void setCallback(FelicaServiceConnectionCallback callback){
    	this.callback = callback;
    }
    
    public boolean isConnected(){
    	return connected;
    }
    
    public void connect() throws Exception {

        if (context == null) {
            throw new Exception("connect error:Context is not set.");
        }

        if (connected) {
            // 接続済み
            return;
        }

        Intent intent = new Intent();
        intent.setClass(context, Felica.class);
        if (!context.bindService(intent, this, Context.BIND_AUTO_CREATE)) {
            throw new Exception("connect error:Context#bindService() failed.");
        }
        // 接続状態変更はonServiceConnected()が呼び出されたタイミングで実施
    }

    public void disconnect() throws Exception {

        if (context == null) {
            throw new Exception("connect error:Context is not set.");
        }

        if (!connected) {
        	// 接続されていない
            return;
        }

        context.unbindService(this);

        // 接続状態を解除
        connected = false;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        // Felicaとの接続が確立されたので、Felicaインスタンスを取得する
        Felica felica = ((Felica.LocalBinder)service).getInstance();
        MobileFelicaClient.getInstance().setFelica(felica);
        connected = true;
        if( callback != null ){
        	callback.onFelicaServiceConnected();
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {

        // Felicaの設定解除
        MobileFelicaClient.getInstance().setFelica(null);
        
        connected = false;
        if( callback != null ){
        	callback.onFelicaServiceDisconnected();
        }
    }

}
