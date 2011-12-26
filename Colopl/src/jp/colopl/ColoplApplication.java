package jp.colopl;

import java.io.File;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.HashMap;
import java.util.List;

import jp.colopl.api.docomo.DoCoMoAPI;
import jp.colopl.api.docomo.DoCoMoAsyncTask;
import jp.colopl.api.docomo.DoCoMoAsyncTaskDelegate;
import jp.colopl.api.docomo.DoCoMoLocationInfo;
import jp.colopl.api.docomo.Feature;
import jp.colopl.api.docomo.ResultInfo;
import jp.colopl.config.AppConfig;
import jp.colopl.config.Config;
import jp.colopl.libs.ColoplCellLocationListener;
import jp.colopl.libs.ColoplCellLocationListenerCallback;
import jp.colopl.libs.LocationExtras;
import jp.colopl.util.AnalyticsUtil;
import jp.colopl.util.LocationUtil;
import jp.colopl.util.LogUtil;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.Signature;
import android.graphics.Picture;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import com.github.droidfu.DroidFuApplication;


public class ColoplApplication extends DroidFuApplication implements LocationListener, ColoplCellLocationListenerCallback, DoCoMoAsyncTaskDelegate, UncaughtExceptionHandler {

	static final String ACTION_CHANGED_LOCATION = "jp.colopl.action.CHANGED_LOCATION";
	private static final String TAG = "ColoplApplication";
	
	/*
	 *  Running release apk with following code, SIG_RELEASE is got previously. 
	 *  PackageInfo pi;
	 *  try {
	 *  	pi = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SIGNATURES);
	 *  	Log.i("test", String.format("%X", pi.signatures[0].hashCode()) );
	 *  } catch (NameNotFoundException e) {
	 *  	// TODO Auto-generated catch block
	 *  	e.printStackTrace();
	 *  }
	 */
	private static final int HASH_OF_SIG_RELEASE = 0x813D84F3;
	private static Boolean isRelease = null;
	
	public static final int REQUEST_SHOW_LOADING_SCREEN = 0;
	public static final int REQUEST_SHOW_LOCATION_CONFIRM = 1;
	public static final int REQUEST_CHOICE_IMAGE = 2;
	public static final int REQUEST_CAMERA_CAPTURE = 3;
	public static final int REQUEST_SCREEN_CAPTURE = 4;
	public static final int REQUEST_SHOW_NOTIFICATION = 5;
	public static final int REQUEST_CHOICE_IMAGE_FOR_SUBMIT = 6;
	public static final int REQUEST_CAMERA_CAPTURE_FOR_SUBMIT = 7;
	public static final int REQUEST_SHOW_PREFERENCE = 8;
	public static final int REQUEST_SORTING_APP = 9;
	public static final int REQUEST_PHOTO_SUBMIT = 10;
	public static final int REQUEST_EDIT_PHOTO_ATTRIBUTE_FOR_SUBMIT = 11;
	public static final int REQUEST_PHOTO_FILTER = 12;
		
	public static final int LOCATION_MEASUREMENT_NG_REQUIRED_BOTH_PROVIDER = -3;
	public static final int LOCATION_MEASUREMENT_NOT_ALLOWED_MOCK = -2;
	public static final int LOCATION_MEASUREMENT_NG = -1;
	public static final int LOCATION_MEASUREMENT_OK = 1;
	public static final int LOCATION_MEASUREMENT_ONLY_CELLLOCATION = 2;
	public static final int LOCATION_MEASUREMENT_ONLY_SPMODE = 3;

	public static final String UPDATE_LOCATION_KEY_LOCATION = "location";
	public static final String UPDATE_LOCATION_KEY_FORCE_TO_UPDATE = "force";
	public static final String UPDATE_LOCATION_KEY_DOUBTFUL_LOCATION = "doubt";
	public static final String UPDATE_LOCATION_KEY_ADOPT_LATTER_LOCATION = "adopt";
	public static final float ACCURACY_FOR_FIRST_CACHED_WIFI_LOCATION = 500.f;

	private static final int MAX_COUNT_SAME_LOCATION = 3;
	private static final int MAX_COUNT_CDMA_CELL_LOCATION_RECEIVE = 3;
	
	private LocationManager locationManager;
	private WakeLock wakelock;
	private HashMap<String, Location> locations = new HashMap<String, Location>();
	private float maxAccuracy = Float.MAX_VALUE;
	private String maxAccuracyProvider;
	private Config config;
	private AppConfig appConfig;
	private String urlOfShowSPModeDialog = null;
	private String encryptedFelicaKazasuID = null;
	public Picture screenShot;
	private ColoplCellLocationListener cellLocationListener;
	private String urlForAuthorizeDoCoMoAPI;
	private boolean isResultInFailureDoCoMOAPI;
	private boolean isRequiredVersionDirty = false;
	
	
	private Location latestCellBasedLocation; // 基地局で取れた位置
	private Location firstNetworkLocation;   // 
	private Location previousNWLocation;  // 前回の位置(GPS or Network)
	private int sameLocationCount;      // 同じ位置が取れた回数
	private int receiveCdmaCellLocationCount; // CdmaCellLocation を受信した回数
	private AnalyticsUtil mAnalytics;
	private UncaughtExceptionHandler mDefaultUEH;

	public static boolean isAvailableC2DM(){
		return Build.VERSION.SDK_INT >= 8;
	}
	
	public HashMap<String, Location> getLocations() {
		return locations;
	}
	
	private ColoplCellLocationListener getColoplCellLocationListener(){
		if( cellLocationListener == null ){
			cellLocationListener = new ColoplCellLocationListener(this);
		}
		return cellLocationListener;
	}

	@Override
	public void onCreate() {
		super.onCreate();
		mDefaultUEH = Thread.getDefaultUncaughtExceptionHandler();
		Thread.setDefaultUncaughtExceptionHandler(this);
		locationManager = (LocationManager)getSystemService(Context.LOCATION_SERVICE);
		PowerManager pm = (PowerManager)getSystemService(Context.POWER_SERVICE);
		wakelock = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, this.getClass().getName());
		config = new Config(this);
		appConfig = new AppConfig(this);
		initAnalytics();
		System.setProperty("http.keepAlive", "false");
		LogUtil.setup(this);
	}

	public boolean releaseWakeLock(){
		if (wakelock != null && wakelock.isHeld()) {
			Log.d("ColoplApplication", "====== releaseWakeLock ======");
			wakelock.release();
			return true;
		}
		return false;
	}
	
	public int startLocationMeasurement() {
		if (allowMockLocation() || isPhoneRooted()) {
			Toast.makeText(this, R.string.mock_location_not_allowed, Toast.LENGTH_LONG).show();
			maxAccuracy = Float.MAX_VALUE;
			locations.clear();
			return LOCATION_MEASUREMENT_NOT_ALLOWED_MOCK;
		}
		
		List<String> providers = locationManager.getProviders(true);
		int result = LOCATION_MEASUREMENT_NG;
			if (isCarrierSoftBank() ){
				if( !isBothLocationProviderEnabled() ){
					return LOCATION_MEASUREMENT_NG_REQUIRED_BOTH_PROVIDER;
				}
				else {
					result = LOCATION_MEASUREMENT_OK;
				}
			}
		else if (!isAnyLocationProviderEnabled() ) { 
			if( isAvailableDoCoMoAPI() ){
				result = LOCATION_MEASUREMENT_ONLY_SPMODE;
			}
			else if( isAUDevice() ){
				result = LOCATION_MEASUREMENT_ONLY_CELLLOCATION;
			}
			else {
				return result;
			}
		}
		else{
			result = LOCATION_MEASUREMENT_OK;
		}
		
		maxAccuracy = Float.MAX_VALUE;
		maxAccuracyProvider = null;
		locations.clear();
		latestCellBasedLocation = null;
		firstNetworkLocation = null;
		
		sameLocationCount = 0;
		
		// WakeLockを有効にする
		wakelock.acquire();
		Log.d("ColoplApplication", "====== acquire WakeLock ======");
		for (String provider : providers) {
			locationManager.requestLocationUpdates(provider, 0, 0, this);
		}
		receiveCdmaCellLocationCount = 0;
		ColoplCellLocationListener.startListenCellLocationChange(this, getColoplCellLocationListener());
		requestDoCoMoLocationInfo();
		LogUtil.v(TAG, "----- startLocationMeasurement -----");
		return result;
	}
	
	public void stopLocationMeasurement(boolean isReleaseWakeLock) {
		if( isReleaseWakeLock ){
			releaseWakeLock();
		}
		if (locationManager != null) {
			locationManager.removeUpdates(this);
		}
		ColoplCellLocationListener.stopListenCellLocationChange(this, getColoplCellLocationListener());
		cleanDoCoMoAsyncTask();
		
		maxAccuracyProvider = null;
		latestCellBasedLocation = null;
		firstNetworkLocation = null;
		sameLocationCount = 0;
		
	}
	
	public float getNowAccuracy(){
		return maxAccuracy;
	}

	@Override
	public void onLocationChanged(Location location) {

		LogUtil.v(TAG, "onLocationChanged = " + location.toString() );

		boolean forceToUpdate = false;
		boolean adoptLatterLocation = false; // これが true だと同じ provider のそれまでの位置精度に関わらず、後勝ちでその provider での最高精度の位置となる。
		boolean isDoubtfulLocation = false;  // 正しい位置かどうか怪しいので、位置情報の更新には利用するが精度が良くても、位置情報取得処理を完了させない
		Location candidateLocation = location;
		
		String provider = location.getProvider();
		boolean isGpsProvider = false;
		boolean isNetworkProvider = false;
		boolean isCellBasedProvider = false;
		if( provider != null ){
			isGpsProvider = provider.equals(LocationManager.GPS_PROVIDER);
			isNetworkProvider = provider.equals(LocationManager.NETWORK_PROVIDER);
			isCellBasedProvider = LocationUtil.isCellbasedLocation(location);
		}
		
		LocationExtras locationExtras = new LocationExtras();
		if( isNetworkProvider ){
			// location の extras 情報を調べる
			locationExtras.setLocation(location);
			
			// １発目が cached/wifi の場合は前回と同じ位置であることが多いので恣意的にもう少し精度を悪くして基地局の位置を採用させるようにしむける。
			if( firstNetworkLocation == null ){
				if( locationExtras.getLocationSource() == LocationExtras.NW_LOCATION_SOURCE_CACHED
						&& locationExtras.getLocationType() == LocationExtras.NW_LOCATION_TYPE_WIFI
						&& location.hasAccuracy()
						&& location.getAccuracy() < ACCURACY_FOR_FIRST_CACHED_WIFI_LOCATION ){
					location.setAccuracy(ACCURACY_FOR_FIRST_CACHED_WIFI_LOCATION);
					isDoubtfulLocation = true;
					LogUtil.v(TAG, "First Cached/Wifi Location. set Accuracyt to " + ACCURACY_FOR_FIRST_CACHED_WIFI_LOCATION );
				}
				LogUtil.v(TAG, "First Network Location");
				LogUtil.showToast(this, "１つ目の cached/wifi は採用しません", Toast.LENGTH_SHORT);
				firstNetworkLocation = location; // 1 発目の nw location を保持
			}
		}

		if( isCellBasedProvider ){
			LogUtil.v(TAG, "Cell based location (*" + receiveCdmaCellLocationCount + ")");
			LogUtil.showToast(this, "基地局の位置を取得しました (*" + receiveCdmaCellLocationCount + "回目)", Toast.LENGTH_LONG);
			latestCellBasedLocation = location;
		}
		else if( isGpsProvider ){
			// GPS の位置情報はすべてに優先し、精度に関わらず必ず最新のものを使う
			forceToUpdate = true;
			LogUtil.v(TAG, "Force To Update");
			LogUtil.v(TAG, "Available Location");
			LogUtil.showToast(this, "gps位置を取得しました。", Toast.LENGTH_SHORT);
		}
		else if( isNetworkProvider ) {
			if( previousNWLocation != null && LocationUtil.isSameLatLon(location, previousNWLocation, false) ){
				// 2 回目以降で前回と同じ位置の場合
				sameLocationCount += 1;
				if( sameLocationCount >= MAX_COUNT_SAME_LOCATION && latestCellBasedLocation != null ){ 
					// 同じのが 3 回来たらきちんと取れていないと判断し、すでに基地局の位置が取れていれば、その精度によらず、基地局の位置情報を採用する
					LogUtil.v(TAG, "Same location. Use CellBasedLocation");
					LogUtil.showToast(this, "同じ位置が" + sameLocationCount + "回取れたので基地局の位置を使います", Toast.LENGTH_LONG);
					forceToUpdate = true;
					candidateLocation = latestCellBasedLocation;
					isGpsProvider = false;
					isNetworkProvider = false;
					isCellBasedProvider = true;
				}
				else{
					// 同じ位置が来たのでカウント中、もしくはカウントが MAX_COUNT_SAME_LOCATION 以上だけど基地局の位置が取れていないとき (この時の位置情報は使わない）
					LogUtil.v(TAG, "Same location count up (" + sameLocationCount + ")");
					LogUtil.showToast(this, "同じ位置が取れました。" + sameLocationCount +"回目", Toast.LENGTH_SHORT);
					return;
				}
			}
			else{
				// １個目もしくは前回と位置が違う場合は有効な位置情報

				if( location != firstNetworkLocation ){
					// ２回目以降で前回とは異なる位置の場合
					// 　nework location は正しい位置である可能性が高いので、精度によらず後勝ちとする
					adoptLatterLocation = true;
					LogUtil.v(TAG, "Through Update Check");
				}

				sameLocationCount = 0;
				previousNWLocation = location;

				LogUtil.v(TAG, "Available Location");
				LogUtil.showToast(this, "network位置を取得しました。", Toast.LENGTH_SHORT);

			}
			
		}
		
		// throughUpdateCheck の値が true でも、updateLocation を呼び出しているのは、最高精度が更新されるかもしれないから
		boolean updateLocation = updateLocation(candidateLocation, forceToUpdate, adoptLatterLocation);

		if( updateLocation ){
			LogUtil.v(TAG, "Update Location");
			locations.put(provider, candidateLocation);
			Intent intent = new Intent(ACTION_CHANGED_LOCATION);
			intent.putExtra(UPDATE_LOCATION_KEY_LOCATION, candidateLocation);
			intent.putExtra(UPDATE_LOCATION_KEY_FORCE_TO_UPDATE, forceToUpdate);
			intent.putExtra(UPDATE_LOCATION_KEY_DOUBTFUL_LOCATION, isDoubtfulLocation);
			intent.putExtra(UPDATE_LOCATION_KEY_ADOPT_LATTER_LOCATION, adoptLatterLocation);
			sendBroadcast(intent);
		}
	}

	@Override
	public void receiveSuccessCdmaCellLocation( ColoplCellLocationListener listener, Location location) {		
		receiveCdmaCellLocationCount += 1;
		if( receiveCdmaCellLocationCount > MAX_COUNT_CDMA_CELL_LOCATION_RECEIVE ){
			ColoplCellLocationListener.stopListenCellLocationChange(this, listener);
		}
		onLocationChanged(location); // LocationManager から位置が取れた時と同じ処理をする。
	}

	@Override
	public void receiveFailedCdmaCellLocation( ColoplCellLocationListener listener) {
		ColoplCellLocationListener.stopListenCellLocationChange(this, listener);
	}

	private DoCoMoAsyncTask docomoAsyncTask;
	public boolean requestDoCoMoLocationInfo() {
		if( !DoCoMoAPI.isAvailableDoCoMoAPI(this) ){
			return false;
		}
		isResultInFailureDoCoMOAPI = false;
		clearDoCoMoLocationInfo();
		cleanDoCoMoAsyncTask();
		docomoAsyncTask = new DoCoMoAsyncTask(this);
		docomoAsyncTask.setDelegate(this);
		docomoAsyncTask.execute();
		return true;
	}
	
	public void cleanDoCoMoAsyncTask(){
		if( docomoAsyncTask != null ){
			docomoAsyncTask.cancel(true);
			docomoAsyncTask.setDelegate(null);
		}
	}
	
	@Override
	public void receiveSuccessDoCoMoLocationInfo(DoCoMoLocationInfo docomoLocationInfo) {
		Log.d(TAG, "receiveSuccessDoCoMoLocationInfo");
		Feature feature = docomoLocationInfo.getFeature();
		Location location = feature.getLocation();
		isResultInFailureDoCoMOAPI = false;
		onLocationChanged(location); // LocationManager から位置が取れた時と同じ処理をする。
	}

	@Override
	public void receiveErrorDoCoMoLocationInfo(DoCoMoLocationInfo docomoLocationInfo) {
		isResultInFailureDoCoMOAPI = true;
		ResultInfo resultInfo = docomoLocationInfo.getResultInfo();
		urlForAuthorizeDoCoMoAPI = resultInfo.getUrlForAuthorize();
	}

	public boolean isResultInFailureDoCoMOAPI(){
		return isResultInFailureDoCoMOAPI;
	}
	
	public void clearDoCoMoLocationInfo(){
		urlForAuthorizeDoCoMoAPI = null;
	}
	
	public String getUrlForAuthorizeDoCoMoAPI(){
		return urlForAuthorizeDoCoMoAPI;
	}
	
	/**
	 * 渡された location の精度が startLocationMeasurement が呼ばれて以来、一番良い精度ものであれば true を返す。
	 * ただし、 forceUpdate のときはこれまでの位置情報をすべて破棄し、かならず true を返す。
	 * @param location
	 * @param forceUpdate
	 * @param adoptLatterLocation
	 * @return
	 */
	private boolean updateLocation(Location location, boolean forceUpdate, boolean adoptLatterLocation ){
		boolean update = false;

		String provider = location.getProvider();
		if( provider == null ){
			return false;
		}
		
		// ひとつ目の位置情報もしくは forceUpdate が true のときは、location を位置登録に使う位置情報とする
		if( forceUpdate || locations.size() == 0 ){
			update = true;
			if( forceUpdate ){
				locations.clear();
			}
			if( location.hasAccuracy() ){
				maxAccuracy = location.getAccuracy();
				maxAccuracyProvider = provider;
			}
		}
		else if( location.hasAccuracy() ){
			float nowAccuracy = location.getAccuracy();
			if( nowAccuracy <= maxAccuracy ){
				update = true;
				maxAccuracy = nowAccuracy;
				maxAccuracyProvider = provider;
			}
			else if( adoptLatterLocation ) {
				if( maxAccuracyProvider.equals(provider) ){
					// 今回の位置情報のプロバイダが現在の最高精度の位置情報と同じプロバイダで、新しいものを採用するケースは
					// 精度を更新する
					update = true; 
					maxAccuracy = nowAccuracy;
				}
			}
		}
		return update;
	}

	@Override
	public void onProviderDisabled(String provider) {
	}

	@Override
	public void onProviderEnabled(String provider) {
	}

	@Override
	public void onStatusChanged(String provider, int status, Bundle extras) {
		String providerJp = provider;
		if (provider.equals(LocationManager.NETWORK_PROVIDER)) {
			providerJp = "ネットワークを使った位置情報サービス";
		}
		String message;
		if (status == 0) {
			message = "使用できなく";
		} else if (status == 1) {
			message = "一時的に使用できなく";
		} else {
			message = "使用できるように";
		}
		Toast.makeText(this, providerJp + "が" + message + "なりました", Toast.LENGTH_LONG).show();
	}

	public boolean isAnyLocationProviderEnabled() {
		return isGPSLocationEnabled() || isNetworkLocationEnabled();
	}

	public boolean isBothLocationProviderEnabled() {
		return isGPSLocationEnabled() && isNetworkLocationEnabled();
	}
	
	public boolean isNetworkLocationEnabled(){
		return locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
	}
	
	public boolean isGPSLocationEnabled(){
		return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
	}
	
	/**
	 * デバイスがエミュレーターかどうかを判定
	 * 
	 * @return true if the current device is an emulator and false otherwise
	 */
	public static boolean isEmulator() {
		return (Build.PRODUCT.equals("sdk") || Build.PRODUCT
				.equals("google_sdk"));
	}

	/**
	 * ネットワークに接続されているかどうかをboolで返す
	 * 
	 * @return true if network is connected and false otherwise
	 */
	public boolean networkIsConnected() {
		ConnectivityManager con = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo net = con.getActiveNetworkInfo();
		return (net != null && net.isConnected());
	}
	
	public boolean isBackgroundDataSetting() {
		ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
		return cm != null && cm.getBackgroundDataSetting() == true;
	}
		
	public Config getConfig(){
		return config;
	}
	
	public AppConfig getAppConfig(){
		return appConfig;
	}
	
	public boolean isFirstLaunch() {
		return ! getConfig().hasSettings();
	}

	// 使用中のキャリアが DoCoMo かどうか
	public boolean isCarrierDoCoMo() {
		String carrierName = ((TelephonyManager)getSystemService(TELEPHONY_SERVICE)).getNetworkOperatorName();
		if( carrierName.toUpperCase().indexOf("DOCOMO") != -1 ){
			return true;
		}   
		return false;
	}

	// 使用中のキャリアが Softbank かどうか
	public boolean isCarrierSoftBank() {
		String carrierName = ((TelephonyManager)getSystemService(TELEPHONY_SERVICE)).getNetworkOperatorName();
		if( carrierName.toUpperCase().indexOf("SOFTBANK") != -1 ){
			return true;
		}   
		return false;
	}

	// モバイル接続(3G 回線かどうか) 
	public boolean isMobileConnectivity() {
		ConnectivityManager cm = (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
		if (cm == null) {
			return false;
		}
		
		NetworkInfo ni = cm.getActiveNetworkInfo();
		if (ni == null) {
			return false;
		}
		
		return ni.getType() == ConnectivityManager.TYPE_MOBILE;
	}
	
	public void setUrlOfShowSPModeDialog(String url){
		urlOfShowSPModeDialog = url;
	}
	
	public String getUrlOfShowSPModeDialog(){
		return urlOfShowSPModeDialog;
	}
	
	public void setEncryptedFelicaKazasuID(String id){
		encryptedFelicaKazasuID = id;
	}
	
	public String getEncryptedFelicaKazasuID(){
		return encryptedFelicaKazasuID;
	}

	public Uri imageUri;
	public void setImageUri(Uri image) {
		imageUri = image;
	}
	
	public void setConfigDirty(boolean isDirty){
		isRequiredVersionDirty = isDirty;
	}
	
	private Boolean updateRequired = null;
	public boolean isUpdateRequired(){
		if( updateRequired == null || isRequiredVersionDirty ){
			updateRequired = getConfig().isUpdateRequired();
			isRequiredVersionDirty = false;
		}
		return updateRequired;
	}

	public boolean isReleaseBuild(){
		if( isRelease != null ){
			return isRelease;
		}
		isRelease = false;
		try {
			PackageManager pm = getPackageManager();
			PackageInfo pi = pm.getPackageInfo(getPackageName(), PackageManager.GET_SIGNATURES);
			for (Signature sig : pi.signatures) {
				if (sig.hashCode() == HASH_OF_SIG_RELEASE ) {
					isRelease = true;
				}	
			}	
		}
		catch (Exception e) {
			Log.w("Exception thrown when detecting if app is signed by a release keystore.", e);
			// Return true if we can't figure it out, just to play it safe
			isRelease = true;
		}
		return isRelease;
	}

	public boolean hasSuitableLocationForAutoRegister() {
		Location location = LocationUtil.getMostAccurateLocation(locations);
		if( LocationUtil.isSuitableForAutoRegister(location) ){
			return true;
		}
		return false;
	}

	
	public boolean isAUDevice() {
		String carrier = Build.BRAND;
		return carrier.equalsIgnoreCase("KDDI");
	}
	
	
	public boolean isAvailableDoCoMoAPI(){
		return isCarrierDoCoMo() && isMobileConnectivity();
	}
	
	/**
	 * 疑似ロケーション許可設定が有効かどうかをboolで返す
	 * 
	 * @return 疑似ロケーション許可設定が有効かどうか
	 */
	public boolean allowMockLocation() {
		return (Settings.Secure.getInt(getContentResolver(), Settings.Secure.ALLOW_MOCK_LOCATION, 0) == 1);
	}

	/**
	 * Analyticsの初期化
	 */
	private void initAnalytics() {
		mAnalytics = new AnalyticsUtil(getApplicationContext());
	}

	/**
	 * Analyticsのインスタンスの取得
	 * @return
	 */
	public AnalyticsUtil getAnalyticsUtil() {
		return mAnalytics;
	}

	@Override
	public void uncaughtException(Thread thread, Throwable ex) {
		if (mAnalytics == null) {
			initAnalytics();
		}
		String className = ex.getClass().getName();
		mAnalytics.setCustomVar(AnalyticsUtil.SLOT_NO1, "exceptionName", className, AnalyticsUtil.SCOPE_PAGE);
		mAnalytics.setCustomVar(AnalyticsUtil.SLOT_NO2, "exceptionMessage", ex.getMessage(), AnalyticsUtil.SCOPE_PAGE);
		Throwable cause = ex.getCause();
		if (cause != null) {
			mAnalytics.setCustomVar(AnalyticsUtil.SLOT_NO3, "causeName", cause.getClass().getName(), AnalyticsUtil.SCOPE_PAGE);
			mAnalytics.setCustomVar(AnalyticsUtil.SLOT_NO4, "causeMessage", cause.getMessage(), AnalyticsUtil.SCOPE_PAGE);
		}
		String versionName = "";
		try {
			versionName = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_META_DATA).versionName;
		} catch (NameNotFoundException e) {
		}
		mAnalytics.trackPageView("/error/abort/" + className + "/a/" + versionName);
		mDefaultUEH.uncaughtException(thread, ex);
	}
	
	/**
	 * Android 端末がroot化されているかどうかを判定する
	 * 
	 * @return root化されているか
	 */
	public boolean isPhoneRooted() {
		// get from build info
	    String buildTags = android.os.Build.TAGS;
	    if (buildTags != null && buildTags.contains("test-keys")) {
	    	return true;
	    }
	    
	    try {
	    	// check if /system/app/Superuser.apk is present
	    	File file = new File("/system/app/Superuser.apk");
	    	if (file.exists()) {
	    		return true;
	    	}
	    	file = new File("/system/app/SuperUser.apk");
	    	if (file.exists()) {
	    		return true;
	    	}
	    	// suコマンドの存在有無
	    	file = new File("/system/bin/su");
	    	if (file.exists()) {
	    		return true;
	    	}
	    	file = new File("/system/xbin/su");
	    	if (file.exists()) {
	    		return true;
	    	}
	    } catch (Exception e) {
	    	// ignore
	    }
	    
	    /*
	    try {
			Process proc = Runtime.getRuntime().exec(new String[] {"$PATH"});
			proc.waitFor();
			// パスが通っているフォルダにsuが無いか調べる
			return true;
		} catch (Exception e) {		
			// ignore
		}
		*/
	    return false;
	}
}
