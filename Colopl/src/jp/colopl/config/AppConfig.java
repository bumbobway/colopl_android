package jp.colopl.config;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import jp.colopl.ColoplApp;
import jp.colopl.util.HTTP;
import android.content.Context;
import android.content.SharedPreferences;

public class AppConfig {

	private static String JSON_APP_ID = "id";
	private static String JSON_APP_NAME = "shortName";
	private static String JSON_APP_URL = "url";
	private static String JSON_APP_ICON_URL = "imageUrl";
	private static String PREFERENCE_NAME = "jp.colopl.appconfig";
	
	private Context context;

	public AppConfig(Context context) {
		this.context = context;
	}
	
	public boolean updateConfig(String applicationsUrl) {
		String data = null;
		boolean updatedConfig = false;
		try {
			data = HTTP.get(applicationsUrl, null);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		if (data != null) {
			updatedConfig = true; 
			SharedPreferences prefs = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE);
			prefs.edit().putString("applicationsUrl", data).commit();
		}
		
		return updatedConfig;
	}
	
	public List<ColoplApp>getApps() {
		List<ColoplApp> apps = null;
		SharedPreferences prefs = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE);
		String data = prefs.getString("applicationsUrl", null);
		if (data != null) {
			try {
				apps = new ArrayList<ColoplApp>();
				JSONObject jsonObj = new JSONObject(data);
				JSONArray jsonArray = jsonObj.getJSONArray("entry");
				for (int i = 0; i < jsonArray.length(); i++) {
					JSONObject json = (JSONObject) jsonArray.get(i);
					String id = json.getString(JSON_APP_ID);
					String name = json.getString(JSON_APP_NAME);
					String url = json.getString(JSON_APP_URL);
					String iconUrl = json.getString(JSON_APP_ICON_URL);
					ColoplApp app = new ColoplApp(id, name, url, iconUrl);
					apps.add(app);
				}
			} catch (JSONException e) {
				e.printStackTrace();
			} catch (NullPointerException e){
				e.printStackTrace();
			} 
		}
		return apps;
	}
}
