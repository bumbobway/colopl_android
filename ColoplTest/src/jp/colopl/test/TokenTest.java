package jp.colopl.test;

import jp.colopl.Token;
import junit.framework.TestCase;

public class TokenTest extends TestCase {
	final private String host  = "http://tomo.colopl.jp";

	public void testToken() {
		if (AllTests.runHttpTests) {
			Token token = new Token(host+"/s/c/smartphone/api/test/token");
			assertEquals("id", token.getId());
			assertEquals("token", token.getToken());
			assertEquals("42c152c31a1d3407ed7ef562ab6b177a", token.getEncryptedToken());
		}
	}
}
