package jp.colopl.test;

import jp.colopl.Token;
import junit.framework.TestCase;

public class TokenTest extends TestCase {
	public void testToken() {
		if (Config.runHttpTests) {
			Token token = new Token(Config.host+"/s/c/smartphone/api/test/token");
			assertEquals("id", token.getId());
			assertEquals("token", token.getToken());
			assertEquals("42c152c31a1d3407ed7ef562ab6b177a", token.getEncryptedToken());
		}
	}
}
