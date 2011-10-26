package jp.colopl.config;

import java.util.HashMap;

public class UrlConfig {

	static private UrlConfig instance = null;
	
	private HashMap<String, String> mUrlMap = new HashMap<String, String>();
	
	static public String getUrl(String name){
		UrlConfig instance = getInstance();
		return instance.getUrlString(name);
	}
	
	static public void clearAll(){
		UrlConfig instance = getInstance();
		instance.clearAllSetting();
	}
	
	static public void setUrl(String name, String url){
		UrlConfig instance = getInstance();
		instance.setUrlString(name, url);
	}

	private static synchronized UrlConfig getInstance() {
		if( instance == null){
			instance = new UrlConfig();
		}
		return instance;
	}

	private UrlConfig(){	
	}
	
	private String getUrlString(String name) {
		return mUrlMap.get(name);
	}

	private void setUrlString(String name, String url) {
		if( name == null ){
			return;
		}
		mUrlMap.put(name, url);
	}

	private void clearAllSetting(){
		mUrlMap.clear();
	}
}
