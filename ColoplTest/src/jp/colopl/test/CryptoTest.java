package jp.colopl.test;

import jp.colopl.Crypto;
import junit.framework.TestCase;

public class CryptoTest extends TestCase {
	private void _assertEquals(String s) throws Exception {
		Crypto crypto = Crypto.getInstance();
		assertEquals(s, crypto.decrypt(crypto.encrypt(s)));
	}

	public void testCrypto() throws Exception {
		_assertEquals("1234567890");
		_assertEquals("１２３４５６７８９０");
		_assertEquals("漢字");
		_assertEquals("カタカナ");
		_assertEquals("ひらがな");
		_assertEquals("abcdefghijklmnopqrstuvwxyz");
		_assertEquals("ABCDEFGHIJKLMNOPQRSTUVWXYZ");
		_assertEquals("~!@#$%^&*()_+{}|:\"'<>?/.,';\\][=-");
	}
}
