package jp.colopl.notification;

import java.util.ArrayList;
import java.util.List;

import jp.colopl.R;
import jp.colopl.config.Config;
import jp.colopl.util.HTTP;
import jp.colopl.view.ImageButton;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.android.zippy.SharedPreferencesCompat;

import jp.colopl.ColoplApplication;
import jp.colopl.R;
import jp.colopl.config.Config;
import jp.colopl.util.HTTP;
import jp.colopl.view.ImageButton;
import android.app.ListActivity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ListView;
import android.widget.TextView;

public class NotificationListActivity extends ListActivity implements Runnable {

	private Handler handler = new Handler();
	private TextView emptyText;
	private ImageButton closeButton;
	
	private BroadcastReceiver receiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			new Thread(NotificationListActivity.this).start();
		}
	};

	protected Config getConfig() {
		return ((ColoplApplication) getApplication()).getConfig();
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
		IntentFilter filter = new IntentFilter(NotificationService.ACTION_CHANGED_NOTIFICATION);
		registerReceiver(receiver, filter);
		setContentView(R.layout.notification_list);
		emptyText = (TextView)findViewById(android.R.id.empty);
		emptyText.setText(R.string.notification_loading);
		closeButton = (ImageButton)findViewById(R.id.button_close);
		closeButton.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});
		String response = getLastResponse();
		if (response != null) {
			List<JSONObject> list = convertToList(response);
			NotificationAdapter adapter = new NotificationAdapter(NotificationListActivity.this, R.layout.notification_list_row, list, 0);
			getListView().setAdapter(adapter);
		}
		new Thread(this).start();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		unregisterReceiver(receiver);
	}
	
	@Override
	protected void onListItemClick(ListView l, View v, int position, long id) {
		super.onListItemClick(l, v, position, id);
		Intent data = new Intent();
		TextView tv = (TextView)v.findViewById(R.id.notification_url);
		CharSequence url = tv.getText();
		if( TextUtils.isEmpty(url) ){
			return;
		}
		data.putExtra("url", url);
		setResult(RESULT_OK, data);
		finish();
	}

	@Override
	public void run() {
		String mainToken = getConfig().getSession().getSid();
		String url = getConfig().getUrlOfNotificationList() + mainToken + "&count=20";
		List<String> cookies = new ArrayList<String>();
		cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
		ColoplApplication application = (ColoplApplication) getApplication();
		cookies.add(application.getConfig().getAppVersionCookieName() + "=" + getConfig().getVersionCode());
		String response = HTTP.get(url, cookies);
		final List<JSONObject> list = new ArrayList<JSONObject>();
		try {
			JSONObject json = new JSONObject(response);
			final int count = json.getJSONObject("latestCount").getInt("count");
			JSONArray array = json.getJSONArray("latestList");
 			for (int i = 0; i < array.length(); i++) {
				JSONObject o = (JSONObject)array.get(i);
				list.add(o);
			}
 			handler.post(new Runnable() {
 				@Override
 				public void run() {
 					NotificationAdapter adapter = new NotificationAdapter(NotificationListActivity.this, R.layout.notification_list_row, list, count);
 					getListView().setAdapter(adapter);
 					emptyText.setText(R.string.notification_empty_list);
 				}
 			});
		} catch (Exception e) {
			e.printStackTrace();
		}
		setLastResponse(response);
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("mainToken", mainToken));

		String postResponse = HTTP.post(getConfig().getUrlOfNotificationClear(), postData, cookies);
		if (postResponse != null) {
			Log.i("Notification Clear", postResponse);
		}
	}
	
	private List<JSONObject> convertToList(String response) {
		final List<JSONObject> list = new ArrayList<JSONObject>();
		try {
			JSONObject json = new JSONObject(response);
			JSONArray array = json.getJSONArray("latestList");
 			for (int i = 0; i < array.length(); i++) {
				JSONObject o = (JSONObject)array.get(i);
				list.add(o);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}
	
	private void setLastResponse(String response) {
		SharedPreferences preferences = PreferenceManager
				.getDefaultSharedPreferences(getApplicationContext());
		SharedPreferencesCompat.apply(preferences.edit().putString("notificationList", response));
	}
	
	private String getLastResponse() {
		SharedPreferences preferences = PreferenceManager
				.getDefaultSharedPreferences(getApplicationContext());
		return preferences.getString("notificationList", null);
	}
}
