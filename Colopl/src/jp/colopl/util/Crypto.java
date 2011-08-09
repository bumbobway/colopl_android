package jp.colopl.util;

import java.security.MessageDigest;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Crypto {

	/* 暗号アルゴリズム */
	private final static String algorithm = "AES";

	/* Native暗号ライブラリ */
	static {
		System.loadLibrary("cryptograph");
	}

	/* SecretKeySpecの取得 */
	public native static Object getKeySpec();

	/**
	 * 引数の文字列をMD５ハッシュ化
	 * 
	 * @param text
	 *            暗号化したい文字列
	 * @return 暗号化された文字列
	 */
	public static String encryptMD5(String text) throws Exception {
		MessageDigest diget = MessageDigest.getInstance("MD5");
		diget.update(text.getBytes());
		return getHexString(diget.digest());
	}
	
	/**
	 * 引数の文字列を暗号化
	 * 
	 * @param text
	 *            暗号化したい文字列
	 * @return 暗号化された文字列
	 */
	public static String encrypt(String text) throws Exception {
		Cipher cipher = Cipher.getInstance(algorithm);
		cipher.init(Cipher.ENCRYPT_MODE, (SecretKeySpec) getKeySpec());
		return getHexString(cipher.doFinal(text.getBytes()));
	}

	/**
	 * 引数の暗号データを復元
	 * 
	 * @param encrypted
	 *            復元したい暗号データ
	 * @return 復元された暗号データ
	 */
	public static String decrypt(String encrypted) throws Exception {
		Cipher cipher = Cipher.getInstance(algorithm);
		cipher.init(Cipher.DECRYPT_MODE, (SecretKeySpec) getKeySpec());
		return new String(cipher.doFinal(getByteArray(encrypted)), "UTF-8");
	}

	/**
	 * 引数のバイト列を16進数の文字列に変換
	 * 
	 * @param byte 変換したいバイト列
	 * @return 変換された16進数の文字列
	 */
	private static String getHexString(byte[] b) throws Exception {
		String result = "";
		for (int i = 0; i < b.length; i++) {
			result += Integer.toString((b[i] & 0xff) + 0x100, 16).substring(1);
		}
		return result;
	}

	/**
	 * 引数の16進数の文字列をバイト列に変換
	 * 
	 * @param text
	 *            変換したい16進数の文字列
	 * @return 変換されたバイト列
	 */
	private static byte[] getByteArray(String s) {
		int len = s.length();
		byte[] data = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character
					.digit(s.charAt(i + 1), 16));
		}
		return data;
	}
	
	public static String getMD5withSalt(String rawString, String salt) throws Exception {
		return encryptMD5(rawString + salt );
	}
}
