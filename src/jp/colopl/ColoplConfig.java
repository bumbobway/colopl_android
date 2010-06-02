package jp.colopl;

import org.json.JSONObject;

// 設定保持クラス
public class ColoplConfig {
	// URL
	public static class url {
		final public static String settings = "http://tomo.colopl.jp/s/c/smartphone/api/settings.json";
		public static String top, signedIn, signInToken, signIn, signUpToken, signUp, checkInToken, checkIn, changeDevice;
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
	 * 引数の設定情報をフィールドにセット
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
				String[] fields = {"top", "signedIn", "signInToken", "signIn", "signUpToken", "signUp", "checkInToken", "checkIn", "changeDevice"};
				Class cls = ColoplConfig.url.class;
				for (int i=0; i<fields.length; i++) {
					cls.getField(fields[i]).set(cls, url.getString(fields[i]));
				}
			}
		} catch (Exception e) {
			return false;
		}
		return true;
	}
}
