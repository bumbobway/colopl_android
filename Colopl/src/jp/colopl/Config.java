package jp.colopl;

import org.json.JSONObject;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

// 設定保持クラス
public class Config {
	public static boolean debuggable = false;
	
	// アプリが動作する最低限のバージョン
	public static int getMinimumVersion(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("minimumVersion", 0);
	}
	
	// セッションキーの名前
	public static String getSessionName(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("sessionName", null);
	}
	
	// クッキーを有効にするドメイン
	public static String getCookieDomain(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("cookieDomain", null);
	}
	
	// 許容する位置情報の精度
	public static int getValidLocationAccuracy(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("validLocationAccuracy", 0);
	}
	
	// 許容するタイムスタンプの古さ
	public static int getValidLocationTimestamp(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("validLocationTimestamp", 0);
	}
	
	// 位置登録のタイムアウト時間
	public static int getCheckInTimeout(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("checkInTimeout", 0);
	}
	
	// 位置情報取得を待つ時間
	public static int getCheckInWait(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("checkInWait", 0);
	}
	
	// Request tokenのパラメーター名
	public static String getTokenName(Context context) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("tokenName", null);
	}
	
	// Request tokenの生成
	public static String generateToken() {
		try {
			return Crypto.encrypt(String.valueOf(System.currentTimeMillis()));
		} catch(Exception e) {
			return null;
		}
	}
	
	// 引数のURLにTokenパラメーターを付与したものを返す
	public static String addToken(Context context, String url) {
		return url += ((url.indexOf("?") == -1) ? "?" : "&") + getTokenName(context) + "=" + Config.generateToken();
	}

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
	
	/**
	 * 引数の設定情報をフィールドにセット
	 * 
	 * @param サーバーから取得したJSONObject形式の設定情報
	 */
	public static boolean set(Context context, JSONObject settings) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		try {
			Long time = Long.parseLong(settings.getString("time"));
			if (time < 1278509264436L) return false;

			prefs.edit().putInt("validLocationAccuracy", Integer.valueOf(settings.getJSONObject("validLocation").getString("accuracy")));

			prefs.edit().putInt("validLocationTimestamp", Integer.valueOf(settings.getJSONObject("validLocation").getString("timestamp")));

			prefs.edit().putInt("checkInTimeout", Integer.valueOf(settings.getJSONObject("checkIn").getString("timeout")));
			
			prefs.edit().putInt("checkInWait", Integer.valueOf(settings.getJSONObject("checkIn").getString("wait")));

			prefs.edit().putInt("minimumVersion", Integer.valueOf(settings.getString("minimumVersion")));

			prefs.edit().putString("sessionName", settings.getJSONObject("session").getString("name"));
			prefs.edit().putString("tokenName", settings.getJSONObject("token").getString("name"));
			prefs.edit().putString("cookieDomain", settings.getJSONObject("cookie").getString("domain"));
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
			
		} catch (Exception e) {
			return false;
		}
		return true;
	}
}
