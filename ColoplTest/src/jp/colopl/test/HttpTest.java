package jp.colopl.test;

import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import jp.colopl.HTTP;
import junit.framework.TestCase;

/*
■ このテストを実行する方法

(1) /path/to/colopl/colopl/web/src/main/java/jp/colopl/smartphone/web/ApiController.javaに下記のコードを追加
<code>
	@RequestMapping(value = "/smartphone/api/test/http/get", method = RequestMethod.GET)
	public ModelAndView get(@RequestParam(required = false) final String param1,
			@RequestParam(required = false) final String param2, @RequestParam(required = false) final String param3) {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("val", param1 + "<>" + param2 + "<>" + param3);
		mav.setViewName("smartphone/api/test");
		return mav;
	}

	@RequestMapping(value = "/smartphone/api/test/http/post", method = RequestMethod.POST)
	public ModelAndView post(@RequestParam(required = false) final String param1,
			@RequestParam(required = false) final String param2, @RequestParam(required = false) final String param3) {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("val", param1 + "<>" + param2 + "<>" + param3);
		mav.setViewName("smartphone/api/test");
		return mav;
	}

	@RequestMapping(value = "/smartphone/api/test/http/cookie", method = RequestMethod.GET)
	public ModelAndView cookie1(final HttpServletRequest request) {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("val", WebUtil.getCookieValue(request, "test"));
		mav.setViewName("smartphone/api/test");
		return mav;
	}
</code>

(2) /path/to/colopl/colopl/web/src/main/webapp/WEB-INF/jsps/smartphone/api/test.jspを作成
<code>${val}</code>

(3) s/runThisTests = false/runThisTests = true/

*/

public class HttpTest extends TestCase {
	final Boolean runThisTests = false;
	final private String host  = "http://tomo.colopl.jp";

	private void assertGetContentsEquals(String url, String value) {
		String response = HTTP.get(host+url, null);
		assertEquals((response == null) ? null : response.trim(), value);
	}

	public void testGet() {
		if (runThisTests) {
			assertGetContentsEquals("/s/c/smartphone/api/test/http/get", "null<>null<>null");
			assertGetContentsEquals("/s/c/smartphone/api/test/http/get?param1=value1", "value1<>null<>null");
			assertGetContentsEquals("/s/c/smartphone/api/test/http/get?param1=value1&param2=value2", "value1<>value2<>null");
			assertGetContentsEquals("/s/c/smartphone/api/test/http/get?param1=value1&param2=value2&param3=value3", "value1<>value2<>value3");
		}
	}

	private void assertPostContentsEquals(List<NameValuePair> postData, String value) {
		String response = HTTP.post(host+"/s/c/smartphone/api/test/http/post", postData);
		assertEquals((response == null) ? null : response.trim(), value);
	}

	public void testPost() {
		if (runThisTests) {
			List<NameValuePair> postData;

			assertPostContentsEquals(new ArrayList<NameValuePair>(0), "null<>null<>null");

			postData = new ArrayList<NameValuePair>(1);
			postData.add(new BasicNameValuePair("param1", "value1"));
			assertPostContentsEquals(postData, "value1<>null<>null");

			postData = new ArrayList<NameValuePair>(2);
			postData.add(new BasicNameValuePair("param1", "value1"));
			postData.add(new BasicNameValuePair("param2", "value2"));
			assertPostContentsEquals(postData, "value1<>value2<>null");

			postData = new ArrayList<NameValuePair>(3);
			postData.add(new BasicNameValuePair("param1", "value1"));
			postData.add(new BasicNameValuePair("param2", "value2"));
			postData.add(new BasicNameValuePair("param3", "value3"));
			assertPostContentsEquals(postData, "value1<>value2<>value3");
		}
	}

	private void assertEqualsCookie(String cookie) {
		String response = HTTP.get(host+"/s/c/smartphone/api/test/http/cookie", "test="+cookie);
		assertEquals((response == null) ? null : response.trim(), cookie);
	}

	public void testCookie() {
		if (runThisTests) {
			assertEqualsCookie("foo");
			assertEqualsCookie("bar");
		}
	}
}
