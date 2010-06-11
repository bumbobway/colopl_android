package jp.colopl;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * サーバーからtokenを取得するクラス
 */
public class ColoplToken {

	/* token id */
	private String id;
	/* token */
	private String token;
	/* 暗号化されたtoken */
	private String encryptedToken;
	/* 取得を試みる回数 */
	private int tryTimes = 5;

	/**
	 * Constructor
     */
	public ColoplToken(String url) {
		for (int i=1; i<=this.tryTimes; i++) {
			String contents = ColoplUtil.getContentsHttp(url, null);
			if (contents == null) {
				if (i != this.tryTimes) { try { Thread.sleep(100); } catch (Exception e) {} }
			} else {
				try { // JSONのParse
					JSONObject json = new JSONObject(contents);
					if (json != null) {
						this.id    = json.getString("id");
						this.token = json.getString("token");
					}
				} catch (JSONException e) {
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
				byte[] token = ColoplCrypto.encryptAes(this.token);
				this.encryptedToken = ColoplCrypto.getHexString(token); 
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
