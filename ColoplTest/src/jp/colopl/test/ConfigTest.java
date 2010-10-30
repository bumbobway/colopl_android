package jp.colopl.test;

import org.json.JSONObject;

import junit.framework.TestCase;

public class ConfigTest extends TestCase {

	private String json =
		"{ \"time\": \"1279106622422\","
		  +"\"minimumVersion\": \"1\","
		  +"\"session\": { \"name\": \"pt\" },"
		  +"\"cookie\": { \"domain\": \"tomo.colopl.jp\" },"
		  +"\"token\": { \"name\": \"androidRequestToken\", \"update\": \"60000\" },"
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
					+"\"signIn\": \"http://tomo.colopl.jp/c/c/smartphone/api/signIn.json\","
					+"\"signUp\": \"http://tomo.colopl.jp/c/c/smartphone/api/signUp.json\","
					+"\"captcha\": \"http://tomo.colopl.jp/c/c/signup/captchaImage.jpeg\","
					+"\"checkIn\": \"http://tomo.colopl.jp/s/locateDo.do\","
					+"\"checkInLink\": \"http://tomo.colopl.jp/s/locate.do\","
					+"\"isValidTicket\": \"http://tomo.colopl.jp/c/c/smartphone/api/isValidTicket.json\","
					+"\"changeDeviceStartsWith\": \"http://tomo.colopl.jp/s/c/changeDevice\","
					+"\"changeDeviceWithSettings\": \"http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithSettings.json\","
					+"\"changeDeviceWithoutSettings\": \"http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithoutSettings.json\","
					+"\"terms\": \"http://colopl.jp/s/infoNewKiyakuTop.do\" } }";

	public void testConfig() throws Exception {
//		assertTrue(jp.colopl.config.Config.set(new JSONObject(json)));
//		assertEquals(1,						jp.colopl.config.Config.minimumVersion	  );
//		assertEquals("pt",					jp.jp.colopl.config.session.name	  );
//		assertEquals("tomo.colopl.jp",		jp.jp.colopl.config.cookie.domain	  );
//		assertEquals("androidRequestToken", jp.jp.colopl.config.token.name		  );
//		assertEquals(60000,					jp.jp.colopl.config.token.update	  );
//		assertEquals(3000,					jp.jp.colopl.config.validLocation.accuracy);
//		assertEquals(30000,					jp.jp.colopl.config.validLocation.timestamp);
//		assertEquals(15000,					jp.jp.colopl.config.checkIn.timeout);
//		assertEquals(5000,					jp.jp.colopl.config.checkIn.wait);
//		assertEquals("http://tomo.colopl.jp/s/top.do", jp.jp.colopl.config.url.top);
//		assertEquals("http://tomo.colopl.jp/s/main.do", jp.jp.colopl.config.url.main);
//		assertEquals("http://tomo.colopl.jp/s/near.do", jp.jp.colopl.config.url.hood);
//		assertEquals("http://tomo.colopl.jp/s/tokusyuTop.do", jp.jp.colopl.config.url.special);
//		assertEquals("http://tomo.colopl.jp/s/set.do", jp.jp.colopl.config.url.setting);
//		assertEquals("http://tomo.colopl.jp/s/marketTop.do", jp.jp.colopl.config.url.market);
//		assertEquals("http://tomo.colopl.jp/s/boardTop.do", jp.jp.colopl.config.url.board);
//		assertEquals("http://tomo.colopl.jp/s/link.do", jp.jp.colopl.config.url.link);
//		assertEquals("http://tomo.colopl.jp/s/c/colonies/%d,%s/info/help", jp.jp.colopl.config.url.help);
//		assertEquals("http://tomo.colopl.jp/s/join.do", jp.jp.colopl.config.url.join);
//		assertEquals("http://tomo.colopl.jp/s/c/smartphone/api/getColony.json", jp.jp.colopl.config.url.getColony);
//		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signIn.json", jp.jp.colopl.config.url.signIn);
//		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/signUp.json", jp.jp.colopl.config.url.signUp);
//		assertEquals("http://tomo.colopl.jp/c/c/signup/captchaImage.jpeg", jp.jp.colopl.config.url.captcha);
//		assertEquals("http://tomo.colopl.jp/s/locateDo.do", jp.jp.colopl.config.url.checkIn);
//		assertEquals("http://tomo.colopl.jp/s/locate.do", jp.jp.colopl.config.url.checkInLink);
//		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/isValidTicket.json", jp.jp.colopl.config.url.isValidTicket);
//		assertEquals("http://tomo.colopl.jp/s/c/changeDevice", jp.jp.colopl.config.url.changeDeviceStartsWith);
//		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithSettings.json", jp.jp.colopl.config.url.changeDeviceWithSettings);
//		assertEquals("http://tomo.colopl.jp/c/c/smartphone/api/changeDeviceWithoutSettings.json", jp.jp.colopl.config.url.changeDeviceWithoutSettings);
	}
}
