package jp.colopl.config;

import java.util.ArrayList;
import java.util.List;

import jp.colopl.ColoplApp;
import jp.colopl.util.HTTP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class AppConfig {

	private static final String JSON_APP_ID = "id";
	private static final String JSON_APP_NAME = "shortName";
	private static final String JSON_APP_URL = "url";
	private static final String JSON_APP_ICON_URL = "imageUrl";
	
	private Context context;

	public AppConfig(Context context) {
		this.context = context;
	}
	
	
	public boolean updateConfig(String applicationsUrl) {
		
		boolean updatedConfig = false;
		String data = HTTP.get(applicationsUrl, null);

		if (data != null) {
			updatedConfig = true; 
			SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
			prefs.edit().putString("applicationsList", data).commit();
		}
		
		return updatedConfig;
	}
	
	public List<ColoplApp>getApps() {
		List<ColoplApp> apps = null;
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		String data = prefs.getString("applicationsList", null);
		try {
			apps = new ArrayList<ColoplApp>();
			JSONObject jsonObj = new JSONObject(data);
			try {
				JSONArray jsonArray = jsonObj.getJSONArray("entry");
				for (int i = 0; i < jsonArray.length(); i++) {
					JSONObject json = (JSONObject) jsonArray.get(i);
					ColoplApp app = coloplAppFromJsonObject(json);
					apps.add(app);
				}
			} catch (JSONException e) { // app がひとつの時は entry は Array ではなくて Object になっている
				JSONObject json = jsonObj.getJSONObject("entry");
				ColoplApp app = coloplAppFromJsonObject(json);
				apps.add(app);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return apps;
	}
	
	private ColoplApp coloplAppFromJsonObject(JSONObject json) throws JSONException{
		String id = json.getString(JSON_APP_ID);
		String name = json.getString(JSON_APP_NAME);
		String url = json.getString(JSON_APP_URL);
		String iconUrl = json.getString(JSON_APP_ICON_URL);
		return new ColoplApp(id, name, url, iconUrl);
	}
}
