package jp.colopl.config;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;

public class Session {

	private Context context;

	private static String PREFERENCE_NAME = "jp.colopl.session";

	Session(Context context) {
		this.context = context;
	}

	/**
	 * session nameのセット
	 * 
	 * @param session
	 *            name
	 */
	public void setName(String name) {
		// Session NameはConfig情報なのでデフォルトを使用する
		SharedPreferences preferences = PreferenceManager
				.getDefaultSharedPreferences(context);
		preferences.edit().putString("sessionName", name).commit();
	}

	/**
	 * Session nameの取得
	 * 
	 * @return session name
	 */
	public String getName() {
		SharedPreferences preferences = PreferenceManager
				.getDefaultSharedPreferences(context);
		return preferences.getString("sessionName", null);
	}

	/**
	 * session idのセット
	 * 
	 * @param session
	 *            id
	 */
	public void setSid(String sid) {
		SharedPreferences preferences = context.getSharedPreferences(
				PREFERENCE_NAME, Context.MODE_PRIVATE);
		preferences.edit().putString("sid", sid).commit();
	}

	/**
	 * Session idの取得
	 * 
	 * @return session id
	 */
	public String getSid() {
		SharedPreferences preferences = context.getSharedPreferences(
				PREFERENCE_NAME, Context.MODE_PRIVATE);
		return preferences.getString("sid", null);
	}

	/**
	 * サインアウトの実行
	 */
	public void signOut() {
		SharedPreferences preferences = context.getSharedPreferences(
				PREFERENCE_NAME, Context.MODE_PRIVATE);
		preferences.edit().clear().commit();
		CookieSyncManager.createInstance(context);
		CookieSyncManager.getInstance().sync();
		CookieManager.getInstance().removeAllCookie();
	}
}
