package jp.colopl.test;

import org.json.JSONObject;

import junit.framework.TestCase;

public class ConfigTest extends TestCase {

	private String json =
		"{ \"time\": \"1279106622422\","
		  +"\"session\": { \"name\": \"pt\" },"
		  +"\"cookie\": { \"domain\": \"tomo.colopl.jp\" },"
		  +"\"token\": { \"name\": \"androidRequestToken\" },"
		  +"\"location\": { \"accuracy\": \"3000\" },"
		  +"\"url\": { \"top\": \"/s/top.do\","
		            +"\"main\": \"/s/main.do\","
		            +"\"hood\": \"/s/near.do\","
		            +"\"special\": \"/s/tokusyuTop.do\","
		            +"\"setting\": \"/s/set.do\","
		            +"\"market\": \"/s/marketTop.do\","
		            +"\"board\": \"/s/boardTop.do\","
		            +"\"link\": \"/s/link.do\","
		            +"\"help\": \"/s/c/colonies/%d,%s/info/help\","
		            +"\"host\": \"http://tomo.colopl.jp\","
		            +"\"join\": \"/s/join.do\","
		            +"\"getColony\": \"/s/c/smartphone/api/getColony.json\","
		            +"\"signedIn\": \"/s/c/smartphone/api/signedIn.json\","
		            +"\"signIn\": \"/c/c/smartphone/api/signIn.json\","
		            +"\"signUp\": \"/c/c/smartphone/api/signUp.json\","
		            +"\"captcha\": \"/c/c/signup/captchaImage.jpeg\","
		            +"\"checkIn\": \"/s/locateDo.do\","
		            +"\"isValidTicket\": \"/c/c/smartphone/api/isValidTicket.json\","
		            +"\"changeDeviceStartsWith\": \"/s/c/changeDevice\","
		            +"\"changeDeviceWithSettings\": \"/c/c/smartphone/api/changeDeviceWithSettings.json\","
		            +"\"changeDeviceWithoutSettings\": \"/c/c/smartphone/api/changeDeviceWithoutSettings.json\" } }";

	public void testConfig() throws Exception {
		assertTrue(jp.colopl.Config.set(new JSONObject(json)));
		assertEquals("pt",                  jp.colopl.Config.session.name     );
		assertEquals("tomo.colopl.jp",      jp.colopl.Config.cookie.domain    );
		assertEquals("androidRequestToken", jp.colopl.Config.token.name	      );
		assertEquals(3000,                  jp.colopl.Config.location.accuracy);
		assertEquals("http://tomo.colopl.jp/s/top.do", jp.colopl.Config.url.top);
		assertEquals("http://tomo.colopl.jp/s/main.do", jp.colopl.Config.url.main);
		assertEquals("http://tomo.colopl.jp/s/near.do", jp.colopl.Config.url.hood);
		assertEquals("http://tomo.colopl.jp/s/tokusyuTop.do", jp.colopl.Config.url.special);
		assertEquals("http://tomo.colopl.jp/s/set.do", jp.colopl.Config.url.setting);
		assertEquals("http://tomo.colopl.jp/s/marketTop.do", jp.colopl.Config.url.market);
		assertEquals("http://tomo.colopl.jp/s/boardTop.do", jp.colopl.Config.url.board);
		assertEquals("http://tomo.colopl.jp/s/link.do", jp.colopl.Config.url.link);
		assertEquals("http://tomo.colopl.jp/s/c/colonies/%d,%s/info/help", jp.colopl.Config.url.help);
		assertEquals("http://tomo.colopl.jphttp://tomo.colopl.jp", jp.colopl.Config.url.host);
		assertEquals("http://tomo.colopl.jp/s/join.do", jp.colopl.Config.url.join);
		assertEquals("http://tomo.colopl.jp/s/c/smartphone/api/getColony.json", jp.colopl.Config.url.getColony);
		assertEquals("http://tomo.colopl.jp/s/c/smartphone/api/signedIn.json", jp.colopl.Config.url.signedIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signIn.json", jp.colopl.Config.url.signIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signUp.json", jp.colopl.Config.url.signUp);
		assertEquals("http://tomo.colopl.jp/c/c/signup/captchaImage.jpeg", jp.colopl.Config.url.captcha);
		assertEquals("http://tomo.colopl.jp/s/locateDo.do", jp.colopl.Config.url.checkIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/isValidTicket.json", jp.colopl.Config.url.isValidTicket);
		assertEquals("http://tomo.colopl.jp/s/c/changeDevice", jp.colopl.Config.url.changeDeviceStartsWith);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithSettings.json", jp.colopl.Config.url.changeDeviceWithSettings);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithoutSettings.json", jp.colopl.Config.url.changeDeviceWithoutSettings);
	}
}
