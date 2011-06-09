package jp.colopl.notification;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import jp.colopl.R;
import jp.colopl.config.Config;
import jp.colopl.util.HTTP;
import android.app.ListActivity;
import android.os.Bundle;
import android.os.Handler;

public class NotificationListActivity extends ListActivity implements Runnable {

	private Config config;
	private Handler handler = new Handler();
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		config = new Config(this.getApplicationContext());
		setContentView(R.layout.notification_list);
		new Thread(this).start();
	}

	@Override
	public void run() {
		String url = "http://stg.pl.colopl.jp/c/p/notification/sp/latest/list?mainToken=" + config.getSession().getSid();
		String cookie = config.getAndroidTokenCookieName() + "=" + config.generateToken();
		String response = HTTP.get(url, cookie);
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
		handler.post(new Runnable() {
			@Override
			public void run() {
				NotificationAdapter adapter = new NotificationAdapter(NotificationListActivity.this, R.layout.notification_list_row, list);
				getListView().setAdapter(adapter);
			}
		});
	}
	
}
