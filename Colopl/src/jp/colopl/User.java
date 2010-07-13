package jp.colopl;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import org.json.JSONObject;
import org.json.JSONException;

public class User {

	private Context context;
	/* Singleton User Instance */
	private static User user;
	/* SharedPreferences */
	private SharedPreferences preferences;
	/* SharedPreferences.Editor */
	SharedPreferences.Editor editor;

	/**
	 * Singleton Userインスタンスの生成
	 * 
	 * @param context コンテキスト
	 */
	public static void createInstance(Context context) {
		user = new User(context);
	}

	/**
	 * Singleton Userインスタンスの取得
	 * 
	 * @return User
	 */
	public static User getInstance() {
		return user;
	}

	/**
	 * Constructor
	 * 
	 * @param context コンテキスト
	 */
	private User (Context context) {
		this.context = context;
		this.preferences = context.getSharedPreferences("user", Context.MODE_PRIVATE);
		this.editor = this.preferences.edit();
	}

	/**
	 * ユーザーが認証済みかどうかをboolで返す
	 * 
	 * @return ユーザーが認証済みかどうか
     */
	public boolean isSignedIn () {
		if (preferences.getInt   ("id",    -1) ==   -1
		||	preferences.getString("uid", null) == null
        ||  preferences.getString("sid", null) == null
		) {
			return false;
		}
		return true;
	}

	/**
	 * Session idの取得
	 * 
	 * @return session id
	 */
	public String getSid() {
		return preferences.getString("sid", null);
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
	 * session idのセット
	 * 
	 * @param session id
	 */
	public void setSid(String sid) {
		this.editor.putString("sid", sid);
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
	 * サインアウトの実行
	 */
	public void signOut() {
		this.editor.clear();
		this.editor.commit();
		CookieSyncManager.createInstance(context);
		CookieSyncManager.getInstance().sync();
		CookieManager.getInstance().removeAllCookie();
	}

	/**
	 * コロニーのセット
	 * 
	 * @return true:成功 / false:失敗
	 */
	public boolean setColony() throws ServerException {
		String cookie = Config.cookie.name+"="+this.getSid();
		String contents = HTTP.get(Config.url.getColony, cookie);
		if (contents == null) {
			throw new ServerException();
		}

		try {
			JSONObject json = new JSONObject(contents);
			if (json != null && json.getString("result").equals("ok")) {
				int id = json.getInt("id");
				String uid = json.getString("uid");
				if (id != 0 && uid != null) {
					this.setId(id);
					this.setUid(uid);
					return true;
				}
			} else {
				return false; // Platformにログインしていない
			}
		} catch(JSONException e) {
			throw new ServerException();
		}
		return false;
	}
}
