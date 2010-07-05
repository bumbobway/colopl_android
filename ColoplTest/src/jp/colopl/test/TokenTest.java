package jp.colopl.test;

import android.util.Log;
import jp.colopl.Token;
import junit.framework.TestCase;

/*
■ このテストを実行する方法

(1) /path/to/colopl/colopl/web/src/main/java/jp/colopl/smartphone/web/ApiController.javaに下記のコードを追加
<code>
	@RequestMapping(value = "/smartphone/api/test/token", method = RequestMethod.GET)
	public ModelAndView token() {
		final ModelAndView mav = new ModelAndView();
		mav.addObject("id", "id");
		mav.addObject("token", "token");
		mav.setViewName("smartphone/api/token");
		return mav;
	}
</code>

(2) 下記２つのファイルを作成
/path/to/colopl/colopl/web/src/main/webapp/WEB-INF/jsps/smartphone/api/token.jsp
<code>{"id":"${id}", "token":"${token}"}</code>

(3) s/runThisTests = false/runThisTests = true/

*/

public class TokenTest extends TestCase {
	final Boolean runThisTests = false;
	final private String host  = "http://tomo.colopl.jp";

	public void testToken() {
		if (runThisTests) {
			Token token = new Token(host+"/s/c/smartphone/api/test/token");
			assertEquals("id", token.getId());
			assertEquals("token", token.getToken());
			assertEquals("42c152c31a1d3407ed7ef562ab6b177a", token.getEncryptedToken());
		}
	}
}
