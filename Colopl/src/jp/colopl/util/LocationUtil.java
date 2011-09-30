package jp.colopl.util;

import java.util.HashMap;
import java.util.List;

import jp.colopl.api.docomo.DoCoMoAPI;
import jp.colopl.libs.CdmaCellLocationRef;
import jp.colopl.overlay.PinItemizedOverlay;

import android.location.Location;
import android.location.LocationManager;

public class LocationUtil {
	
	public static final float THRESHOLD_ACCURACY_TO_STOP = 60.0f;

	// 位置登録に充分な精度を持っていれば true を返す
	public static boolean hasEnoughAccuracy(Location location){
		return location != null && location.hasAccuracy() && location.getAccuracy() <= THRESHOLD_ACCURACY_TO_STOP;
	}

	public static boolean isSuitableForAutoRegister(Location location){
		if( location == null ){
			return false;
		}
		String provider = location.getProvider();
		if( provider == null ){
			return false;
		}
		if( provider.equals(LocationManager.GPS_PROVIDER)
				|| provider.equals(CdmaCellLocationRef.PSEUDO_NAME_AS_LOCATION_PROVIDER)
				|| provider.equals(DoCoMoAPI.PSEUDO_NAME_AS_LOCATION_PROVIDER) ) {
			return true;
		}
		return false;
	}
	
	// 精度が一番良い location を返す
	public static Location getMostAccurateLocation(HashMap<String, Location> locations){
		float most = Float.MAX_VALUE;
		Location result = null;
		for (Location loc : locations.values() ) {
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
	
	/**
	 * プロバイダが GPS だったら true を返す
	 * @param location
	 * @return
	 */
	public static boolean isGpsProvider(Location location) {
		String provider = location.getProvider();
		if( provider == null ){
			return false;
		}
		if( provider.equals(LocationManager.GPS_PROVIDER) ) {
			return true;
		}
		return false;
	}
	
	/**
	 * 基地局ベースの位置情報であれば true を返す
	 * @param location
	 * @return provider が DoCoMoAPI.PSEUDO_NAME_AS_LOCATION_PROVIDER か CdmaCellLocationRef.PSEUDO_NAME_AS_LOCATION_PROVIDER のときに true
	 */
	public static boolean isCellbasedLocation(Location location) {
		String provider = location.getProvider();
		return isCellbasedLocation(provider);
	}

	/**
	 * 基地局ベースのプロバイダであれば true を返す
	 * @param provider 
	 * @return provider が DoCoMoAPI.PSEUDO_NAME_AS_LOCATION_PROVIDER か CdmaCellLocationRef.PSEUDO_NAME_AS_LOCATION_PROVIDER のときに true
	 */
	public static boolean isCellbasedLocation(String provider) {
		if( provider == null ){
			return false;
		}
		if( provider.equals(DoCoMoAPI.PSEUDO_NAME_AS_LOCATION_PROVIDER) || provider.equals(CdmaCellLocationRef.PSEUDO_NAME_AS_LOCATION_PROVIDER) ){
			return true;
		}
		return false;
	}
	
	/**
	 * @param location
	 * @return プロバイダが GPS かネットワークの時は true
	 */
	public static boolean isLocationProviderIsGpsOrNetwork(Location location) {
		String provider = location.getProvider();
		return isLocationProviderIsGpsOrNetwork(provider);
	}

	/**
	 * @param provider
	 * @return provider GPS かネットワークの時は true
	 */
	public static boolean isLocationProviderIsGpsOrNetwork(String provider) {
		if( provider == null ){
			return false;
		}
		if( provider.equals(LocationManager.GPS_PROVIDER) || provider.equals(LocationManager.NETWORK_PROVIDER) ){
			return true;
		}
		return false;
	}
	
	/**
	 * 時刻によらず２つの位置情報の緯度と経度（と精度）がすべて同じ値かどうか
	 * @param locA
	 * @param locB
	 * @param checkAccuracy 精度も一致する必要があれば true
	 * @return 緯度と経度の両方ともに同じ値であれば true, ただし checkAccuracy が true のときは精度も同じ値であることが必要。
	 */
	public static boolean isSameLatLon(Location locA, Location locB, boolean checkAccuracy) {
		if( locA == null || locB == null ){
			return false;
		}
		double latA = locA.getLatitude();
		double latB = locB.getLatitude();
		if( latA != latB ){
			return false;
		}
		double lonA = locA.getLongitude();
		double lonB = locB.getLongitude();
		if( lonA != lonB ){
			return false;
		}
		if( checkAccuracy ){
			if( ! locA.hasAccuracy() || ! locB.hasAccuracy() ){
				return false;
			}
			double accA = locA.getAccuracy();
			double accB = locB.getAccuracy();
			if( accA != accB ){
				return false;
			}
		}
		return true;
	}
	
}
