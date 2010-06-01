package jp.colopl;

import android.content.Context;
import android.content.SharedPreferences;

public class ColoplUser {

	/* Cookie session id */
	private String cookie;
	/* User id */
	private String id;
	/* User uid */
	private String uid;
	/* SharedPreferences.Editor */
	SharedPreferences.Editor editor;

	/**
	 * Constructor
     */
	public ColoplUser (Context context) {
		SharedPreferences user = context.getApplicationContext().getSharedPreferences("user", Context.MODE_PRIVATE);
		this.cookie = user.getString("cookie", null);;
		this.id     = user.getString("id", null);;
		this.uid    = user.getString("uid", null);;
		this.editor = user.edit();
	}

	/**
	 * ユーザーが認証済みかどうかをboolで返す
	 * 
	 * @return ユーザーが認証済みかどうか
     */
	public boolean isSignedIn () {
		if (cookie == null || id == null || uid == null) {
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
		return this.cookie;
	}

	/**
	 * ユーザーID取得
	 * 
	 * @return ユーザーID
	 */
	public String getId() {
		return this.id;
	}

	/**
	 * ユーザーUID取得
	 * 
	 * @return ユーザーUID
	 */
	public String getUid() {
		return this.uid;
	}

	/**
	 * cookie session idのセット
	 * 
	 * @param cookie session id
	 */
	public void setCookie(String cookie) {
		this.cookie = cookie;
		this.editor.putString("cookie", cookie);
		this.editor.commit();
	}

	/**
	 * ユーザーIDのセット
	 * 
	 * @param ユーザーID
	 */
	public void setId(String id) {
		this.id = id;
		this.editor.putString("id", id);
		this.editor.commit();
	}

	/**
	 * ユーザーUIDのセット
	 * 
	 * @return ユーザーUID
	 */
	public void setUid(String uid) {
		this.uid = uid;
		this.editor.putString("uid", uid);
		this.editor.commit();
	}
}
