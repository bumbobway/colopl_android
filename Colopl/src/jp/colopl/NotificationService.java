package jp.colopl;

import java.util.Timer;
import java.util.TimerTask;

import org.json.JSONException;
import org.json.JSONObject;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

public class NotificationService extends Service {

	private Timer timer;
	private Config config;
	static final String ACTION_CHANGED_NOTIFICATION = "actionChangedNotification";
	
	@Override
	public IBinder onBind(Intent arg0) {
		return null;
	}

	@Override
	public void onStart(Intent intent, int startId) {
		super.onStart(intent, startId);
		config = new Config(this.getApplicationContext());
		timer = new Timer();
		timer.schedule(new NotificationTask(), 0, 5 * 60 * 1000);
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
					if (count == 0) return;
					Intent intent = new Intent(ACTION_CHANGED_NOTIFICATION);
					intent.putExtra("notification", count);
					sendBroadcast(intent);
					notifyActivity();
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		private void notifyActivity() {
			Intent intent = new Intent(getApplicationContext(), MainActivity.class);
			PendingIntent pending = PendingIntent.getActivity(NotificationService.this, 0, intent, 0);
			Notification n = new Notification();
			n.setLatestEventInfo(getApplicationContext(), getString(R.string.app_name), getString(R.string.notification_arrival), pending);
			NotificationManager manager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
			manager.notify(1, n);
		}
	}
}
