/**
 * 
 */
package jp.colopl;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;

import com.github.droidfu.DroidFuApplication;


public class ColoplApplication extends DroidFuApplication {

	
	public int getVersionCode(){
		int versionCode = 0;
		String packegeName = getPackageName();
		try {
			versionCode = getPackageManager().getPackageInfo(packegeName, PackageManager.GET_META_DATA).versionCode;
		} catch (NameNotFoundException e) {
		}
		return versionCode;
	}


	/**
	 * デバイスがエミュレーターかどうかを判定
	 * 
	 * @return true if the current device is an emulator and false otherwise
	 */
	public static boolean isEmulator() {
		return (Build.PRODUCT.equals("sdk") || Build.PRODUCT
				.equals("google_sdk"));
	}

	/**
	 * ネットワークに接続されているかどうかをboolで返す
	 * 
	 * @return true if network is connected and false otherwise
	 */
	public boolean networkIsConnected() {
		ConnectivityManager con = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo net = con.getActiveNetworkInfo();
		return (net != null && net.isConnected());
	}
	
}
