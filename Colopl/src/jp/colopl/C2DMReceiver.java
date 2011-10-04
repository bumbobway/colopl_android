package jp.colopl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONException;
import org.json.JSONObject;

import jp.colopl.config.Config;
import jp.colopl.util.Crypto;
import jp.colopl.util.HTTP;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.util.Log;
import android.widget.Toast;

import com.google.android.c2dm.C2DMBaseReceiver;
import com.google.android.c2dm.C2DMessaging;

public class C2DMReceiver extends C2DMBaseReceiver {

	public C2DMReceiver() {
        super(Config.C2DM_SENDER_ID);
    }
	
	@Override
	public void onRegistered(Context context, String registrationId)
			throws IOException {
		super.onRegistered(context, registrationId);
		Config config = new Config(context);
		List<NameValuePair> postData = new ArrayList<NameValuePair>();
		postData.add(new BasicNameValuePair("mainToken", config.getSession().getSid()));
		postData.add(new BasicNameValuePair("deviceToken", registrationId));
		String response = HTTP.post(config.getUrlOfNotificationDevicePost(), postData, createCookies(config));
		if (response != null) {
			JSONObject json = null;
			try {
				json = new JSONObject(response);
				String code = json.getString("code");
				if (!code.equals("100")) {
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
		String str = intent.getStringExtra("message");
		Toast.makeText(context, str, Toast.LENGTH_LONG).show();
		Log.d("+++++++++++++++++++++++++++message:", str);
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
}
