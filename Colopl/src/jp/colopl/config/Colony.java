package jp.colopl.config;

import android.content.Context;
import android.content.SharedPreferences;

public class Colony {
	
	private Context context;
	
	private static String PREFERENCE_NAME = "jp.colopl.colony";
	
	Colony(Context context) {
		this.context = context;
	}

	/**
	 * コロニーID取得
	 * 
	 * @return コロニーID
	 */
	public int getId() {
		SharedPreferences preferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE);
		return preferences.getInt("id", -1);
	}

	/**
	 * ユーザーID取得
	 * 
	 * @return ユーザーID
	 */
	public String getUid() {
		SharedPreferences preferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE);
		return preferences.getString("uid", null);
	}

	/**
	 * ユーザーIDのセット
	 * 
	 * @param ユーザーID
	 */
	public void setId(int id) {
		SharedPreferences preferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE);
		preferences.edit().putInt("id", id).commit();
	}

	/**
	 * ユーザーUIDのセット
	 * 
	 * @param ユーザーUID
	 */
	public void setUid(String uid) {
		SharedPreferences preferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE);
		preferences.edit().putString("uid", uid).commit();
	}
}
