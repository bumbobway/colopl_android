package jp.colopl.tests;

import jp.colopl.config.Config;
import junit.framework.TestCase;

public class ConfigTest extends TestCase {
	
	public void testDebuggableVarForRelease() {
		assertEquals(false, Config.debuggable);
	}
	
	public void testUrlSettingForRelease() {
		assertEquals("http://pl.colopl.jp/c/api/app/settings", Config.URL_SETTINGS);
	}
}
