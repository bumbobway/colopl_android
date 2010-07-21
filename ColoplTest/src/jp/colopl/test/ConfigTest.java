package jp.colopl.test;

import org.json.JSONObject;

import junit.framework.TestCase;

public class ConfigTest extends TestCase {

	private String json =
		"{ \"time\": \"1279106622422\","
		  +"\"minimumVersion\": \"1\","
		  +"\"session\": { \"name\": \"pt\" },"
		  +"\"cookie\": { \"domain\": \"tomo.colopl.jp\" },"
		  +"\"token\": { \"name\": \"androidRequestToken\" },"
		  +"\"validLocation\": { \"accuracy\": \"3000\", \"timestamp\": \"30000\" },"
		  +"\"checkIn\": { \"timeout\": \"15000\", \"wait\": \"5000\" },"
		  +"\"url\": { \"top\": \"http://tomo.colopl.jp/s/top.do\","
					+"\"main\": \"http://tomo.colopl.jp/s/main.do\","
					+"\"hood\": \"http://tomo.colopl.jp/s/near.do\","
					+"\"special\": \"http://tomo.colopl.jp/s/tokusyuTop.do\","
					+"\"setting\": \"http://tomo.colopl.jp/s/set.do\","
					+"\"market\": \"http://tomo.colopl.jp/s/marketTop.do\","
					+"\"board\": \"http://tomo.colopl.jp/s/boardTop.do\","
					+"\"link\": \"http://tomo.colopl.jp/s/link.do\","
					+"\"help\": \"http://tomo.colopl.jp/s/c/colonies/%d,%s/info/help\","
					+"\"join\": \"http://tomo.colopl.jp/s/join.do\","
					+"\"getColony\": \"http://tomo.colopl.jp/s/c/smartphone/api/getColony.json\","
					+"\"signedIn\": \"http://tomo.colopl.jp/s/c/smartphone/api/signedIn.json\","
					+"\"signIn\": \"http://tomo.colopl.jp/c/c/smartphone/api/signIn.json\","
					+"\"signUp\": \"http://tomo.colopl.jp/c/c/smartphone/api/signUp.json\","
					+"\"captcha\": \"http://tomo.colopl.jp/c/c/signup/captchaImage.jpeg\","
					+"\"checkIn\": \"http://tomo.colopl.jp/s/locateDo.do\","
					+"\"checkInLink\": \"http://tomo.colopl.jp/s/locate.do\","
					+"\"isValidTicket\": \"http://tomo.colopl.jp/c/c/smartphone/api/isValidTicket.json\","
					+"\"changeDeviceStartsWith\": \"http://tomo.colopl.jp/s/c/changeDevice\","
					+"\"changeDeviceWithSettings\": \"http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithSettings.json\","
					+"\"changeDeviceWithoutSettings\": \"http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithoutSettings.json\" } }";

	public void testConfig() throws Exception {
		assertTrue(jp.colopl.Config.set(new JSONObject(json)));
		assertEquals(1,						jp.colopl.Config.minimumVersion	  );
		assertEquals("pt",					jp.colopl.Config.session.name	  );
		assertEquals("tomo.colopl.jp",		jp.colopl.Config.cookie.domain	  );
		assertEquals("androidRequestToken", jp.colopl.Config.token.name		  );
		assertEquals(3000,					jp.colopl.Config.validLocation.accuracy);
		assertEquals(30000,					jp.colopl.Config.validLocation.timestamp);
		assertEquals(15000,					jp.colopl.Config.checkIn.timeout);
		assertEquals(5000,					jp.colopl.Config.checkIn.wait);
		assertEquals("http://tomo.colopl.jp/s/top.do", jp.colopl.Config.url.top);
		assertEquals("http://tomo.colopl.jp/s/main.do", jp.colopl.Config.url.main);
		assertEquals("http://tomo.colopl.jp/s/near.do", jp.colopl.Config.url.hood);
		assertEquals("http://tomo.colopl.jp/s/tokusyuTop.do", jp.colopl.Config.url.special);
		assertEquals("http://tomo.colopl.jp/s/set.do", jp.colopl.Config.url.setting);
		assertEquals("http://tomo.colopl.jp/s/marketTop.do", jp.colopl.Config.url.market);
		assertEquals("http://tomo.colopl.jp/s/boardTop.do", jp.colopl.Config.url.board);
		assertEquals("http://tomo.colopl.jp/s/link.do", jp.colopl.Config.url.link);
		assertEquals("http://tomo.colopl.jp/s/c/colonies/%d,%s/info/help", jp.colopl.Config.url.help);
		assertEquals("http://tomo.colopl.jp/s/join.do", jp.colopl.Config.url.join);
		assertEquals("http://tomo.colopl.jp/s/c/smartphone/api/getColony.json", jp.colopl.Config.url.getColony);
		assertEquals("http://tomo.colopl.jp/s/c/smartphone/api/signedIn.json", jp.colopl.Config.url.signedIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signIn.json", jp.colopl.Config.url.signIn);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signUp.json", jp.colopl.Config.url.signUp);
		assertEquals("http://tomo.colopl.jp/c/c/signup/captchaImage.jpeg", jp.colopl.Config.url.captcha);
		assertEquals("http://tomo.colopl.jp/s/locateDo.do", jp.colopl.Config.url.checkIn);
		assertEquals("http://tomo.colopl.jp/s/locate.do", jp.colopl.Config.url.checkInLink);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/isValidTicket.json", jp.colopl.Config.url.isValidTicket);
		assertEquals("http://tomo.colopl.jp/s/c/changeDevice", jp.colopl.Config.url.changeDeviceStartsWith);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithSettings.json", jp.colopl.Config.url.changeDeviceWithSettings);
		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithoutSettings.json", jp.colopl.Config.url.changeDeviceWithoutSettings);
	}
}
