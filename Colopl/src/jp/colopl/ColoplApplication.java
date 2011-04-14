/**
 * 
 */
package jp.colopl;

import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;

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

}
