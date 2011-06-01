package jp.colopl;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import org.json.JSONException;
import org.json.JSONObject;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.IBinder;

public class NotificationService extends Service {

	private Timer timer;
	private Config config;
	static final String ACTION_CHANGED_NOTIFICATION = "actionChangedNotification";
	static final String ACTION_SHOW_NOTIFICATION = "actionShowNotification";
	
	@Override
	public IBinder onBind(Intent arg0) {
		return null;
	}

	@Override
	public void onStart(Intent intent, int startId) {
		super.onStart(intent, startId);
		config = new Config(this.getApplicationContext());
		timer = new Timer();
		timer.schedule(new NotificationTask(), 0,  60 * 1000);
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		timer.cancel();
	}
	
	private class NotificationTask extends TimerTask {
		@Override
		public void run() {
			String mainToken = config.getSession().getSid();
			if (mainToken == null) {
				return;
			}
			String cookie = config.getAndroidTokenCookieName() + "=" + config.generateToken();
			String response = HTTP.get(config.getUrlOfNotificationCount() + mainToken, cookie);
			try {
				JSONObject json = new JSONObject(response);
				JSONObject countJson = json.getJSONObject("latestCount");
				if (countJson != null) {
					int count = countJson.getInt("count");
					Intent intent = new Intent(ACTION_CHANGED_NOTIFICATION);
					intent.putExtra("notification", count);
					sendBroadcast(intent);
					if (count > 0) {
						notifyActivity();
					}
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		private void notifyActivity() {
			ActivityManager activityManager = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
			List<RunningAppProcessInfo> apps = activityManager.getRunningAppProcesses();
			if (apps != null) {
				for (RunningAppProcessInfo app : apps) {
					if (getApplicationInfo().processName.equals(app.processName)) {
						if (app.importance == RunningAppProcessInfo.IMPORTANCE_SERVICE) {
							//Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(config.getUrlOfNotificationPage()));
							//Intent i = new Intent(getApplicationContext(), MainActivity.class);
							Intent intent = new Intent(ACTION_SHOW_NOTIFICATION);
							// BroadCastの方がよいかも
							PendingIntent pending = PendingIntent.getBroadcast(NotificationService.this, 0, intent, PendingIntent.FLAG_ONE_SHOT);
							Notification n = new Notification(R.drawable.icon, "新着情報が届きました", System.currentTimeMillis());
							n.setLatestEventInfo(NotificationService.this, getString(R.string.app_name), getString(R.string.notification_arrival), pending);
							NotificationManager manager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
							manager.notify(R.string.app_name, n);
						}
						return;
					}
				}
			}
		}
	}
}
