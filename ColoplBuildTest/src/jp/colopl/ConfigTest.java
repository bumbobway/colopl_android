package jp.colopl.test;

import jp.colopl.config.Config;
import junit.framework.TestCase;

public class ConfigTest extends TestCase {
	public void testCheckConfigVarForRelease() {
		assertEquals(false, Config.debuggable);
		assertEquals("http://pl.colopl.jp/c/api/app/settings", Config.URL_SETTINGS);
	}
}
