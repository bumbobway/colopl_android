package jp.colopl.util;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.util.Log;

import com.google.android.apps.analytics.GoogleAnalyticsTracker;

/**
 * イベント：http://code.google.com/intl/ja/apis/analytics/docs/tracking/eventTrackerGuide.html#Values
 * カスタム変数：http://code.google.com/intl/ja/apis/analytics/docs/tracking/gaTrackingCustomVariables.html
 * @author devuser1
 *
 */
public class AnalyticsUtil {
	
	private static final String TAG = "AnalyticsUtil";

	public static int SCOPE_USER = 1;
	public static int SCOPE_SESSION = 2;
	public static int SCOPE_PAGE = 3;
	
	public static int SLOT_NO1 = 1;
	public static int SLOT_NO2 = 2;
	public static int SLOT_NO3 = 3;
	public static int SLOT_NO4 = 4;
	public static int SLOT_NO5 = 5;
	
	private GoogleAnalyticsTracker mTracker;
	private Context mContext;
	
	private int mInterval = 60;
	private String mCode = "UA-7748619-15";
	
	public AnalyticsUtil(Context context) {
		this(context, true);
	}

	public AnalyticsUtil(Context context, boolean autoStart) {
		mTracker = GoogleAnalyticsTracker.getInstance();
		mContext = context;
		if (autoStart) {
			startNewSession(mInterval);
		}
	}
	
	public void startNewSession() {
		Log.d(TAG, "startNewSession:" + mCode);
		mTracker.startNewSession(mCode, mContext);
	}
	
	public void startNewSession(int interval) {
		Log.d(TAG, "startNewSession:" + mCode + ":" + interval);
		mTracker.startNewSession(mCode, interval, mContext);
	}
	
	public void stopSession() {
		Log.d(TAG, "stopSession");
		mTracker.stopSession();
	}
	
	public void trackPageView(String page) {
		Log.d(TAG, "trackPageView:" + page);
		mTracker.trackPageView(page);
	}
	
	public void trackEvent(String category, String action) {
		trackEvent(category, action, "");
	}
	
	public void trackEvent(String category, String action, String label) {
		trackEvent(category, action, label, 1);
	}
	
	public void trackEvent(String category, String action, String label, int value) {
		Log.d(TAG, "trackEvent:" + category + ":" + action + ":" + label + ":" + value);
		mTracker.trackEvent(category, action, label, value);
	}
	
	public void setCustomVar(int slot, String key, String value, int scope) {
		Log.d(TAG, "setCustomVar:" + slot + ":" + key + ":" + value + ":" + scope);
		mTracker.setCustomVar(slot, key, value, scope);
	}
	
	public void dispatch() {
		Log.d(TAG, "dispatch");
		mTracker.dispatch();
	}

	public String getVersionName() {
		String versionName = "";
		try {
			versionName = mContext.getPackageManager().getPackageInfo(mContext.getPackageName(), PackageManager.GET_META_DATA).versionName;
		} catch (NameNotFoundException e) {
		}
		return versionName;
	}
}