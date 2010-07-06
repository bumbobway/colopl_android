package jp.colopl.test;

import org.json.JSONObject;

import junit.framework.TestCase;

public class ConfigTest extends TestCase {

	private String json =
        "{ \"cookie\":{ \"name\": \"pt\", \"domain\": \"http://tomo.colopl.jp/\" },"
          +" \"url\": { \"home\": \"http://tomo.colopl.jp/s/top.do?id=%d&uid=%s\","
                     +" \"isValidCookie\": \"http://tomo.colopl.jp/c/c/smartphone/api/isValidCookie.json\","
                     +" \"getColony\": \"http://tomo.colopl.jp/s/c/smartphone/api/getColony.json\","
                     +" \"signedIn\": \"http://tomo.colopl.jp/s/c/smartphone/api/signedIn.json\","
                     +" \"signInToken\": \"http://tomo.colopl.jp/c/c/smartphone/api/signInToken.json\","
                     +" \"signIn\": \"http://tomo.colopl.jp/c/c/smartphone/api/signIn.json\","
                     +" \"signUpToken\": \"http://tomo.colopl.jp/c/c/smartphone/api/signUpToken.json\","
                     +" \"signUp\": \"http://tomo.colopl.jp/c/c/signup\","
                     +" \"checkInToken\": \"http://tomo.colopl.jp/s/c/colonies/%d,%s/smartphone/api/checkInToken.json\","
                     +" \"checkIn\": \"http://tomo.colopl.jp/s/c/colonies/%d,%s/smartphone/api/checkIn.json\","
                     +" \"isValidTicket\": \"http://tomo.colopl.jp/c/c/smartphone/api/isValidTicket.json\","
                     +" \"changeDeviceWithSettings\": \"http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithSettings.json\","
                     +" \"changeDeviceWithoutSettings\": \"http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithoutSettings.json\""
         +" } }";

	public void testConfig() throws Exception {
		assertTrue(jp.colopl.Config.setConfig(new JSONObject(json)));
		assertEquals("pt", jp.colopl.Config.cookie.name);
		assertEquals("http://tomo.colopl.jp/", jp.colopl.Config.cookie.domain);
		assertEquals("http://tomo.colopl.jp/s/top.do?id=%d&uid=%s",                               jp.colopl.Config.url.home);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/isValidCookie.json",               jp.colopl.Config.url.isValidCookie);
		assertEquals("http://tomo.colopl.jp/s/c/smartphone/api/getColony.json",                   jp.colopl.Config.url.getColony);
		assertEquals("http://tomo.colopl.jp/s/c/smartphone/api/signedIn.json",                    jp.colopl.Config.url.signedIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signInToken.json",                 jp.colopl.Config.url.signInToken);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signIn.json",                      jp.colopl.Config.url.signIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signUpToken.json",                 jp.colopl.Config.url.signUpToken);
		assertEquals("http://tomo.colopl.jp/c/c/signup",                                          jp.colopl.Config.url.signUp);
		assertEquals("http://tomo.colopl.jp/s/c/colonies/%d,%s/smartphone/api/checkInToken.json", jp.colopl.Config.url.checkInToken);
		assertEquals("http://tomo.colopl.jp/s/c/colonies/%d,%s/smartphone/api/checkIn.json",      jp.colopl.Config.url.checkIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/isValidTicket.json",               jp.colopl.Config.url.isValidTicket);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithSettings.json",    jp.colopl.Config.url.changeDeviceWithSettings);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithoutSettings.json", jp.colopl.Config.url.changeDeviceWithoutSettings);
	}
}
