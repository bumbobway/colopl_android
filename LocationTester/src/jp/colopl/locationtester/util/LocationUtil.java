package jp.colopl.locationtester.util;

import java.util.List;

import android.location.Location;

public class LocationUtil {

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
}
