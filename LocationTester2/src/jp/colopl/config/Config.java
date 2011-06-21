package jp.colopl.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;

// 設定保持クラス
public class Config {
	
	public static boolean debuggable = false;
	
	// 設定情報を取得するURL
	public static String URL_SETTINGS = "http://pl.colopl.jp/c/api/app/settings";
	
	private static String PREF_AUTO_REGISTER_SETTING = "autoregister";
	private static String PREF_DIALOG_DOCOMO_API = "dialogdocomo";
	
	private static int WORDING_INDEX_NETWORK = 0; 
	private static int WORDING_INDEX_GPS = 1; 
		
	private Context context;
	
	public Config(Context context) {
		this.context = context;
	}
	
	// アプリが動作する最低限のバージョン
	public int getRequiredVersion() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("requiredVersion", 0);
	}
	
	// クッキーを有効にするドメイン
	public String getCookieDomain() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("cookieDomain", null);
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
	
	public String getAndroidTokenCookieName() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("smartphoneTokenCookieName", null);
	}
	
	// 自動位置登録設定
	public boolean getAutoRegisterSetting() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getBoolean(PREF_AUTO_REGISTER_SETTING, false);
	}
	
	public boolean isAutoRegisterSettingON() {
		return getAutoRegisterSetting();
	}

	// 自動位置登録設定
	public boolean setAutoRegisterSetting(boolean isAutoRegister) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		boolean result = prefs.edit().putBoolean(PREF_AUTO_REGISTER_SETTING, isAutoRegister).commit();
		return result;
	}
	
	public boolean getShowDialogForDoCoMoAPI(){
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getBoolean(PREF_DIALOG_DOCOMO_API, true); // 初期値はダイアログを表示する設定
	}

	public boolean isShowDialogForDoCoMoAPION() {
		return getShowDialogForDoCoMoAPI();
	}

	// （DoCoMo 端末のみ）起動時に sp mode api のダイアログを表示するか
	public boolean setShowDialogForDoCoMoAPI(boolean isShowDialogForDoCoMoAPION) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		boolean result = prefs.edit().putBoolean(PREF_DIALOG_DOCOMO_API, isShowDialogForDoCoMoAPION).commit();
		return result;
	}
	
	public String getBaseUrl() {
		return getUrl("baseUrl");
	}
	
	public String getUrlOfStart() {
		return getUrl("startUrl");
	}
	
	public String getUrlOfUpgrade() {
		return getUrl("upgradeUrl");
	}
	
	public String getUrlOfApplicationsUrl() {
		return getUrl("applicationsUrl");
	}
	
	public String getUrlOfSingleCheckIn() {
		return getUrl("singleCheckinUrl");
	}
	
	public String getUrlOfSingleCheckInLink() {
		return getUrl("singleCheckinLinkUrl");
	}
	
	public String getUrlOfSingleCheckInPost() {
		return getUrl("singleCheckinPostUrl");
	}
	
	public String getUrlOfMulticastCheckIn() {
		return getUrl("multicastCheckinUrl");
	}
	
	public String getUrlOfMulticastCheckInLink() {
		return getUrl("multicastCheckinLinkUrl");
	}
	
	public String getUrlOfMulticastCheckInPost() {
		return getUrl("multicastCheckinPostUrl");
	}
	
	public String getUrlOfNotificationCount() {
		return getUrl("notificationCountUrl");
	}
	
	public String getUrlOfNotificationPage() {
		return getUrl("notificationPageUrl");
	}
	
	public String getUrlOfNotificationClear() {
		return getUrl("notificationClearUrl");
	}
	
	private String getUrl(String url) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return urlOf(prefs.getString(url, ""));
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
			prefs.edit().putInt("requiredVersion", Integer.valueOf(settings.getString("requiredVersion"))).commit();
			prefs.edit().putString("smartphoneTokenCookieName", settings.getString("smartphoneTokenCookieName")).commit();
			prefs.edit().putString("sessionName", settings.getString("authenticationCookieName")).commit();
			prefs.edit().putString("cookieDomain", settings.getString("cookieDomain")).commit();
			
			// Location Checkin specific settings
			prefs.edit().putInt("checkInTimeout", Integer.valueOf(settings.getJSONObject("checkinSetting").getString("timeout"))).commit();
			prefs.edit().putInt("checkInWait", Integer.valueOf(settings.getJSONObject("checkinSetting").getString("wait"))).commit();

			// URL Settings
			prefs.edit().putString("baseUrl", settings.getJSONObject("urlSetting").getString("baseUrl")).commit();
			prefs.edit().putString("startUrl", settings.getJSONObject("urlSetting").getString("startUrl")).commit();
			prefs.edit().putString("upgradeUrl", settings.getJSONObject("urlSetting").getString("upgradeUrl")).commit();
			prefs.edit().putString("applicationsUrl", settings.getJSONObject("urlSetting").getString("applicationsUrl")).commit();
			prefs.edit().putString("singleCheckinUrl", settings.getJSONObject("urlSetting").getString("singleCheckinUrl")).commit();
			prefs.edit().putString("singleCheckinLinkUrl", settings.getJSONObject("urlSetting").getString("singleCheckinLinkUrl")).commit();
			prefs.edit().putString("singleCheckinPostUrl", settings.getJSONObject("urlSetting").getString("singleCheckinPostUrl")).commit();
			prefs.edit().putString("multicastCheckinUrl", settings.getJSONObject("urlSetting").getString("multicastCheckinUrl")).commit();
			prefs.edit().putString("multicastCheckinLinkUrl", settings.getJSONObject("urlSetting").getString("multicastCheckinLinkUrl")).commit();
			prefs.edit().putString("multicastCheckinPostUrl", settings.getJSONObject("urlSetting").getString("multicastCheckinPostUrl")).commit();
			prefs.edit().putString("notificationCountUrl", settings.getJSONObject("urlSetting").getString("notificationCountUrl")).commit();
			prefs.edit().putString("notificationPageUrl", settings.getJSONObject("urlSetting").getString("notificationPageUrl")).commit();
			prefs.edit().putString("notificationClearUrl", settings.getJSONObject("urlSetting").getString("notificationClearUrl")).commit();
		} catch (Exception e) {
			return false;
		}
		return true;
	}
		
}
