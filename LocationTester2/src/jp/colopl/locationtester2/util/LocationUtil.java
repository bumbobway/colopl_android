package jp.colopl.locationtester2.util;

import java.util.Date;
import java.util.List;

import android.location.Location;

public class LocationUtil {

	public static final float THRESHOLD_ACCURACY_TO_STOP = 30.0f;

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
	
	public static String toString(Location location){
		return "緯度: " + location.getLatitude() + ", 経度: " + location.getLongitude()
				+ "\n精度: " + location.getAccuracy() + "m"
				+ "\n日時: " + (new Date(location.getTime()))
				+ "\n種別: " + location.getProvider();
	}
}
