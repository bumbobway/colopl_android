package jp.colopl.notification;

import java.util.ArrayList;
import java.util.List;

import jp.colopl.ColoplApplication;
import jp.colopl.R;
import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import org.json.JSONObject;

import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;

public class NotificationService extends Service {

	public static final String ACTION_CHANGED_NOTIFICATION = "actionChangedNotification";
	public static final String EXTRA_NOTIFICATION_COUNT = "extraNotificationCount";
	private Handler handler = new Handler();
	private static long DELAY_TIME = 5 * 60 * 1000;
	
	protected Config getConfig() {
		return ((ColoplApplication) getApplication()).getConfig();
	}
	
	@Override
	public IBinder onBind(Intent arg0) {
		return null;
	}

	@Override
	public void onStart(Intent intent, int startId) {
		super.onStart(intent, startId);
		handler.post(task);
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		handler.removeCallbacks(task);
	}
	
	private Runnable task = new  Runnable() {
		@Override
		public void run() {
			if( ! ((ColoplApplication) getApplicationContext()).isBackgroundDataSetting() ){
				String mainToken = getConfig().getSession().getSid();
				if (mainToken == null) {
					return;
				}
				List<String> cookies = new ArrayList<String>();
				cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
				String response = HTTP.get(getConfig().getUrlOfNotificationCount() + mainToken, cookies);
				try {
					JSONObject json = new JSONObject(response);
					JSONObject countJson = json.getJSONObject("latestCount");
					if (countJson != null) {
						int count = countJson.getInt("count");
						Intent intent = new Intent(ACTION_CHANGED_NOTIFICATION);
						intent.putExtra(EXTRA_NOTIFICATION_COUNT, count);
						sendBroadcast(intent);
						if (count > 0) {
							notifyActivity();
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			handler.postDelayed(this, DELAY_TIME);
		}
		private void notifyActivity() {
			ActivityManager activityManager = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
			List<RunningAppProcessInfo> apps = activityManager.getRunningAppProcesses();
			if (apps != null) {
				for (RunningAppProcessInfo app : apps) {
					if (getApplicationInfo().processName.equals(app.processName)) {
						if (app.importance == RunningAppProcessInfo.IMPORTANCE_SERVICE
								|| app.importance == RunningAppProcessInfo.IMPORTANCE_BACKGROUND) {
							Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("colopl://colopl.jp/notification"));
							PendingIntent pending = PendingIntent.getActivity(NotificationService.this, 0, intent, PendingIntent.FLAG_ONE_SHOT);
							Notification n = new Notification(R.drawable.icon, getString(R.string.notification_arrival), System.currentTimeMillis());
							n.setLatestEventInfo(NotificationService.this, getString(R.string.app_name), getString(R.string.notification_new), pending);
							NotificationManager manager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
							manager.notify(R.string.app_name, n);
						}
						return;
					}
				}
			}
		}
	};
}
