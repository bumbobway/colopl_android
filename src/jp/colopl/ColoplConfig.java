package jp.colopl;

import org.json.JSONObject;

// 設定保持クラス
public class ColoplConfig {
	// URL
	public static class url {
		final public static String settings = "http://tomo.colopl.jp/s/c/smartphone/api/settings.json";
		public static String top, signedIn, checkInToken, checkIn, signUpToken, signUp, changeDevice;
	}
	// Cookie
	public static class cookie {
		public static String name, domain, path;
	}
	// 暗号化
	public static class crypto {
		// AES暗号に利用するキー（サーバーと共通）
		final public static String key = "0lqGTyfyK9I2kv5.YWnSYvcywHLbZbzJ";
	}
	// HTTPタイムアウト
	public static class httpTimeout { // ミリ秒
		// 接続
		public static int connect = 10000; 
		// 読み込み
		public static int read    = 10000;
	}

	/**
	 * 引数の設定情報をstatic fieldにセット
	 * 
	 * @param サーバーから取得したJSONObject形式の設定情報
	 */
	public static boolean setConfig(JSONObject settings) {
		try {
			JSONObject cookie = settings.getJSONObject("cookie");
			if (cookie != null) {
				ColoplConfig.cookie.name   = cookie.getString("name");
				ColoplConfig.cookie.domain = cookie.getString("domain");
				ColoplConfig.cookie.path   = cookie.getString("path");
			}
			JSONObject url = settings.getJSONObject("url");
			if (url != null) {
				ColoplConfig.url.top          = url.getString("top");
				ColoplConfig.url.signedIn     = url.getString("signedIn");
				ColoplConfig.url.checkInToken = url.getString("checkInToken");
				ColoplConfig.url.checkIn      = url.getString("checkIn");
				ColoplConfig.url.signUpToken  = url.getString("signUpToken");
				ColoplConfig.url.signUp	      = url.getString("signUp");
				ColoplConfig.url.changeDevice = url.getString("changeDevice");
			}
		} catch (Exception e) {
			return false;
		}
		return true;
	}
}
