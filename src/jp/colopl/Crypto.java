package jp.colopl;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Crypto {

	/* 暗号アルゴリズム */
	private static String algorithm = "AES";

	/* 暗号化キー ※サーバーと共通の為、変更不可 */
	private final static String key = "0lqGTyfyK9I2kv5.YWnSYvcywHLbZbzJ";

	/**
	 * 引数の文字列をAESで暗号化
	 * 
	 * @param text 暗号化したい文字列
	 * @return 暗号化したバイト列
	 */
	public static byte[] encrypt(String text) throws Exception {
		SecretKeySpec sksSpec = new SecretKeySpec(key.getBytes(), algorithm);
		Cipher cipher = Cipher.getInstance(algorithm);
		cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, sksSpec);
		return cipher.doFinal(text.getBytes());
	}

	/**
	 * 引数のバイト列をAES暗号で復元
	 * 
	 * @param encrypted 復元したい暗号データ
	 * @return 復元された暗号データ
	 */
	public static String decrypt(byte[] encrypted) throws Exception {
		SecretKeySpec sksSpec = new SecretKeySpec(key.getBytes(), algorithm);
		Cipher cipher = Cipher.getInstance(algorithm);
		cipher.init(Cipher.DECRYPT_MODE, sksSpec);
		return new String(cipher.doFinal(encrypted), "UTF-8");
	}
}
