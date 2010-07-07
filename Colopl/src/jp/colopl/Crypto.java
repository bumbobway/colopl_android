package jp.colopl;

import java.io.UnsupportedEncodingException;
import java.security.Key;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Crypto {

	/**
	 * Singleton instance
	 */
	private static Crypto instance;

	/**
	 * algorithm
	 */
	private String algorithm = "AES";

	/**
	 * key
	 */
	private Key key;

	/**
	 * secretKey
	 */
	private String secretKey = "0lqGTyfyK9I2kv5.YWnSYvcywHLbZbzJ";

	/**
	 * stringEncoding
	 */
	private String stringEncoding = "UTF-8";

	/**
	 * Crypto object singleton instanceの取得
	 * 
	 * @return Crypto object singleton instance
	 * 
	 */
	public static Crypto getInstance() {
		if (instance == null) {
			instance = new Crypto();
			try {
				instance.init();
			} catch (UnsupportedEncodingException e) {
				// unexpected
			}
		}
		return instance;
	}

	public String decrypt(final String input) throws Exception {
		return new String(this.decryptAsBytes(input), this.stringEncoding);
	}

	public byte[] decryptAsBytes(final String input) throws Exception {
			final byte[] base = Base64.decode(input.getBytes(this.stringEncoding));
		return this.doCipher(base, Cipher.DECRYPT_MODE);
	}

	public String encrypt(final byte[] input) throws Exception {
		final byte[] base = this.doCipher(input, Cipher.ENCRYPT_MODE);
		return new String(Base64.encodeBytes(base));
	}

	public String encrypt(final String input) throws Exception {
		return this.encrypt(input.getBytes(this.stringEncoding));
	}

	/**
	 * init
	 * 
	 * @throws UnsupportedEncodingException 
	 */
	public void init() throws UnsupportedEncodingException {
		this.key = new SecretKeySpec(this.secretKey.getBytes(this.stringEncoding), this.algorithm);
	}

	/**
	 * setAlgorithm
	 * 
	 * @param algorithm
	 *            algorithm
	 */
	public void setAlgorithm(final String algorithm) {
		this.algorithm = algorithm;
	}

	/**
	 * setSecretKey
	 * 
	 * @param secretKey
	 *            secretKey
	 */
	public void setSecretKey(final String secretKey) {
		this.secretKey = secretKey;
	}

	/**
	 * setStringEncoding
	 * 
	 * @param stringEncoding
	 *            stringEncoding
	 */
	public void setStringEncoding(final String stringEncoding) {
		this.stringEncoding = stringEncoding;
	}

	/**
	 * doCipher
	 * 
	 * @param input
	 *            input
	 * @param mode
	 *            mode
	 * @return output
	 * @throws Exception 
	 */
	protected byte[] doCipher(final byte[] input, final int mode) throws Exception {
		final Cipher cipher = Cipher.getInstance(this.algorithm);
		cipher.init(mode, this.key);
		return cipher.doFinal(input);
	}
}
