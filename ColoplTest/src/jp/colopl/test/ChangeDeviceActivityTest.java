package jp.colopl.test;

import jp.colopl.ChangeDeviceActivity;
import jp.colopl.config.Validator;
import android.app.Activity;
import android.test.ActivityInstrumentationTestCase2;

public class ChangeDeviceActivityTest extends ActivityInstrumentationTestCase2<ChangeDeviceActivity> {
	Activity activity;
	Validator validator;
	String errorMsg;

	public ChangeDeviceActivityTest() {
		super("jp.colopl", ChangeDeviceActivity.class);
	}

	@Override
	protected void setUp() throws Exception {
		super.setUp();
		this.activity = this.getActivity();
	}

	// ColoplActivityのgetMessages()のテスト
	public void testGetMessages() {
		assertEquals(null, this.getActivity().getMessages(""));
		assertEquals(null, this.getActivity().getMessages("[]"));
		assertEquals(null, this.getActivity().getMessages("[\"\"]"));
		assertEquals("msg1", this.getActivity().getMessages("[\"msg1\"]"));
		assertEquals("msg1\nmsg2", this.getActivity().getMessages("[\"msg1\", \"msg2\"]"));
		assertEquals("msg1\nmsg2\nmsg3", this.getActivity().getMessages("[\"msg1\", \"msg2\", \"msg3\"]"));
	}
}
