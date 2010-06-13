package jp.colopl;

import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

/**
 * Crypto
 */
public class Crypto {

	/**
	 * Crypto class singleton instance object
	 */
	private static Crypto crypto;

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
	 * Returns a singleton instance of Crypto
	 * 
	 * @return Crypto
	 */
	public static Crypto getInstance() {
		if (crypto == null) {
			crypto = new Crypto();
			crypto.init();
		}
		return crypto;
	}

	public String decrypt(final String input) throws Exception {
		return new String(this.decryptAsBytes(input), this.stringEncoding);
	}

	public byte[] decryptAsBytes(final String input) throws Exception {
		final byte[] base = Base64Coder.decode(input);
		return this.doCipher(base, Cipher.DECRYPT_MODE);
	}

	public String encrypt(final byte[] input) throws Exception {
		final byte[] base = this.doCipher(input, Cipher.ENCRYPT_MODE);
		return new String(Base64Coder.encode(base));
	}

	public String encrypt(final String input) throws Exception {
		try {
			return this.encrypt(input.getBytes(this.stringEncoding));
		} catch (final UnsupportedEncodingException e) {
			throw new IllegalStateException(e);
		}
	}

	/**
	 * init
	 */
	public void init() {
		try {
			this.key = new SecretKeySpec(this.secretKey.getBytes(this.stringEncoding), this.algorithm);
		} catch (final UnsupportedEncodingException e) {
			throw new IllegalStateException(e);
		}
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
	 * @throws NoSuchPaddingException 
	 * @throws NoSuchAlgorithmException 
	 * @throws InvalidKeyException 
	 * @throws BadPaddingException 
	 * @throws IllegalBlockSizeException 
	 */
	protected byte[] doCipher(final byte[] input, final int mode) throws Exception {
		final Cipher cipher = Cipher.getInstance(this.algorithm);
		cipher.init(mode, this.key);
		return cipher.doFinal(input);
	}
}
