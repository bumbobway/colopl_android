package jp.colopl;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import org.json.JSONObject;
import org.json.JSONException;

public class ColoplUser {

	/* Singleton ColoplUser */
	private static ColoplUser user;
	/* SharedPreferences */
	private SharedPreferences preferences;
	/* SharedPreferences.Editor */
	SharedPreferences.Editor editor;

	/**
	 * Singleton ColoplUserインスタンスの生成
	 */
	public static void createInstance(Context context) {
		user = new ColoplUser(context);
	}

	/**
	 * Singleton ColoplUserインスタンスの取得
	 * 
     * @return ColoplUser
	 */
	public static ColoplUser getInstance() {
		return user;
	}

	/**
	 * Constructor
     */
	public ColoplUser (Context context) {
		preferences = context.getSharedPreferences("user", Context.MODE_PRIVATE);
		this.editor = preferences.edit();
	}

	/**
	 * ユーザーが認証済みかどうかをboolで返す
	 * 
	 * @return ユーザーが認証済みかどうか
     */
	public boolean isSignedIn () {
		if (preferences.getInt   ("id",       -1) ==   -1
		||	preferences.getString("uid",    null) == null
        ||  preferences.getString("cookie", null) == null
		) {
			return false;
		}

		// @todo: サーバーに問い合わせて認証済みかどうか確認

		return true;
	}

	/**
	 * cookie session id取得
	 * 
	 * @return cookie session id
	 */
	public String getCookie() {
		return preferences.getString("cookie", null);
	}

	/**
	 * ユーザーID取得
	 * 
	 * @return ユーザーID
	 */
	public int getId() {
		return preferences.getInt("id", -1);
	}

	/**
	 * ユーザーUID取得
	 * 
	 * @return ユーザーUID
	 */
	public String getUid() {
		return preferences.getString("uid", null);
	}

	/**
	 * cookie session idのセット
	 * 
	 * @param cookie session id
	 */
	public void setCookie(String cookie) {
		this.editor.putString("cookie", cookie);
		this.editor.commit();
	}

	/**
	 * ユーザーIDのセット
	 * 
	 * @param ユーザーID
	 */
	public void setId(int id) {
		this.editor.putInt("id", id);
		this.editor.commit();
	}

	/**
	 * ユーザーUIDのセット
	 * 
	 * @param ユーザーUID
	 */
	public void setUid(String uid) {
		this.editor.putString("uid", uid);
		this.editor.commit();
	}

	/**
	 * サインアウト
	 */
	public void signOut(Context context) {
		this.editor.clear();
		this.editor.commit();
		CookieSyncManager.createInstance(context);
		CookieSyncManager.getInstance().sync();
		CookieManager.getInstance().removeAllCookie();
	}

	/**
	 * コロニーのセット
	 */
	public boolean setColony() throws ColoplServerException {
		String cookie = ColoplConfig.cookie.name+"="+this.getCookie();
		String contents = ColoplUtil.getContentsHttp(ColoplConfig.url.getColony, cookie);
		if (contents == null) {
			throw new ColoplServerException();
		}

		try {
			JSONObject obj = new JSONObject(contents);
			if (obj != null && obj.getString("result").equals("ok")) {
				int id = obj.getInt("id");
				String uid = obj.getString("uid");
				if (id != 0 && uid != null) {
					this.setId(id);
					this.setUid(uid);
					return true;
				}
			} else {
				return false; // Platformにログインしていない
			}
		} catch(JSONException e) {
			throw new ColoplServerException();
		}
		return false;
	}
}
