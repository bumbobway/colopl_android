package jp.colopl;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class ColoplCrypto {

	/* 暗号化キー ※サーバーと共通の為、変更不可 */
	private final static String key = "0lqGTyfyK9I2kv5.YWnSYvcywHLbZbzJ";

	/**
	 * 引数の文字列をAESで暗号化
	 * 
	 * @param text 暗号化したい文字列
	 * @return 暗号化したバイト列
	 */
	public static byte[] encryptAes(String text) throws Exception {
		SecretKeySpec sksSpec = new SecretKeySpec(key.getBytes(), "AES");
		Cipher cipher = Cipher.getInstance("AES");
		cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, sksSpec);
		return cipher.doFinal(text.getBytes());
	}

	/**
	 * 引数のバイト列をAES暗号で復元
	 * 
	 * @param encrypted 復元したい暗号データ
	 * @return 復元された暗号データ
	 */
	public static String decryptAes(byte[] encrypted) throws Exception {
		SecretKeySpec sksSpec = new SecretKeySpec(key.getBytes(), "AES");
		Cipher cipher = Cipher.getInstance("AES");
		cipher.init(Cipher.DECRYPT_MODE, sksSpec);
		return new String(cipher.doFinal(encrypted), "UTF-8");
	}

	/**
	 * 引数のバイト列を16進数の文字列に変換
	 * 
	 * @param byte 変換したいバイト列
	 * @return 変換された16進数の文字列
	 */
	public static String getHexString(byte[] b) throws Exception {
		String result = "";
		for (int i=0; i<b.length; i++) {
			result += Integer.toString((b[i] & 0xff) + 0x100, 16).substring(1);
		}
		return result;
	}

	/**
	 * 引数の16進数の文字列をバイト列に変換
	 * 
	 * @param text 変換したい16進数の文字列
	 * @return 変換されたバイト列
	 */
	public static byte[] getByteArray(String s) {
	    int len = s.length();
	    byte[] data = new byte[len / 2];
	    for (int i = 0; i < len; i += 2) {
	    	data[i/2] = (byte)((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i+1), 16));
	    }
	    return data;
	}
}
