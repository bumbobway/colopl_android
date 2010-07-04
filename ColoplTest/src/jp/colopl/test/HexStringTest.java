package jp.colopl.test;

import java.util.ArrayList;
import jp.colopl.HexString;
import junit.framework.TestCase;

public class HexStringTest extends TestCase {
    public void testHexString() throws Exception {
		ArrayList<String> test = new ArrayList<String>();
		test.add("1234567890");
		test.add("１２３４５６７８９０");
		test.add("漢字");
		test.add("カタカナ");
		test.add("ひらがな");
		test.add("abcdefghijklmnopqrstuvwxyz");
		test.add("ABCDEFGHIJKLMNOPQRSTUVWXYZ");
		test.add("~!@#$%^&*()_+{}|:\"'<>?/.,';\\][=-");

		for (String s : test) {
			assertEquals(s, new String(HexString.toByteArray(HexString.valueOf(s.getBytes())), "UTF-8"));
		}
    }
}
