package jp.colopl;

import org.json.JSONObject;

// 設定保持クラス
public class ColoplConfig {
	// User
	public static class user {
		// colony id
		public static int id;
		// colony uid
		public static String uid;
		// session cookie value
		public static String cookie;
	}
	// URL
	public static class url {
		// 設定情報を取得するURL
		final public static String settings = "http://tomo.colopl.jp/s/c/smartphone/api/settings.json";
		// サーバーから取得したURLをセット
		public static String home, isValidCookie, getColony, signedIn, signInToken, signIn, signUpToken, signUp, checkInToken, checkIn, changeDevice;
	}
	// Cookie
	public static class cookie {
		// サーバーから取得したCookie情報をセット
		public static String name, domain;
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
			}
			JSONObject url = settings.getJSONObject("url");
			if (url != null) {
				String[] fields = {"home", "isValidCookie", "getColony", "signedIn", "signInToken", "signIn", "signUpToken", "signUp", "checkInToken", "checkIn", "changeDevice"};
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
