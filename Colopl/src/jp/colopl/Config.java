package jp.colopl;

import org.json.JSONObject;

// 設定保持クラス
public class Config {
	public static boolean debuggable = false;

	// Activity ID
	public static final int ACTIVITY_ID_SIGN_IN			= 1;
	public static final int ACTIVITY_ID_SIGN_UP			= 2;
	public static final int ACTIVITY_ID_CHANGE_DEVICE	= 3;
	public static final int ACTIVITY_ID_CREATE_COLONY	= 4;
	
	// 設定の初期化が行われたか否か
	public static boolean isConfigured = false;
	
	// アプリが動作する最低限のバージョン
	public static int minimumVersion;
	// URL
	public static class url {
		// 設定情報を取得するURL
		public static final String settings = "http://colopl.jp/s/c/smartphone/api/settings.json";
		// エラー情報の送り先
		public static final String sendError = "http://colopl.jp/s/c/smartphone/api/cliant/error";
		// サーバーから取得したURLをセット
		public static String top, main, hood, special, setting, market, board, link, help, join,
			getColony, 	signIn, signUp, captcha, checkIn, checkInLink, isValidTicket, terms,
			changeDeviceStartsWith, changeDeviceWithSettings, changeDeviceWithoutSettings;
	}
	// Session
	public static class session {
		// セッションキーの名前
		public static String name;
	}
	// Cookie
	public static class cookie {
		// クッキーを有効にするドメイン
		public static String domain;
	}
	// validLocation
	public static class validLocation {
		// 許容する位置情報の精度
		public static int accuracy;
		// 許容するタイムスタンプの古さ
		public static int timestamp;
	}
	// checkIn
	public static class checkIn {
		// 位置登録のタイムアウト時間
		public static int timeout;
		// 位置情報取得を待つ時間
		public static int wait;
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
	// Request token
	public static class token {
		// Request tokenのパラメーター名
		public static String name;
		// Tokenをアップデートする間隔
		public static int update;
		// Request tokenの生成
		public static String generate() {
			try {
				return Crypto.encrypt(String.valueOf(System.currentTimeMillis()-Config.time.diff));
			} catch(Exception e) {
				return null;
			}
		}

		// 引数のURLにTokenパラメーターを付与したものを返す
		public static String add(String url) {
			return url += ((url.indexOf("?") == -1) ? "?" : "&")+Config.token.name+"="+Config.token.generate();
		}
	}

	/**
	 * 引数の設定情報をフィールドにセット
	 * 
	 * @param サーバーから取得したJSONObject形式の設定情報
	 */
	public static boolean set(JSONObject settings) {
		try {
			Long time = Long.parseLong(settings.getString("time"));
			if (time < 1278509264436L) return false;
			Config.time.diff = System.currentTimeMillis()-time;

			Config.validLocation.accuracy = Integer.valueOf(settings.getJSONObject("validLocation").getString("accuracy"));
			if (Config.validLocation.accuracy == 0) return false;

			Config.validLocation.timestamp = Integer.valueOf(settings.getJSONObject("validLocation").getString("timestamp"));
			if (Config.validLocation.timestamp == 0) return false;

			Config.checkIn.timeout = Integer.valueOf(settings.getJSONObject("checkIn").getString("timeout"));
			if (Config.checkIn.timeout == 0) return false;

			Config.checkIn.wait = Integer.valueOf(settings.getJSONObject("checkIn").getString("wait"));
			if (Config.checkIn.wait == 0) return false;

			Config.minimumVersion = Integer.valueOf(settings.getString("minimumVersion"));
			if (Config.minimumVersion == 0)  return false;

			Config.token.update = Integer.valueOf(settings.getJSONObject("token").getString("update"));
			if (Config.token.update == 0)  return false;

			Config.session.name  = settings.getJSONObject("session").getString("name");
			Config.token.name    = settings.getJSONObject("token").getString("name");
			Config.cookie.domain = settings.getJSONObject("cookie").getString("domain");
			JSONObject url = settings.getJSONObject("url");
			String[] fields = {
				"top", "main", "hood", "special", "setting", "market", "board", "link", "help", "join",
				"getColony", "signIn", "signUp", "captcha", "checkIn", "checkInLink", "isValidTicket",
				"terms", "changeDeviceStartsWith", "changeDeviceWithSettings", "changeDeviceWithoutSettings"
			};
			Class<?> cls = Config.url.class;
			for (int i=0; i<fields.length; i++) {
				cls.getField(fields[i]).set(cls, url.getString(fields[i]));
			}
			
			isConfigured = true;
			
		} catch (Exception e) {
			return false;
		}
		return true;
	}
}
