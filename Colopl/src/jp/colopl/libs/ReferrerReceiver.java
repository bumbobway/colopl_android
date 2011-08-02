package jp.colopl.libs;

import java.net.URLDecoder;
import jp.colopl.ColoplApplication;
import jp.colopl.config.Config;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;


public class ReferrerReceiver extends BroadcastReceiver {

	private static final String TAG = "ReferrerReceiver";
	 
	@Override
	public void onReceive(Context context, Intent intent) {
		// get referrer
		String referrer = intent.getStringExtra("referrer");
		if( TextUtils.isEmpty(referrer) ){
			return;
		}
		
		String decodedReferrer = URLDecoder.decode( referrer );
		if( TextUtils.isEmpty(decodedReferrer) ){
			return;
		}
		
		String filteredReferrer = filterReferrer(decodedReferrer, "clp_");

		Config config = ((ColoplApplication) context.getApplicationContext()).getConfig();
		config.setReferrerAtInstalled(filteredReferrer);
		
//		Log.d(TAG, String.format("referrer: %s", referrer));
//		Log.d(TAG, String.format("decodedReferrer: %s", decodedReferrer));
//		Log.d(TAG, String.format("filteredReferrer: %s", filteredReferrer));
		
	}
 

	private String filterReferrer(String referrer, String prefix){
		String[] keyValues = referrer.split("&");
		if( keyValues == null ){
			return null;
		}

		StringBuilder result = new StringBuilder();
		for( String kv : keyValues ){
			String[] pair = kv.split("=", 2);
			if( pair == null || pair.length != 2 ){
				continue;
			}
			String key = pair[0];
			if( ! key.startsWith(prefix) ){
				continue;
			}
			if( result.length() != 0 ){
				result.append("&");
			}
			result.append(kv);
		}
		return result.toString();
	}
}

