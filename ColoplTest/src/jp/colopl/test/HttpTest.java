package jp.colopl.test;

import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import jp.colopl.util.HTTP;
import junit.framework.TestCase;

public class HttpTest extends TestCase {
	private void assertGetContentsEquals(String expected, String url) {
		String response = HTTP.get(Config.host+url, null);
		assertEquals(expected, (response == null) ? null : response.trim());
	}

	public void testGet() {
		if (Config.runHttpTests) {
			assertGetContentsEquals("null<>null<>null", "/s/c/smartphone/api/test/http/get");
			assertGetContentsEquals("value1<>null<>null", "/s/c/smartphone/api/test/http/get?param1=value1");
			assertGetContentsEquals("value1<>value2<>null", "/s/c/smartphone/api/test/http/get?param1=value1&param2=value2");
			assertGetContentsEquals("value1<>value2<>value3", "/s/c/smartphone/api/test/http/get?param1=value1&param2=value2&param3=value3");
		}
	}

	private void assertPostContentsEquals(String expected, List<NameValuePair> postData, String cookie) {
		String response = HTTP.post(Config.host+"/s/c/smartphone/api/test/http/post", postData, cookie);
		assertEquals(expected, (response == null) ? null : response.trim());
	}

	public void testPost() {
		if (Config.runHttpTests) {
			List<NameValuePair> postData;
			assertPostContentsEquals("null<>null<>null", new ArrayList<NameValuePair>(0), null);

			postData = new ArrayList<NameValuePair>(1);
			postData.add(new BasicNameValuePair("param1", "value1"));
			assertPostContentsEquals("value1<>null<>null", postData, null);

			postData = new ArrayList<NameValuePair>(2);
			postData.add(new BasicNameValuePair("param1", "value1"));
			postData.add(new BasicNameValuePair("param2", "value2"));
			assertPostContentsEquals("value1<>value2<>null", postData, null);

			postData = new ArrayList<NameValuePair>(3);
			postData.add(new BasicNameValuePair("param1", "value1"));
			postData.add(new BasicNameValuePair("param2", "value2"));
			postData.add(new BasicNameValuePair("param3", "value3"));
			assertPostContentsEquals("value1<>value2<>value3", postData, null);
		}
	}

	private void assertEqualsCookieGet(String cookie) {
		String response = HTTP.get(Config.host+"/s/c/smartphone/api/test/http/cookie", "test="+cookie);
		assertEquals(cookie, (response == null) ? null : response.trim());
	}

	private void assertEqualsCookiePost(String cookie) {
		List<NameValuePair> postData = new ArrayList<NameValuePair>(0);
		String response = HTTP.post(Config.host+"/s/c/smartphone/api/test/http/cookie", postData, "test="+cookie);
		assertEquals(cookie, (response == null) ? null : response.trim());
	}

	public void testCookie() {
		if (Config.runHttpTests) {
			assertEqualsCookieGet("foo");
			assertEqualsCookieGet("bar");
			assertEqualsCookiePost("foo");
			assertEqualsCookiePost("bar");
		}
	}
}
