package jp.colopl;

import org.json.JSONObject;

import android.content.Context;

/**
 * サーバーからtokenを取得するクラス
 */
public class ColoplToken {

	/* token id (存在しない場合あり) */
	private String id;
	/* token */
	private String token;
	/* 暗号化されたtoken */
	private String encryptedToken;
	/* 取得を試みる回数 */
	private int tryTimes = 3;

	/**
	 * Constructor
     */
	public ColoplToken(Context context, String url) {
		for (int i=1; i<=this.tryTimes; i++) {
			String contents = ColoplUtil.getContentsHttp(url);
			if (contents == null) {
				if (i != this.tryTimes) { try { context.wait(500); } catch (Exception e) {} }
			} else {
				try { // JSONのParse
					JSONObject json = new JSONObject(contents);
					if (json != null) {
						this.id    = json.getString("id");
						this.token = json.getString("token");
					}
				} catch (Exception e) {
				}
				break;
			}
		}
	}

	/**
	 * token idの取得
	 * 
	 * @return token id
     */
	public String getId() {
		return this.id;
	}

	/**
	 * tokenの取得
	 * 
	 * @return token
     */
	public String getToken() {
		return this.token;
	}

	/**
	 * 暗号化されたtokenをset
     */
	public void setEncryptedToken() {
		if (this.token != null) {
			try {
				this.encryptedToken = String.valueOf(Base64Coder.encode(ColoplUtil.encryptAes(this.token)));
			} catch(Exception e) {
				// ignore
			}
		}
	}

	/**
	 * 暗号化されたtokenの取得
     * 
     * @return 暗号化されたtoken
     */
	public String getEncryptedToken() {
		if (this.encryptedToken == null) {
			setEncryptedToken();
		}
		return this.encryptedToken;
	}
}
