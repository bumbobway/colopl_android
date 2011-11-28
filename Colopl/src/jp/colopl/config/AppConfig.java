package jp.colopl.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import jp.colopl.ColoplApp;
import jp.colopl.ColoplApplication;
import jp.colopl.util.HTTP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.google.android.zippy.SharedPreferencesCompat;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Parcelable;
import android.preference.PreferenceManager;

public class AppConfig {

	private static final String JSON_APP_ID = "id";
	private static final String JSON_APP_NAME = "shortName";
	private static final String JSON_APP_URL = "url";
	private static final String JSON_APP_ICON_URL = "imageUrl";
	
	private List<ColoplApp> apps;
	private String mPlatformId;
	private Context context;

	public AppConfig(Context context) {
		this.context = context;
	}
	
	
	public synchronized boolean updateConfig(String applicationsUrl) {
		
		boolean updatedConfig = false;
		String data = HTTP.get(applicationsUrl, null);

		if (data != null) {
			updatedConfig = true; 
			SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
			prefs.edit().putString("applicationsList", data).commit();
			apps = null;
		}
		
		return updatedConfig;
	}
	
	public synchronized List<ColoplApp>getApps() {
		// List<ColoplApp> apps = null;
		if( apps != null ){
			return apps;
		}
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
			if( jsonObj.has("puid") ){
				mPlatformId = jsonObj.getString("puid");
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}

		final HashMap<Integer, Integer> sortingMap = ((ColoplApplication) context.getApplicationContext()).getConfig().getAppPickerSorting();
		if( sortingMap.size() != 0 ){
			Collections.sort(apps, new Comparator<ColoplApp>() {

				@Override
				public int compare(ColoplApp object1, ColoplApp object2) {
					int idx1 = 0;
					int idx2 = 0;
					try{
						int id1 = Integer.parseInt(object1.getId());
						int id2 = Integer.parseInt(object2.getId());
						Integer index1 = sortingMap.get(id1);
						Integer index2 = sortingMap.get(id2);
						if( index1 == null && index2 == null ){
							return 0;
						}
						if( index1 == null ){
							return 1;
						}
						if( index2 == null ){
							return -1;
						}
						idx1 = index1;
						idx2 = index2;
					} catch (NumberFormatException ex ){
						return 0;
					}
					return compareNum(idx1, idx2);
				}

				private int compareNum(int a, int b){
					return a - b;
				}
			});
		}
		
		return apps;
	}
	
	public synchronized void invalidateAppsSorting(){
		apps = null;
	}
	
	private ColoplApp coloplAppFromJsonObject(JSONObject json) throws JSONException{
		String id = json.getString(JSON_APP_ID);
		String name = json.getString(JSON_APP_NAME);
		String url = json.getString(JSON_APP_URL);
		String iconUrl = json.getString(JSON_APP_ICON_URL);
		return new ColoplApp(id, name, url, iconUrl);
	}
	
	public void updateAppSorting(Config config, ArrayList<Parcelable> newAppList){
		HashMap<Integer, Integer> appMap = new HashMap<Integer, Integer>();
		for( int i = 0; i < newAppList.size(); i++ ){
			ColoplApp coloplApp = (ColoplApp) newAppList.get(i);
			try{
				appMap.put(Integer.parseInt(coloplApp.getId()), i);
			} catch (NumberFormatException ex){
			}
		}
		config.setAppPickerSorting(appMap);
		invalidateAppsSorting();
	}
	
	public String getPlatformId(){
		return mPlatformId;
	}
}
