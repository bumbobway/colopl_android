package jp.colopl.config;

import jp.colopl.Crypto;

import org.json.JSONObject;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

// 設定保持クラス
public class Config {
	
	public static boolean debuggable = false;
	// 設定情報を取得するURL
	//public static final String URL_SETTINGS = "http://colopl.jp/s/c/smartphone/api/settings.json";
	public static final String URL_SETTINGS = "http://stg.pl.colopl.jp/c/api/app/settings";
	// エラー情報の送り先
	public static final String URL_SEND_ERROR = "http://colopl.jp/s/c/smartphone/api/cliant/error";
	
	private Context context;
	
	private Colony colony;
	
	private Session session;
	
	public Config(Context context) {
		this.context = context;
		colony = new Colony(context);
		session = new Session(context);
	}
	
	public Colony getColony() {
		return colony;
	}
	
	public Session getSession() {
		return session;
	}
	
	// アプリが動作する最低限のバージョン
	public int getMinimumVersion() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("minimumVersion", 0);
	}
	
	// クッキーを有効にするドメイン
	public String getCookieDomain() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("cookieDomain", null);
	}
	
	// 許容する位置情報の精度
	public int getValidLocationAccuracy() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("validLocationAccuracy", 0);
	}
	
	// 許容するタイムスタンプの古さ
	public int getValidLocationTimestamp() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("validLocationTimestamp", 0);
	}
	
	// 位置登録のタイムアウト時間
	public int getCheckInTimeout() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("checkInTimeout", 0);
	}
	
	// 位置情報取得を待つ時間
	public int getCheckInWait() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("checkInWait", 0);
	}
	
	// Request tokenのパラメーター名
	public String getTokenName() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("tokenName", null);
	}
	
	// Request tokenの生成
	public String generateToken() {
		try {
			return Crypto.encrypt(String.valueOf(System.currentTimeMillis()));
		} catch(Exception e) {
			return null;
		}
	}
	
	public String getTokenResponseHeaderName() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("tokenResponseHeaderName", null);
	}
	
	public String getAndroidTokenCookieName() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("androidTokenCookieName", null);
	}
	
	
	public String getStartUrl() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("startUrl", null);	
	}	
	
	public String getMulticastCheckinPostUrl() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("multicastCheckinPostUrl", null);	
	}	
	
	public String getMulticastCheckinUrl() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("multicastCheckinUrl", null);	
	}	
	
	public String getSingleCheckinPostUrl() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("singleCheckinPostUrl", null);	
	}
	
	public String getSingleCheckinUrl() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("singleCheckinUrl", null);	
	}
	
	public String getOauthToken() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("oauthToken", null);			
	}
	
	public void setOauthToken(String token) {
		// TODO: Fix this later, we should securely store the OAuth Token
		
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		prefs.edit().putString("oauthToken", token).commit();

		//is03 stg		
		//KNDLTXV7-IU59Ja4vpcwBsfrMe8ztdR27ukN_WymJpbN_ybIAH7mmUdrmSMyjXzoL2EVG2HakAjI9l1Gzr_ex4GQiGfebu_-iLya6uEg0kbCngUFhX9b3Zne91TGDUUxww5TJ8XWV-8
		
		// emulator stg:
		//-ASOwGelQlZ8vUTcZveqNsy4t5NaHcHH9OLZm4FnQik4b70G8tQR8BY8zPmfkPlwL2EVG2HakAjI9l1Gzr_ex4GQiGfebu_-iLya6uEg0kbCngUFhX9b3bwPuO7Ro9uF3sPnK3mv2h4
		
		//
	}
	
	// 引数のURLにTokenパラメーターを付与したものを返す
	private String addToken(String url) {
		return url += ((url.indexOf("?") == -1) ? "?" : "&") + getTokenName() + "=" + generateToken();
	}
	
	public String getUrlOfTop() {
		return addColonyParams(getUrl("top"));
	}
	
	public String getUrlOfMain() {
		return addColonyParams(getUrl("main"));
	}
	
	public String getUrlOfHood() {
		return addColonyParams(getUrl("hood"));
	}
	
	public String getUrlOfSpecial() {
		return addColonyParams(getUrl("special"));
	}
	
	public String getUrlOfSetting() {
		return addColonyParams(getUrl("setting"));
	}
	
	public String getUrlOfMarket() {
		return addColonyParams(getUrl("market"));
	}
	
	public String getUrlOfBoard() {
		return addColonyParams(getUrl("board"));
	}
	
	public String getUrlOfLink() {
		return addColonyParams(getUrl("link"));
	}
	
	public String getUrlOfHelp() {
		return String.format(getUrlOfHelp(), colony.getId(), colony.getUid());
	}
	
	public String getUrlOfJoin() {
		return addToken(getUrl("join"));
	}
	
	public String getUrlOfGetColony() {
		return addToken(getUrl("getColony"));
	}
	
	public String getUrlOfSignIn() {
		return addToken(getUrl("signIn"));
	}
	
	public String getUrlOfSignUp() {
		return addToken(getUrl("signUp"));
	}
	
	public String getUrlOfCaptcha() {
		return getUrl("captcha");
	}
	
	/*public String getUrlOfCheckIn() {
		return addColonyParams(getUrl("checkIn"));
	}
	
	public String getUrlOfCheckInLink() {
		return getUrl("checkInLink");
	}*/
	
	public String getUrlOfSingleCheckIn() {
		return addColonyParams(getUrl("singleCheckinUrl"));
	}
	
	public String getUrlOfSingleCheckInPost() {
		return getUrl("singleCheckinPostUrl");
	}
	
	public String getUrlOfMulticastCheckIn() {
		return addColonyParams(getUrl("multicastCheckinUrl"));
	}
	
	public String getUrlOfMulticastCheckInPost() {
		return getUrl("multicastCheckinPostUrl");
	}
	
	public String getUrlOfIsValidTicket() {
		return addToken(getUrl("isValidTicket"));
	}
	
	public String getUrlOfTerms() {
		return addToken(getUrl("terms"));
	}
	
	public String getUrlOfChangeDeviceStartsWith() {
		return getUrl("changeDeviceStartsWith");
	}
	
	public String getUrlOfChangeDeviceWithSettings() {
		return addToken(getUrl("changeDeviceWithSettings"));
	}
	
	public String getUrlOfChangeDeviceWithoutSettings() {
		return addToken(getUrl("changeDeviceWithoutSettings"));
	}
	
	private String getUrl(String url) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return urlOf(prefs.getString(url, null));
	}
	
	/**
	 * デバッグモードの場合、httpsをhttpに変換したURLを返す
	 * (証明書をチェックしない処理が正常に動作しなかった為。)
	 * 
	 * @param url
	 * @return url
	 */
	private String urlOf(String url) {
		return (Config.debuggable && url.startsWith("https")) ? "http"+url.substring(5) : url;
	}
	
	private String addColonyParams(String url) {
		return url += ((url.indexOf("?") == -1) ? "?" : "&")
			+"id="+String.valueOf(colony.getId())+"&uid="+String.valueOf(colony.getUid());
	}
	
	/**
	 * 引数の設定情報をフィールドにセット
	 * 
	 * @param サーバーから取得したJSONObject形式の設定情報
	 */
	public boolean set(JSONObject settings) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		try {
			Long time = Long.parseLong(settings.getString("time"));
			if (time < 1278509264436L) return false;
			
			// Application validation settings
			prefs.edit().putString("requiredVersionString", settings.getString("requiredVersion")).commit();
			prefs.edit().putString("androidTokenCookieName", settings.getString("androidTokenCookieName")).commit();
			prefs.edit().putString("settingsUriAccessTime", settings.getString("time")).commit();
			prefs.edit().putString("cookieDomain", settings.getString("cookieDomain")).commit();
			
			// Location Checkin specific settings
			prefs.edit().putInt("validLocationAccuracy", Integer.valueOf(settings.getJSONObject("checkinSetting").getString("accuracy"))).commit();
			prefs.edit().putInt("validLocationTimestamp", Integer.valueOf(settings.getJSONObject("checkinSetting").getString("timestamp"))).commit();
			prefs.edit().putInt("checkInTimeout", Integer.valueOf(settings.getJSONObject("checkinSetting").getString("timeout"))).commit();
			prefs.edit().putInt("checkInWait", Integer.valueOf(settings.getJSONObject("checkinSetting").getString("wait"))).commit();

			// URL Settings
			prefs.edit().putString("startUrl", settings.getJSONObject("urlSetting").getString("startUrl")).commit();
			prefs.edit().putString("upgradeUrl", settings.getJSONObject("urlSetting").getString("upgradeUrl")).commit();
			prefs.edit().putString("singleCheckinUrl", settings.getJSONObject("urlSetting").getString("singleCheckinUrl")).commit();
			prefs.edit().putString("singleCheckinPostUrl", settings.getJSONObject("urlSetting").getString("singleCheckinPostUrl")).commit();
			prefs.edit().putString("multicastCheckinUrl", settings.getJSONObject("urlSetting").getString("multicastCheckinUrl")).commit();
			prefs.edit().putString("multicastCheckinPostUrl", settings.getJSONObject("urlSetting").getString("multicastCheckinPostUrl")).commit();
			
		} catch (Exception e) {
			return false;
		}
		return true;
	}
}
