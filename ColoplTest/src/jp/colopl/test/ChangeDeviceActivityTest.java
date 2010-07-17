package jp.colopl.test;

import jp.colopl.ChangeDeviceActivity;
import jp.colopl.Validator;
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

	public void testGetValidator() {
		String username  = "username1";
		String password  = "password1";
		String password2 = "password1";
		String question  = "pet name";
		String answer    = "ken";

		// no error
		validator = this.getActivity().getValidator(username, password, password2, question, answer);
		assertEquals(null, validator.getErrorMessages());

		// empty
		validator = this.getActivity().getValidator("", "", "", "", "");
		errorMsg =
			String.format(activity.getString(jp.colopl.R.string.cannot_be_empty),
						  activity.getString(jp.colopl.R.string.username))+"\n"+
			String.format(activity.getString(jp.colopl.R.string.cannot_be_empty),
						  activity.getString(jp.colopl.R.string.password))+"\n"+
			String.format(activity.getString(jp.colopl.R.string.cannot_be_empty),
						  activity.getString(jp.colopl.R.string.question))+"\n"+
			String.format(activity.getString(jp.colopl.R.string.cannot_be_empty),
						  activity.getString(jp.colopl.R.string.answer));
		assertEquals(errorMsg, validator.getErrorMessages());

		// too long
		String tooLong = "tooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooLong";
		validator = this.getActivity().getValidator(tooLong, tooLong, tooLong, tooLong, tooLong);
		errorMsg =
			String.format(activity.getString(jp.colopl.R.string.is_too_long),
						  activity.getString(jp.colopl.R.string.username), 16)+"\n"+
			String.format(activity.getString(jp.colopl.R.string.is_too_long),
						  activity.getString(jp.colopl.R.string.password), 16)+"\n"+
			String.format(activity.getString(jp.colopl.R.string.is_too_long),
						  activity.getString(jp.colopl.R.string.question), 64)+"\n"+
			String.format(activity.getString(jp.colopl.R.string.is_too_long),
						  activity.getString(jp.colopl.R.string.answer), 64);
		assertEquals(errorMsg, validator.getErrorMessages());

		// too short
		validator = this.getActivity().getValidator("s", "s", "s", question, answer);
		errorMsg =
			String.format(activity.getString(jp.colopl.R.string.is_too_short),
						  activity.getString(jp.colopl.R.string.username), 5)+"\n"+
			String.format(activity.getString(jp.colopl.R.string.is_too_short),
						  activity.getString(jp.colopl.R.string.password), 5);
		assertEquals(errorMsg, validator.getErrorMessages());

		// invalid format
		validator = this.getActivity().getValidator("!@#$%%Z^", "!@#$%%Z^", "!@#$%%Z^", question, answer);
		errorMsg =
			String.format(activity.getString(jp.colopl.R.string.must_be_alnum),
						  activity.getString(jp.colopl.R.string.username))+"\n"+
			String.format(activity.getString(jp.colopl.R.string.must_be_alnum),
						  activity.getString(jp.colopl.R.string.password));
		assertEquals(errorMsg, validator.getErrorMessages());

		// confirmation doesn't match
		validator = this.getActivity().getValidator(username, "pass1", "pass2", question, answer);
		errorMsg =
			String.format(activity.getString(jp.colopl.R.string.confirmation_does_not_match),
						  activity.getString(jp.colopl.R.string.password));
		assertEquals(errorMsg, validator.getErrorMessages());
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
