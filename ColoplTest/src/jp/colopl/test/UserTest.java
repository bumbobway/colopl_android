package jp.colopl.test;

import jp.colopl.User;
import jp.colopl.StartActivity;
import android.test.ActivityInstrumentationTestCase2;

public class UserTest extends ActivityInstrumentationTestCase2<StartActivity> {

	public UserTest() {
		super("jp.colopl", StartActivity.class);
	}

	public void testUser() {
		User.createInstance(this.getActivity());
		User user = User.getInstance();

		// ログアウト確認
		user.signOut();
		assertEquals(false, user.isSignedIn());
		assertEquals(null, user.getCookie());
		assertEquals(-1, user.getId());
		assertEquals(null, user.getUid());

		// ログイン確認（サーバー側の処理は除く）
		String cookieValue = "cookieValue";
		user.setCookie(cookieValue);
		assertEquals(cookieValue, user.getCookie());
		int id = 3;
		user.setId(id);
		assertEquals(id, user.getId());
		String uid = "5";
		user.setUid(uid);
		assertEquals(uid, user.getUid());

		// 再度ログイン確認
		user.signOut();
		assertEquals(false, user.isSignedIn());
		assertEquals(null, user.getCookie());
		assertEquals(-1, user.getId());
		assertEquals(null, user.getUid());
	}

}
