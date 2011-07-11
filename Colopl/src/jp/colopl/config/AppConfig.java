package jp.colopl.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jp.colopl.ColoplApp;
import jp.colopl.util.HTTP;
import jp.colopl.view.MenuGridAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;

public class AppConfig {

	private static String JSON_APP_ID = "id";
	private static String JSON_APP_NAME = "shortName";
	private static String JSON_APP_URL = "url";
	private static String JSON_APP_ICON_URL = "imageUrl";
	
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
	
	//menu
	private static String JSON_MENUICON_TITLE = "title";
	private static String JSON_MENUICON_TARGETURL = "targetUrl";
	
	/*
	 * 
	 */
	public void getMenuItemDataFromJson(MenuGridAdapter menuGridAdapter, View view, int applicationId) {
		//Adapter内のリストアイテムをすべて削除
		menuGridAdapter.clearMenuItems(view);
				
		Map<Integer, List<String>> titleMap = menuGridAdapter.getCacheMenuItemTitleMap();
		Map<Integer, List<String>> urlMap = menuGridAdapter.getCacheMenuItemTargetUrlMap();
		
		//MapにメニューアイテムのタイトルとUrlが保存されている場合はそれを返す
		if (titleMap.get(applicationId) != null && urlMap.get(applicationId) != null) {
			List<String> titleList = titleMap.get(applicationId);
			List<String> urlList = urlMap.get(applicationId);
			
			//Adapterに新しいメニューアイテムを追加
			for (int i = 0; i < titleList.size(); i++) {
				menuGridAdapter.addMenuItem(titleList.get(i), urlList.get(i), view);
			}
			return;
		}
		//Mapにメニューアイテム格納されていない場合はJsonから解析
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		String data = prefs.getString("menuIconList", null);
		
		try {
			JSONArray jsonArray = new JSONArray(data);
			List<String> menuItemTitleList = new ArrayList<String>();
			List<String> menuItemUrlList = new ArrayList<String>();
			try {
				for (int i = 0; i < jsonArray.length(); i++) {
					if (applicationId == 0 && i >= 8) break; 
					JSONObject jsonObject = jsonArray.getJSONObject(i);
					String title = jsonObject.getString(JSON_MENUICON_TITLE);
					String targetUrl = jsonObject.getString(JSON_MENUICON_TARGETURL);
					menuItemTitleList.add(title);
					menuItemUrlList.add(targetUrl);
					menuGridAdapter.addMenuItem(title, targetUrl, view);
//					Log.e("MenuGridAdapter Items", menuGridAdapter.getItem(i).toString());
//					Log.e(i+"jsonArray解析ーーーーーー", title + "  " + targetUrl);
				}
				menuGridAdapter.putTitleToMenuItemTitleToMap(applicationId, menuItemTitleList);
				menuGridAdapter.putMenuItemTargetUrlToMap(applicationId, menuItemUrlList);
			} catch (JSONException e) { 
	        	e.printStackTrace();
			}
		} catch (JSONException e) { 
        	e.printStackTrace();
		}
	}
}
