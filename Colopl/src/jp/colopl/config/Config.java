package jp.colopl.config;

import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import jp.colopl.R;
import jp.colopl.libs.ColoplAppInfo;
import jp.colopl.util.Crypto;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.google.android.zippy.SharedPreferencesCompat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.location.Location;
import android.os.Build;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

// 設定保持クラス
public class Config {
	
	private static final String TAG = "Config";
	public static boolean debuggable = false;
	
	// 設定情報を取得するURL
	public static String URL_SETTINGS = "http://pl.colopl.jp/c/api/app/settings";
	
	public static final String C2DM_SENDER_ID = "colopljp@gmail.com";
	
//	private static String PREF_AUTO_REGISTER_SETTING = "autoregister2"; // 自動位置登録からいっぱつ位置登録に変えたので設定キーも変えた
	private static String PREF_DIALOG_DOCOMO_API = "dialogdocomo"; // 欠番予定	
	private static String PREF_APP_VER_OF_LAST_LAUNCH = "appverlast";
	private static String PREF_REFERRER_AT_INSTALLED = "pref_ref_installed";
	private static String PREF_C2DM_REGISTRATION_ID = "pref_c2dm_registration_id";
	private static String PREF_KEY_PREF_LOCATON_LATITUDE = "pref_location_lat";
	private static String PREF_KEY_PREF_LOCATON_LONGITUDE = "pref_location_lon";
	private static String PREF_KEY_PREF_LOCATON_PROVIDER = "pref_location_prov";
	private static String PREF_KEY_PREF_LOCATON_ACCURACY = "pref_location_acc";
	private static String PREF_KEY_PREF_LOCATON_TIME = "pref_location_time";
	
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
	
	private float devicePixcelRatio;
	private String pseudoTermId;
	private String pseudoTermIdCookie;
	private ArrayList<String> photoPermissionValues;
	private ArrayList<String> photoPermissionNames;
	
	public float getDevicePixcelRatio() {
		return this.devicePixcelRatio;
	}
	
	public void setDevicePixcelRatio(float devicePixcelRatio) {
		this.devicePixcelRatio = devicePixcelRatio;
	}
	
	private static final String SETTING_KEY_HAS_SETTINGS = "hasSettings";
	private static final int SETTING_TYPE_INT = 0;
	private static final int SETTING_TYPE_STRING = 1;
	private static final int SETTING_TYPE_OBJECT = 2;
	// settings 直下の設定項目
	//   HashMap: key : SharedPreference のキー名
	//            value[0]: 型
	//            value[1]: settings のキー名
	private static HashMap<String, Object[]> appSettingList = new HashMap<String, Object[]>(){{
		put("requiredVersion",  new Object[]{SETTING_TYPE_INT, "requiredVersion"});
		put("smartphoneTokenCookieName", new Object[]{SETTING_TYPE_STRING, "smartphoneTokenCookieName"});
		put("sessionName", new Object[]{SETTING_TYPE_STRING, "authenticationCookieName"});
		put("cookieDomain", new Object[]{SETTING_TYPE_STRING, "cookieDomain"});
		put("maxImageSize", new Object[]{SETTING_TYPE_INT, "maxImageSize"});
		put("mailToPhotoSubmit", new Object[]{SETTING_TYPE_STRING, "mailToPhotoSubmit"});
		put("appVersionCookieName", new Object[]{SETTING_TYPE_STRING, "appVersionCookieName"});
//		put("appTypeCookieName", new Object[]{SETTING_TYPE_STRING, "appTypeCookieName"});
		put("trackingCookieName", new Object[]{SETTING_TYPE_STRING, "trackingCookieName"});
		put("rdmCookieName", new Object[]{SETTING_TYPE_STRING, "rdmCookieName"});
		put("domain", new Object[]{SETTING_TYPE_STRING, "domain"});
		put("photoPermission", new Object[]{SETTING_TYPE_OBJECT, "photoPermission", "getPhotoPermissionSetting"});
	}};

	// settings の checkinSetting 以下の設定項目
	private static HashMap<String, Object[]> checkinSettingList = new HashMap<String, Object[]>(){{
		put("checkInTimeout", new Object[]{SETTING_TYPE_INT, "timeout"});
		put("checkInWait", new Object[]{SETTING_TYPE_INT, "wait"});
	}};

	// settings の urlSetting 以下の設定項目
	private static HashMap<String, Object[]> urlSettingList = new HashMap<String, Object[]>(){{
		put("baseUrl", new Object[]{SETTING_TYPE_STRING, "baseUrl"});
		put("startUrl", new Object[]{SETTING_TYPE_STRING, "startUrl"});
		put("startForNotLoginUrl", new Object[]{SETTING_TYPE_STRING, "startForNotLoginUrl"});
		put("upgradeUrl", new Object[]{SETTING_TYPE_STRING, "upgradeUrl"});
		put("applicationsUrl", new Object[]{SETTING_TYPE_STRING, "applicationsUrl"});
		put("singleCheckinUrl", new Object[]{SETTING_TYPE_STRING, "singleCheckinUrl"});
		put("singleCheckinLinkUrl", new Object[]{SETTING_TYPE_STRING, "singleCheckinLinkUrl"});
		put("singleCheckinPostUrl", new Object[]{SETTING_TYPE_STRING, "singleCheckinPostUrl"});
		put("multicastCheckinUrl", new Object[]{SETTING_TYPE_STRING, "multicastCheckinUrl"});
		put("multicastCheckinLinkUrl", new Object[]{SETTING_TYPE_STRING, "multicastCheckinLinkUrl"});
		put("multicastCheckinPostUrl", new Object[]{SETTING_TYPE_STRING, "multicastCheckinPostUrl"});
		put("notificationCountUrl", new Object[]{SETTING_TYPE_STRING, "notificationCountUrl"});
		put("notificationListUrl", new Object[]{SETTING_TYPE_STRING, "notificationListUrl"});
		put("notificationClearUrl", new Object[]{SETTING_TYPE_STRING, "notificationClearUrl"});
		put("inAppBillingRequestUrl", new Object[]{SETTING_TYPE_STRING, "inAppBillingRequestUrl"});
		put("inAppBillingDepositUrl", new Object[]{SETTING_TYPE_STRING, "inAppBillingDepositUrl"});
		put("inAppBillingSuccessUrl", new Object[]{SETTING_TYPE_STRING, "inAppBillingSuccessUrl"});
		put("nativeHookUrl", new Object[]{SETTING_TYPE_STRING, "nativeHookUrl"});
		put("photoUploadUrl", new Object[]{SETTING_TYPE_STRING, "photoUploadUrl"});
		put("photoPostUrl", new Object[]{SETTING_TYPE_STRING, "photoPostUrl"});
		put("platformTopUrl", new Object[]{SETTING_TYPE_STRING, "platformTopUrl"});
		put("notificationDevicePostUrl", new Object[]{SETTING_TYPE_STRING, "notificationDevicePostUrl"});
		put("notificationDeviceDeleteUrl", new Object[]{SETTING_TYPE_STRING, "notificationDeviceDeleteUrl"});
	}};
	
	public static boolean isProductionSetting(){
		return URL_SETTINGS.startsWith("http://pl.");
	}
	
	public static boolean isSuitableSettingForFakeCheckin(){
		return !isProductionSetting() && debuggable;
	}

	public static long getExpireTime(){
//		return Long.MAX_VALUE;   // 制限なし
		return 1325646000000L;   // 2012-01-04 12:00:00 とりあえず新年初営業日の昼頃にしておきました。
	}
	
	private Context context;
	
	private Session session;

	private String plStartPath = null;

	private static SharedPreferences mDefaultSharedPreferences;
	
	public Config(Context context) {
		this.context = context;
		session = new Session(context);
	}
	
	synchronized private static SharedPreferences getDefaultSharedPreferences(Context context){
		if( mDefaultSharedPreferences == null ){
			mDefaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
		}
		return mDefaultSharedPreferences;
	}
	
	public static void allClear(Context context) {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		prefs.edit().clear().commit();
	}
	
	public Session getSession() {
		return session;
	}
	
	
	public boolean isUpdateRequired(){
		int v =  getRequiredVersion();
		return v > getVersionCode();
	}

	// アプリが動作する最低限のバージョン
	public int getRequiredVersion() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getInt("requiredVersion", 0);
	}
	
	// クッキーを有効にするドメイン
	public String getCookieDomain() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("cookieDomain", "colopl.jp");
	}

	public String getCookiePlDomain() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("domain", "pl.colopl.jp");
	}
	
	public String getAppVersionCookieName() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("appVersionCookieName", "apv");
	}
	
	public String getAppTypeCookieName() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("appTypeCookieName", "installedFrom");
	}

	public String getAppTypeCookieValue() {
		return ColoplAppInfo.isFromAuOneMarket(context) ? "auone" : "google";
	}
	
	// 位置登録のタイムアウト時間
	public int getCheckInTimeout() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getInt("checkInTimeout", 0);
	}
	
	// 位置情報取得を待つ時間
	public int getCheckInWait() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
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
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("smartphoneTokenCookieName", null);
	}
	
	public String getMailToPhotoSubmit() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("mailToPhotoSubmit", null);
	}
	
	public int getMaxImageSize() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getInt("maxImageSize", 700);
	}
	
	// 自動位置登録設定
	public boolean getAutoRegisterSetting() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getBoolean(context.getString(R.string.pref_key_autoregister), false);
	}
	
	public boolean isAutoRegisterSettingON() {
		return getAutoRegisterSetting();
	}

	public boolean acceptNotification() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getBoolean(context.getString(R.string.pref_key_notification), true);
	}
	
	// 自動位置登録設定
	public void setAutoRegisterSetting(boolean isAutoRegister) {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		SharedPreferencesCompat.apply(prefs.edit().putBoolean(context.getString(R.string.pref_key_autoregister), isAutoRegister));
	}
	
	public boolean getShowDialogForDoCoMoAPI(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getBoolean(context.getString(R.string.pref_key_docomochkonlaunch), true); // 初期値はダイアログを表示する設定
	}

	public boolean isShowDialogForDoCoMoAPION() {
		return getShowDialogForDoCoMoAPI();
	}

	// （DoCoMo 端末のみ）起動時に sp mode api のダイアログを表示するか
	public void setShowDialogForDoCoMoAPI(boolean isShowDialogForDoCoMoAPION) {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		SharedPreferencesCompat.apply(prefs.edit().putBoolean(context.getString(R.string.pref_key_docomochkonlaunch), isShowDialogForDoCoMoAPION));
	}
	
	public boolean isFirstLaunchOfThisVersion() {
		int versionCode = getVersionCode();
		int lastLaunchVersionCode = getVersionCodeOfLastLaunch();
		if( lastLaunchVersionCode < versionCode){
			return true;
		}
		return false;
	}
	
	public boolean isUpdatedAndFirstLaunchOfThisVersion() {
		int versionCode = getVersionCode();
		int lastLaunchVersionCode = getVersionCodeOfLastLaunch();
		if( lastLaunchVersionCode == 0 ){
			return false;
		}
		if( lastLaunchVersionCode < versionCode){
			return true;
		}
		return false;
	}
	
	public int getVersionCodeOfLastLaunch(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getInt(PREF_APP_VER_OF_LAST_LAUNCH, 0);
	}
	
	public int updateVersionCodeOfLastLaunch(){
		int versionCode = getVersionCode();
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		boolean result = prefs.edit().putInt(PREF_APP_VER_OF_LAST_LAUNCH, versionCode).commit();
		if( result ){
			return versionCode;
		}
		return 0;
	}
	
	public String getPseudoTermIdCookieName(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("rdmCookieName", "cp");
	}

	public String getTrackingCookieName(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString("trackingCookieName", "ct");
	}

	public ArrayList<String> getPhotoSubmitPermsValues(){
		if( photoPermissionValues == null ){
			photoPermissionValues = new ArrayList<String>(); // 通常ここに来ることはない
			photoPermissionValues.add("EVERYONE");
			photoPermissionValues.add("FRIENDS_ONLY");
			photoPermissionValues.add("NO_ONE");
		}
		return photoPermissionValues;
	}

	public ArrayList<String> getPhotoSubmitPermsNames(){
		if( photoPermissionNames == null ){
			photoPermissionNames = new ArrayList<String>(); // 通常ここに来ることはない
			photoPermissionNames.add("公開");
			photoPermissionNames.add("友達まで");
			photoPermissionNames.add("非公開");
		}
		return photoPermissionNames;
	}

	public String getReferrerAtInstalled(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString(PREF_REFERRER_AT_INSTALLED, "");
	}

	public void setReferrerAtInstalled(String referrer){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		SharedPreferencesCompat.apply(prefs.edit().putString(PREF_REFERRER_AT_INSTALLED, referrer));
	}
	
	public int getNumberOfLaunces(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getInt(context.getString(R.string.pref_num_of_launches), 0);
	}

	public void incrementNumberOfLaunches(){
		int times = getNumberOfLaunces();
		setNumberOfLaunches(++times);
	}
	
	public void setNumberOfLaunches(int times){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		SharedPreferencesCompat.apply(prefs.edit().putInt(context.getString(R.string.pref_num_of_launches), times));
	}

	public String getBaseUrl() {
		return getUrl("baseUrl");
	}
	
	public String getUrlOfStart() {
		return getUrl("startUrl");
	}
	
	public String getUrlOfStartForNotLogin() {
		return getUrl("startForNotLoginUrl");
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
	
	public String getUrlOfNotificationDevicePost() {
		return getUrl("notificationDevicePostUrl");
	}
	
	public String getUrlOfNotificationDeviceDelete() {
		return getUrl("notificationDeviceDeleteUrl");
	}
	
	public String getUrlOfInAppBillingRequest() {
		return getUrl("inAppBillingRequestUrl");
	}
	
	public String getUrlOfInAppBillingDeposit() {
		return getUrl("inAppBillingDepositUrl");
	}
	
	public String getUrlOfInAppBillingSuccess() {
		return getUrl("inAppBillingSuccessUrl");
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
	
	private String getUrl(String name) {
		String url = UrlConfig.getUrl(name);
		if( url == null ){
			SharedPreferences prefs = getDefaultSharedPreferences(context);
			url = urlOf(prefs.getString(name, ""));
			UrlConfig.setUrl(name, url);
		}
		return url;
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
	
	public boolean hasSettings() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getBoolean(SETTING_KEY_HAS_SETTINGS, false);
	}
	
	/**
	 * 引数の設定情報をフィールドにセット
	 * 
	 * @param サーバーから取得したJSONObject形式の設定情報
	 */
	public boolean setSettings(JSONObject settings) {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		try {
			Long time = Long.parseLong(settings.getString("time"));
			if (time < 1278509264436L) return false;

			SharedPreferences.Editor editor = prefs.edit();
			setSettings(editor, settings, appSettingList);
			editor.commit();
			setSettings(editor, settings.getJSONObject("checkinSetting"), checkinSettingList);
			editor.commit();
			setSettings(editor, settings.getJSONObject("urlSetting"), urlSettingList);
			
			// json settings を SharedPreference に格納する処理はここよりも上に書くこと
			editor.putBoolean(SETTING_KEY_HAS_SETTINGS, true); // 設定がすべて格納されたことを示すフラグ

			editor.commit();

		} catch (Exception e) {
			return false;
		}
		return true;
	}

	
	private void setSettings(SharedPreferences.Editor editor, JSONObject settings, HashMap<String, Object[]> settingList) throws Exception {
		try {
			for( Map.Entry<String, Object[]> entry : settingList.entrySet() ){
				String keyInPref = entry.getKey();
				int type = (Integer) entry.getValue()[0];
				String keyInJson = (String) entry.getValue()[1];
				if( type == SETTING_TYPE_INT ){
					int valueInt = Integer.valueOf(settings.getString(keyInJson));
//					Log.d(TAG, keyInPref + ": " + valueInt);
					editor.putInt(keyInPref, valueInt);
				}
				else if( type == SETTING_TYPE_STRING ){
					String valueStr = settings.getString(keyInJson);
					// クッキードメインの前にドットを付ける Android4.0対応
					if (keyInJson.equals("cookieDomain") && Build.VERSION.SDK_INT >= 11) {
						valueStr = "." + valueStr;
					}
//					Log.d(TAG, keyInPref + ": " + valueStr);
					editor.putString(keyInPref, valueStr);
				}
				else if( type == SETTING_TYPE_OBJECT ){
					String methodName = (String) entry.getValue()[2];
					Method method = getClass().getMethod(methodName, new Class[]{ JSONArray.class });
					method.invoke(this, new Object[]{ settings.getJSONArray(keyInJson) });
				}
			}
		} catch (Exception e) {
			Log.e(TAG, "setSetting: " + e);
			throw e;
		}
	}
	
	public void getPhotoPermissionSetting(JSONArray permsList) throws Exception{
		photoPermissionValues = new ArrayList<String>();
		photoPermissionNames = new ArrayList<String>();
		int l = permsList.length();
		try {
			for(int i = 0; i < l; i++){
				JSONObject perm = permsList.getJSONObject(i);
				String value = perm.getString("value");
				String name = perm.getString("name");
				photoPermissionValues.add(value);
				photoPermissionNames.add(name);
			}
		} catch (JSONException e) {
			Log.e(TAG, "getPhotoPermsSetting: " + e);
			throw e;
		}  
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

	public String getPathOfPlStart() {
		if( plStartPath == null ){
			String url = getUrlOfStart();
			try {
				URI uri = new URI(url);
				plStartPath = uri.getPath();
			} catch (URISyntaxException e) {
				Log.e("Config", "failed to new URI object. url = " + url + ", Exception = " + e.toString());
				return null;
			}
		}
		return plStartPath;
	}
	
	public int getVersionCode(){
		int versionCode = 0;
		String packegeName = context.getPackageName();
		try {
			versionCode = context.getPackageManager().getPackageInfo(packegeName, PackageManager.GET_META_DATA).versionCode;
		} catch (NameNotFoundException e) {
		}
		return versionCode;
	}

	public String getVersionName(){
		String versionName = null;
		String packegeName = context.getPackageName();
		try {
			versionName = context.getPackageManager().getPackageInfo(packegeName, PackageManager.GET_META_DATA).versionName;
		} catch (NameNotFoundException e) {
		}
		return versionName;
	}
	
	// 疑似端末ID Mac アドレス か ANDROID_ID を MD5 化したもの
	public String getPseudoTermId(){
		
		if( pseudoTermId != null ){
			return pseudoTermId;
		}
		
		String rawPseudoTermID = null;

		/*
		TelephonyManager telephonyManager = (TelephonyManager)context.getSystemService(Context.TELEPHONY_SERVICE);
		if( telephonyManager != null ){
			rawPseudoTermID = telephonyManager.getDeviceId();
		}
		*/
		
		/*
		WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
		WifiInfo wifiInfo = wifiManager.getConnectionInfo();
		if( wifiInfo != null ){
			rawPseudoTermID = wifiInfo.getMacAddress();
		}
		*/

		// Mac アドレスが取れなかったら ANDROID_ID をとる
		if( TextUtils.isEmpty(rawPseudoTermID) ){
			rawPseudoTermID = Settings.Secure.getString(context.getContentResolver(), Settings.System.ANDROID_ID);
			if( TextUtils.isEmpty(rawPseudoTermID) ){
				rawPseudoTermID = "";
			}
		}
		
		pseudoTermId = "";
		if( !TextUtils.isEmpty(rawPseudoTermID) ){
			try {
				pseudoTermId = Crypto.encryptMD5(rawPseudoTermID);
			} catch (Exception e) {
				pseudoTermId = "";
				e.printStackTrace();
			}
		}

		return pseudoTermId;
	}
	
	public String getPseudoTermIdCookieString(){
		if( pseudoTermIdCookie != null ){
			return pseudoTermIdCookie;
		}
		
		String pseudoId = getPseudoTermId();
		if( TextUtils.isEmpty(pseudoId) ){
			return "";
		}
		try {
			String hash = Crypto.getMD5withSalt(pseudoId, getCookieMD5Salt());
			StringBuilder builder = new StringBuilder();
			builder.append(getPseudoTermIdCookieName()).append("=").append(pseudoId)
					.append("&").append(getCookieCheckSumKey()).append("=").append(hash);
			pseudoTermIdCookie = builder.toString();
			pseudoTermIdCookie = URLEncoder.encode(pseudoTermIdCookie, "UTF-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return pseudoTermIdCookie;
	}
	
	public String getCookieMD5Salt(){
		return "hklvruo";
	}

	public String getCookieCheckSumKey(){
		return "c";
	}

	private HashMap<Integer, Integer> appPickerSorting = null;
	
	public HashMap<Integer, Integer> getAppPickerSorting(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		String sortingString = prefs.getString(context.getString(R.string.pref_key_apppicker_sorting), null);
		if( appPickerSorting == null ){
			appPickerSorting = new HashMap<Integer, Integer>();
		}
		if( sortingString == null ){
			return appPickerSorting;
		}
		String[] appIds = TextUtils.split(sortingString, ",");
		if( appIds == null ){
			return appPickerSorting;
		}
		for( String appIdStr : appIds) {
			if( TextUtils.isEmpty(appIdStr) ){
				continue;
			}
			String[] entry = TextUtils.split(appIdStr, ":");
			if( entry == null || entry.length != 2 ){
				continue;
			}
			try{
				int appId = Integer.parseInt(entry[0]);
				int index = Integer.parseInt(entry[1]);
				if( appId < 0 ){
					continue;
				}
				appPickerSorting.put(appId, index);
			} catch (NumberFormatException ex ){
			}
		}
		return appPickerSorting;
	}
	
	public boolean setAppPickerSorting(HashMap<Integer, Integer> sorting){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		String sortingString = null;
		
		StringBuilder sb = new StringBuilder();
		boolean firstTime = true;
		for( Integer key : sorting.keySet() ){
			if( firstTime ){
				firstTime = false;
			}
			else{
				sb.append(",");
			}
			sb.append(key).append(":").append(sorting.get(key));
		}

		sortingString = sb.toString();
		if( sortingString == null){
			sortingString = "";
		}
		
		boolean result = prefs.edit().putString(context.getString(R.string.pref_key_apppicker_sorting), sortingString).commit();
		if( result ){
			appPickerSorting = sorting; // invalidate
		}
		return result;
	}
	
	public void setPreviousNWLocation(Location loc){
		if( loc == null ){
			return;
		}
		SharedPreferences.Editor editor = getDefaultSharedPreferences(context).edit();
		SharedPreferencesCompat.
			apply(editor.putString(PREF_KEY_PREF_LOCATON_LATITUDE, String.valueOf(loc.getLatitude()))
				.putString(PREF_KEY_PREF_LOCATON_LONGITUDE, String.valueOf(loc.getLongitude()))
				.putLong(PREF_KEY_PREF_LOCATON_TIME, loc.getTime())
				.putString(PREF_KEY_PREF_LOCATON_PROVIDER, loc.getProvider())
				.putFloat(PREF_KEY_PREF_LOCATON_ACCURACY, loc.hasAccuracy() ? loc.getAccuracy() : -1.0f ));
	}

	public Location getPreviousLocation(){
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		double latitude = getPreviousLocationLatitude(prefs);
		double longitude = getPreviousLocationLongitude(prefs);
		long time = getPreviousLocationTime(prefs);
		String provider = getPreviousLocationProvider(prefs);
		float accuracy = getPreviousLocationAccuracy(prefs);
		Location location = new Location(provider);
		location.setLatitude(latitude);
		location.setLongitude(longitude);
		location.setTime(time);
		if( accuracy > 0 ){
			location.setAccuracy(accuracy);
		}
		return location;
	}
	
	private double getPreviousLocationLatitude(SharedPreferences prefs){
		String latStr = prefs.getString(PREF_KEY_PREF_LOCATON_LATITUDE, "0.0");
		double latitude = 0.0;
		try{
			latitude = Double.valueOf(latStr);
		} catch (NumberFormatException e){
			Log.e(TAG, e.toString() );
			Log.e(TAG, "getPreviousLocationLatitude: latStr = " + latStr);
		}
		return latitude;
	}
	
	private double getPreviousLocationLongitude(SharedPreferences prefs){
		String lonStr = prefs.getString(PREF_KEY_PREF_LOCATON_LONGITUDE, "0.0");
		double longitude = 0.0;
		try{
			longitude = Double.valueOf(lonStr);
		} catch (NumberFormatException e){
			Log.e(TAG, e.toString() );
			Log.e(TAG, "getPreviousLocationLongitude: lonStr = " + lonStr);
		}
		return longitude;
	}

	private long getPreviousLocationTime(SharedPreferences prefs){
		long time = prefs.getLong(PREF_KEY_PREF_LOCATON_TIME, 0L);
		return time;
	}
	
	private String getPreviousLocationProvider(SharedPreferences prefs){
		String provider = prefs.getString(PREF_KEY_PREF_LOCATON_PROVIDER, "");
		return provider;
	}

	private float getPreviousLocationAccuracy(SharedPreferences prefs){
		float accuracy = prefs.getFloat(PREF_KEY_PREF_LOCATON_ACCURACY, -1.0f);
		return accuracy;
	}

	public String getC2DMRegistrationId() {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		return prefs.getString(PREF_C2DM_REGISTRATION_ID, "");
	}
	
	public void setC2DMRegistrationId(String registrationId) {
		SharedPreferences prefs = getDefaultSharedPreferences(context);
		prefs.edit().putString(PREF_C2DM_REGISTRATION_ID, registrationId).commit();
	}
	
	public String getLocationCheckKey() {
		return "3912991f1a0";
	}
}
