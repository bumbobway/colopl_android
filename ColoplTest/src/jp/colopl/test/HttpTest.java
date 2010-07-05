package jp.colopl.test;

import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import jp.colopl.HTTP;
import junit.framework.TestCase;

public class HttpTest extends TestCase {
	final private String host  = "http://tomo.colopl.jp";

	private void assertGetContentsEquals(String expected, String url) {
		String response = HTTP.get(host+url, null);
		assertEquals(expected, (response == null) ? null : response.trim());
	}

	public void testGet() {
		if (AllTests.runHttpTests) {
			assertGetContentsEquals("null<>null<>null", "/s/c/smartphone/api/test/http/get");
			assertGetContentsEquals("value1<>null<>null", "/s/c/smartphone/api/test/http/get?param1=value1");
			assertGetContentsEquals("value1<>value2<>null", "/s/c/smartphone/api/test/http/get?param1=value1&param2=value2");
			assertGetContentsEquals("value1<>value2<>value3", "/s/c/smartphone/api/test/http/get?param1=value1&param2=value2&param3=value3");
		}
	}

	private void assertPostContentsEquals(String expected, List<NameValuePair> postData) {
		String response = HTTP.post(host+"/s/c/smartphone/api/test/http/post", postData);
		assertEquals(expected, (response == null) ? null : response.trim());
	}

	public void testPost() {
		if (AllTests.runHttpTests) {
			List<NameValuePair> postData;

			assertPostContentsEquals("null<>null<>null", new ArrayList<NameValuePair>(0));

			postData = new ArrayList<NameValuePair>(1);
			postData.add(new BasicNameValuePair("param1", "value1"));
			assertPostContentsEquals("value1<>null<>null", postData);

			postData = new ArrayList<NameValuePair>(2);
			postData.add(new BasicNameValuePair("param1", "value1"));
			postData.add(new BasicNameValuePair("param2", "value2"));
			assertPostContentsEquals("value1<>value2<>null", postData);

			postData = new ArrayList<NameValuePair>(3);
			postData.add(new BasicNameValuePair("param1", "value1"));
			postData.add(new BasicNameValuePair("param2", "value2"));
			postData.add(new BasicNameValuePair("param3", "value3"));
			assertPostContentsEquals("value1<>value2<>value3", postData);
		}
	}

	private void assertEqualsCookie(String cookie) {
		String response = HTTP.get(host+"/s/c/smartphone/api/test/http/cookie", "test="+cookie);
		assertEquals(cookie, (response == null) ? null : response.trim());
	}

	public void testCookie() {
		if (AllTests.runHttpTests) {
			assertEqualsCookie("foo");
			assertEqualsCookie("bar");
		}
	}
}
