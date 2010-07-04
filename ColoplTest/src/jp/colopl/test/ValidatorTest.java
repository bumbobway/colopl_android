package jp.colopl.test;

import jp.colopl.StartActivity;
import jp.colopl.Validator;
import android.app.Activity;
import android.test.ActivityInstrumentationTestCase2;

public class ValidatorTest extends ActivityInstrumentationTestCase2<StartActivity> {
	String label, errorMsg;
	Activity activity;
	Validator validator;

	public ValidatorTest() {
		super("jp.colopl", StartActivity.class);
	}

	@Override
	public void setUp() throws Exception {
		super.setUp();
		this.activity = this.getActivity();
	}

	public void testPresence() {
		label = "label1";
		validator = new Validator(activity);
		validator.validates_presence_of(null, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(validator.getErrorMessages(), errorMsg);

		label = "label2";
		validator = new Validator(activity);
		validator.validates_presence_of("", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(validator.getErrorMessages(), errorMsg);

		validator = new Validator(activity);
		validator.validates_presence_of("not null", label);
		assertEquals(validator.getErrorMessages(), null);
	}

	public void testFormat() {
	}

	public void testMax() {
	}

	public void testMin() {
	}

	public void testLength() {
	}

	public void testConfirmation() {
	}

	public void testAll() {
	}
}
