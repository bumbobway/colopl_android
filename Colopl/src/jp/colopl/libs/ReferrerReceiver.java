package jp.colopl.libs;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.TreeMap;

import jp.colopl.ColoplApplication;
import jp.colopl.config.Config;
import jp.colopl.util.Crypto;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;


public class ReferrerReceiver extends BroadcastReceiver {

	private static final String TAG = "ReferrerReceiver";
	 
	private jp.HAKARU.android.InstallReceiver mHKR_InstallReceiver;
	
	public void ReferrerReceiver(){
		mHKR_InstallReceiver = new jp.HAKARU.android.InstallReceiver();
	}
	
	@Override
	public void onReceive(Context context, Intent intent) {
		
		mHKR_InstallReceiver.onReceive(context, intent);
		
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
		if( TextUtils.isEmpty(filteredReferrer) ){
			return;
		}

		Config config = ((ColoplApplication) context.getApplicationContext()).getConfig();
		

		config.setReferrerAtInstalled(filteredReferrer);

		/*

		String hash = null;
		try {
			hash = Crypto.getMD5withSalt(filteredReferrer, config.getCookieMD5Salt());
		} catch (Exception e) {
			e.printStackTrace();
			return;
		}

		String filteredReferrerWithHash = filteredReferrer + "&" + config.getCookieCheckSumKey() + "=" + hash;
		try {
			filteredReferrerWithHash = URLEncoder.encode(filteredReferrerWithHash, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
			return;
		}
		config.setReferrerAtInstalled(filteredReferrerWithHash);
		*/
		
//		Log.d(TAG, String.format("referrer: %s", referrer));
//		Log.d(TAG, String.format("decodedReferrer: %s", decodedReferrer));
//		Log.d(TAG, String.format("filteredReferrer: %s", filteredReferrer));
//		Log.d(TAG, String.format("raw: %s", raw));
//		Log.d(TAG, String.format("filteredReferrerWithHash: %s", filteredReferrerWithHash));
		
	}
 

	// prefix で始まるパラメータのみ利用し、かつ、キー順にソートしなおす
	private String filterReferrer(String referrer, String prefix){
		String[] keyValues = referrer.split("&");
		if( keyValues == null ){
			return null;
		}

		StringBuilder result = new StringBuilder();
		TreeMap<String, String> map = new TreeMap<String, String>(); 
		for( String kv : keyValues ){
			String[] pair = kv.split("=", 2);
			if( pair == null || pair.length != 2 ){
				continue;
			}
			String rawKey = pair[0];
			String key = rawKey;
			if( rawKey.startsWith(prefix) ){
				key = rawKey.substring(prefix.length());
			}
			map.put(key, pair[1]);
		}

		for(String key: map.keySet()){
			if( result.length() != 0 ){
				result.append("&");
			}
			result.append(key).append("=").append(map.get(key));
		}
		return result.toString();
	}
}

