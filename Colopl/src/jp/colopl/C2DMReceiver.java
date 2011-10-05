package jp.colopl;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;

import jp.colopl.config.Config;
import jp.colopl.notification.NotificationService;
import jp.colopl.util.Crypto;
import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONException;
import org.json.JSONObject;

import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import com.google.android.c2dm.C2DMBaseReceiver;
import com.google.android.c2dm.C2DMessaging;

public class C2DMReceiver extends C2DMBaseReceiver {

	public static final String ACTION_RECEIVED_C2DM_NOTIFICATION = "actionReceivedNotification";
	
	public C2DMReceiver() {
        super(Config.C2DM_SENDER_ID);
    }
	
	@Override
	public void onRegistered(Context context, final String registrationId)
			throws IOException {
		super.onRegistered(context, registrationId);
		final Config config = new Config(context);
		List<NameValuePair> postData = new ArrayList<NameValuePair>();
		postData.add(new BasicNameValuePair("mainToken", config.getSession().getSid()));
		postData.add(new BasicNameValuePair("deviceToken", registrationId));
		String response = HTTP.post(config.getUrlOfNotificationDevicePost(), postData, createCookies(config));
		if (response != null) {
			JSONObject json = null;
			try {
				json = new JSONObject(response);
				String code = json.getString("code");
				if (code.equals("100")) {
					config.setC2DMRegistrationId(registrationId);
				} else {
					C2DMessaging.unregister(context);
				}
			} catch (JSONException e) {
				C2DMessaging.unregister(context);
			}
		} else {
			C2DMessaging.unregister(context);
		}
	}
	
	@Override
	public void onUnregistered(Context context) {
		super.onUnregistered(context);
		Config config = new Config(context);
		List<NameValuePair> postData = new ArrayList<NameValuePair>();
		postData.add(new BasicNameValuePair("mainToken", config.getSession().getSid()));
		String response = HTTP.post(config.getUrlOfNotificationDeviceDelete(), postData, createCookies(config));
		if (response != null) {
			JSONObject json = null;
			try {
				json = new JSONObject(response);
				String code = json.getString("code");
				if (code.equals("100")) {
					Log.d("C2DMReceiver#onUnregistered", "削除成功");
				}
			} catch (JSONException e) {
				//
			}
		}
	}

	@Override
	protected void onMessage(Context context, Intent intent) {
		String str = null;
		try {
			str = URLDecoder.decode(intent.getStringExtra("message"), "utf-8");
		} catch (UnsupportedEncodingException e1) {
			e1.printStackTrace();
		}
		if (str != null) {
			JSONObject json = null;
			try {
				json = new JSONObject(str);
				String count = json.optString("latestNotificationCount", "0");
				Intent notification = new Intent(NotificationService.ACTION_CHANGED_NOTIFICATION);
				notification.putExtra(NotificationService.EXTRA_NOTIFICATION_COUNT, Integer.parseInt(count));
				sendBroadcast(notification);
				String subject = json.optString("subject");
				String message = json.optString("message");
				String url = json.optString("url");
				notifyActivity(subject, message, url);
			} catch (JSONException e) {
				//
			}
		}
	}

	@Override
	public void onError(Context context, String errorId) {
		Log.d("errorId:", errorId);
	}

	private List<String> createCookies(Config config) {
		List<String> cookies = new ArrayList<String>();
		cookies.add(config.getAndroidTokenCookieName() + "=" + config.generateToken());
		cookies.add(config.getAppVersionCookieName() + "=" + config.getVersionCode());
		cookies.add(config.getAppTypeCookieName() + "=" + config.getAppTypeCookieValue());
		if (Config.debuggable) {
			long currentTime = System.currentTimeMillis();
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
				cookies.add("_dyhsiuj" + "=" + value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			cookies.add("_yomr" + "=" + String.valueOf(currentTime));
		}
		return cookies;
	}
	
	private void notifyActivity(String subject, String message, String url) {
		ActivityManager activityManager = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
		List<RunningAppProcessInfo> apps = activityManager.getRunningAppProcesses();
		if (apps != null) {
			for (RunningAppProcessInfo app : apps) {
				if (getApplicationInfo().processName.equals(app.processName)) {
					if (app.importance == RunningAppProcessInfo.IMPORTANCE_SERVICE
							|| app.importance == RunningAppProcessInfo.IMPORTANCE_BACKGROUND) {
						Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("colopl://colopl.jp/notification"));
						PendingIntent pending = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT);
						Notification n = new Notification(R.drawable.icon, subject, System.currentTimeMillis());
						n.setLatestEventInfo(this, getString(R.string.app_name), message, pending);
						NotificationManager manager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
						manager.notify(R.string.app_name, n);
					} else {
						Intent notification = new Intent(ACTION_RECEIVED_C2DM_NOTIFICATION);
						notification.putExtra("subject", subject);
						notification.putExtra("message", message);
						notification.putExtra("url", url);
						sendBroadcast(notification);
					}
					break;
				}
			}
		}
	}
}
