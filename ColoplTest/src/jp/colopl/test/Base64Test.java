package jp.colopl.test;

import jp.colopl.Base64;
import junit.framework.TestCase;

public class Base64Test extends TestCase {
	private void _assertEquals(String s) throws Exception {
		byte[] encoded = Base64.encodeBytes(s.getBytes("UTF-8")).getBytes("UTF-8");
		byte[] decoded = Base64.decode(encoded, 0, encoded.length, Base64.NO_OPTIONS);
		assertEquals(s, new String(decoded, "UTF-8"));
	}

	public void testBase64() throws Exception {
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
