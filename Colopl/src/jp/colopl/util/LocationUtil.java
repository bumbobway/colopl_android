package jp.colopl.util;

import java.util.Iterator;
import java.util.List;

import android.location.Location;

public class LocationUtil {
	
	// 精度が一番良い location を返す
	static public Location getMostAccurateLocation(List<Location> locations){
		float most = Float.MAX_VALUE;
		Location result = null;
		for (Iterator<Location> it = locations.iterator(); it.hasNext();) {
			Location loc = it.next();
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
