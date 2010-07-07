package jp.colopl;

import org.json.JSONObject;

// 設定保持クラス
public class Config {
	// URL
	public static class url {
		// 設定情報を取得するURL
		final public static String settings = "http://tomo.colopl.jp/s/c/smartphone/api/settings.json";
		// サーバーから取得したURLをセット
		public static String home, isValidCookie, getColony, signedIn, signIn, signUp,
			checkIn, isValidTicket, changeDeviceWithSettings, changeDeviceWithoutSettings;
	}
	// Cookie
	public static class cookie {
		// サーバーから取得したCookie情報をセット
		public static String name, domain;
	}
	// HTTPタイムアウト (ミリ秒)
	public static class httpTimeout {
		// 接続
		public static int connect = 10000; 
		// 読み込み
		public static int read    = 10000;
	}
	public static class time {
		// サーバーとの時差
		public static Long diff = 0L;
	}

	/**
	 * 引数の設定情報をフィールドにセット
	 * 
	 * @param サーバーから取得したJSONObject形式の設定情報
	 */
	public static boolean setConfig(JSONObject settings) {
		try {
			Long time = Long.parseLong(settings.getString("time"));
			if (time < 1278509264436L) return false;
			Config.time.diff = System.currentTimeMillis()-time;

			JSONObject cookie = settings.getJSONObject("cookie");
			if (cookie != null) {
				Config.cookie.name   = cookie.getString("name");
				Config.cookie.domain = cookie.getString("domain");
			}
			JSONObject url = settings.getJSONObject("url");
			if (url != null) {
				String[] fields = {"home", "isValidCookie", "getColony", "signedIn", "signIn", "signUp", "checkIn",
								   "isValidTicket", "changeDeviceWithSettings", "changeDeviceWithoutSettings"};
				Class<?> cls = Config.url.class;
				for (int i=0; i<fields.length; i++) {
					cls.getField(fields[i]).set(cls, url.getString(fields[i]));
				}
			}
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	/**
	 * URLにコロプラサーバーでアプリ認証を行う為のパラメーターを付与する
	 * 
	 * @param url URL
	 * @return パラメーターを付与したURL
	 */
	public static String addUrlParameters(String url) {
		String time = "";
		try {
			time = String.valueOf(System.currentTimeMillis()-Config.time.diff);
			time = Crypto.getInstance().encrypt(time);
		} catch(Exception e) {
			// unexpected
		}
		return url += ((url.indexOf("?") == -1) ? "?" : "&") + "smartphoneRequest=" + time;
	}
}
