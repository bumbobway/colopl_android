package jp.colopl.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import jp.colopl.R;
import jp.colopl.util.Crypto;

import org.json.JSONObject;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;
import android.util.Log;

// 設定保持クラス
public class Config {
	
	public static boolean debuggable = false;
	
	// 設定情報を取得するURL
	public static String URL_SETTINGS = "http://pl.colopl.jp/c/api/app/settings";
	
	private static String PREF_AUTO_REGISTER_SETTING = "autoregister";
	private static String PREF_DIALOG_DOCOMO_API = "dialogdocomo";
	
	private static int WORDING_INDEX_NETWORK = 0; 
	private static int WORDING_INDEX_GPS = 1; 
	
	private static final int[] wording_pattern1 = new int[]{R.string.word_setting_network1, R.string.word_setting_gps1};
	private static final int[] wording_pattern2 = new int[]{R.string.word_setting_network2, R.string.word_setting_gps2};
	private static final int[] wording_pattern3 = new int[]{R.string.word_setting_network3, R.string.word_setting_gps1};
	private static Map<String, int[]> WORDING_TABLE = Collections.unmodifiableMap(new HashMap<String, int[]>(){
		private static final long serialVersionUID = -3330065313092572245L;
		{
			put("IS03", wording_pattern1);
			put("SBM003SH", wording_pattern1); // Galapagos (キーボードなし)
			put("N-04C", wording_pattern1); // MEDIAS
			put("IS04", wording_pattern1);
			put("IS05", wording_pattern1);
			put("IS05", wording_pattern1);
			put("IS11SH", wording_pattern1); // ガラケーみたいなスマートフォン
			put("SC-02B", wording_pattern2); // GalaxyS
			put("SO-01B", wording_pattern2); // Xperia
			put("X06HT", wording_pattern3); // Desire(旧)
		}
	});
	
	//最後に表示したページのapplicationId
	private int applicationIdOfLastPage;
	
	public int getApplicationIdOfLastPage() {
		return applicationIdOfLastPage;
	}
	
	public void setApplicationIdOfLastPage(int applicationId) {
		this.applicationIdOfLastPage = applicationId;
	}
	
	private int devicePixcelRatio;
	
	public int getDevicePixcelRatio() {
		return this.devicePixcelRatio;
	}
	
	public void setDevicePixcelRatio(int devicePixcelRatio) {
		this.devicePixcelRatio = devicePixcelRatio;
	}
	
	private Context context;
	
	private Session session;

	private String plTopPath = null;
	
	public Config(Context context) {
		this.context = context;
		session = new Session(context);
	}
	
	public Session getSession() {
		return session;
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
	
	// Request tokenの生成
	public String generateToken() {
		try {
			return Crypto.encrypt(String.valueOf(System.currentTimeMillis()));
		} catch(Exception e) {
			return null;
		}
	}
	
	public String getAndroidTokenCookieName() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("smartphoneTokenCookieName", null);
	}
	
	public String getMailToPhotoSubmit() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("mailToPhotoSubmit", null);
	}
	
	public String getPhotoPermissionString() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getString("photoPermission", "公開");
	}
	
	public int getMaxImageSize() {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		return prefs.getInt("maxImageSize", 700);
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
	
	public String getUrlOfNotificationList() {
		return getUrl("notificationListUrl");
	}
	
	public String getUrlOfNotificationClear() {
		return getUrl("notificationClearUrl");
	}
	
	public String getUrlOfPlTop() {
		String url = getUrl("platformTopUrl");
		return url.equals("") ? "http://pl.colopl.jp/c/c/" : url;
	}
	
	// Felica のかざすフォルダで新規入会用アライアンスコード
	public String getFelicaAllianceCode() {
		return "1300";
	}

	public String getUrlOfProfileCameraButton() {
		String hookUrl = getUrl("nativeHookUrl");
		return hookUrl.equals("") ? "" : hookUrl + "?type=prfcam";
	}

	public String getUrlOfFelicaInviteButton() {
		String hookUrl = getUrl("nativeHookUrl");
		return hookUrl.equals("") ? "" : hookUrl + "?type=flcinv";
	}

	public String getUrlOfPhotoUpload() {
		return getUrl("photoUploadUrl");
	}
	
	public String getUrlOfPhotoPost() {
		return getUrl("photoPostUrl");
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
			prefs.edit().putInt("maxImageSize", settings.getInt("maxImageSize")).commit();
			prefs.edit().putString("mailToPhotoSubmit", settings.getString("mailToPhotoSubmit")).commit();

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
			prefs.edit().putString("notificationListUrl", settings.getJSONObject("urlSetting").getString("notificationListUrl")).commit();
			prefs.edit().putString("notificationClearUrl", settings.getJSONObject("urlSetting").getString("notificationClearUrl")).commit();
			prefs.edit().putString("nativeHookUrl", settings.getJSONObject("urlSetting").getString("nativeHookUrl")).commit();
			prefs.edit().putString("photoUploadUrl", settings.getJSONObject("urlSetting").getString("photoUploadUrl")).commit();
			prefs.edit().putString("photoPostUrl", settings.getJSONObject("urlSetting").getString("photoPostUrl")).commit();
			prefs.edit().putString("platformTopUrl", settings.getJSONObject("urlSetting").getString("platformTopUrl")).commit();
			
			//debug
			prefs.edit().putString("menuImageUrlList", settings.getJSONArray("menuImageUrlList").toString()).commit();
			prefs.edit().putString("menuIconList", settings.getJSONArray("menuIconList").toString()).commit();
			
		} catch (Exception e) {
			return false;
		}
		return true;
	}
	
	public String[] getLocationSettingWording(){
		int[] rid = Config.WORDING_TABLE.get(Build.MODEL);
		if( rid == null ){
			return null;
		}
		String[] wordings = new String[]{ context.getString(rid[WORDING_INDEX_NETWORK]), context.getString(rid[WORDING_INDEX_GPS]) };
		if( wordings.length != 2 ){
			return null;
		}
		return wordings;
	}

	public String getPathOfPlTop() {
		if( plTopPath == null ){
			String url = getUrlOfPlTop();
			try {
				URI uri = new URI(url);
				plTopPath = uri.getPath();
			} catch (URISyntaxException e) {
				Log.e("Config", "failed to new URI object. url = " + url + ", Exception = " + e.toString());
				return null;
			}
		}
		return plTopPath;
	}
	
}
