package jp.colopl.test;

import junit.framework.TestCase;

public class CryptoTest extends TestCase {
	private void _assertEquals(String s) throws Exception {
		assertEquals(s, jp.colopl.Crypto.decrypt(jp.colopl.Crypto.encrypt(s)));
		assertEquals(jp.colopl.Crypto.encrypt(s), jp.colopl.test.Crypto.encrypt(s));
		assertEquals(s, jp.colopl.test.Crypto.decrypt(jp.colopl.Crypto.encrypt(s)));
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
