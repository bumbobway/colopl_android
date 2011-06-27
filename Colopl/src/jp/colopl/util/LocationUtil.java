package jp.colopl.util;

import java.util.List;

import jp.colopl.libs.CdmaCellLocationRef;
import jp.colopl.overlay.PinItemizedOverlay;

import android.location.Location;

public class LocationUtil {
	
	public static final float THRESHOLD_ACCURACY_TO_STOP = 60.0f;

	// 位置登録に充分な精度を持っていれば true を返す
	public static boolean hasEnoughAccuracy(Location location){
		return location != null && location.hasAccuracy() && location.getAccuracy() <= THRESHOLD_ACCURACY_TO_STOP;
	}

	// 精度が一番良い location を返す
	public static Location getMostAccurateLocation(List<Location> locations){
		float most = Float.MAX_VALUE;
		Location result = null;
		for (Location loc : locations) {
			if( result == null ){ // ひとつ目のデータはキープ
				result = loc;
				continue;
			}
			if( ! loc.hasAccuracy() ){ // 2つめ以降のデータで精度を持たないデータはパス
				continue;
			}
			float nowAccuracy = loc.getAccuracy();
			if( nowAccuracy < most ){ // より高精度の情報があれば更新
				most = nowAccuracy;
				result = loc;
			}
		}
		return result;
	}

	// 暗号化された位置情報の文字列を返す
	public static String getEncryptedLocations(List<Location> locations) {
		if (locations.size() == 0) {
			return null;
		}
		String json = "[";
		for (Location loc : locations) {
			json = json.concat("{\"coords\" : { \"accuracy\": ");
			json = json.concat(String.valueOf(loc.getAccuracy()));
			json = json.concat(", \"altitude\": ");
			json = json.concat(String.valueOf(loc.getAltitude()));
			json = json.concat(", \"altitudeAccuracy\": null, \"heading\": ");
			json = json.concat(String.valueOf(loc.getBearing()));
			json = json.concat(", \"latitude\": ");
			json = json.concat(String.valueOf(loc.getLatitude()));
			json = json.concat(", \"longitude\": ");
			json = json.concat(String.valueOf(loc.getLongitude()));
			json = json.concat(", \"speed\": ");
			json = json.concat(String.valueOf(loc.getSpeed()));
			json = json.concat(" }, \"timestamp\": ");
			json = json.concat(String.valueOf(loc.getTime()));
			json = json.concat("},");
		}
		json = json.substring(0, json.length() - 1);
		json = json.concat("]");
		String encrypted = "";
		try {
			encrypted = Crypto.encrypt(json);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return encrypted;
	}

	public static int getAccuracyForPin(Location location) {
		int accuracy = 0;
		if( location != null && location.hasAccuracy() ){
			String provider = location.getProvider();
			accuracy = Math.round(
					provider != null && provider.equals(CdmaCellLocationRef.PSEUDO_NAME_AS_LOCATION_PROVIDER)
						? CdmaCellLocationRef.PSEUDO_ACCURACY_FOR_PIN
						: location.getAccuracy()
					);
			if( accuracy < PinItemizedOverlay.ACCURACY_THRESHOLD ){
				accuracy = PinItemizedOverlay.ACCURACY_THRESHOLD;
			}
		}
		return accuracy;
	}
}
