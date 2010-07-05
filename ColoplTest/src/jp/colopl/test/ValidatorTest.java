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
		if (this.activity == null) {
			this.activity = this.getActivity();
		}
	}

	public void testPresence() {
		label = "presence1";
		validator = new Validator(activity);
		validator.validates_presence_of(null, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(validator.getErrorMessages(), errorMsg);

		label = "presence2";
		validator = new Validator(activity);
		validator.validates_presence_of("", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(validator.getErrorMessages(), errorMsg);

		validator = new Validator(activity);
		validator.validates_presence_of("not null", label);
		assertEquals(validator.getErrorMessages(), null);
	}

	public void testFormat() {
		label = "format1";
		validator = new Validator(activity);
		validator.validates_format_of("alphabetonly", "^[a-z]+$", label);
		assertEquals(validator.getErrorMessages(), null);

		label = "format2";
		validator = new Validator(activity);
		validator.validates_format_of("2numberadded", "^[a-z]+$", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_invalid_format), label);
		assertEquals(validator.getErrorMessages(), errorMsg);

		label = "format3";
		validator = new Validator(activity);
		validator.validates_format_of("BIG", "^[a-z]+$", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_invalid_format), label);
		assertEquals(validator.getErrorMessages(), errorMsg);
	}

	public void testFormatAlnum() {
		label = "alnum1";
		validator = new Validator(activity);
		validator.validates_format_of("alphaBetonly", Validator.ALNUM, label);
		assertEquals(validator.getErrorMessages(), null);

		label = "alnum2";
		validator = new Validator(activity);
		validator.validates_format_of("12alNum34", Validator.ALNUM, label);
		assertEquals(validator.getErrorMessages(), null);

		label = "alnum3";
		validator = new Validator(activity);
		validator.validates_format_of("12alN34um56", Validator.ALNUM, label);
		assertEquals(validator.getErrorMessages(), null);

		label = "alnum4";
		validator = new Validator(activity);
		validator.validates_format_of("alN34um", Validator.ALNUM, label);
		assertEquals(validator.getErrorMessages(), null);

		label = "alnum5";
		validator = new Validator(activity);
		validator.validates_format_of("@alN34um", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(validator.getErrorMessages(), errorMsg);

		label = "alnum6";
		validator = new Validator(activity);
		validator.validates_format_of("alN34um?", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(validator.getErrorMessages(), errorMsg);

		label = "alnum7";
		validator = new Validator(activity);
		validator.validates_format_of("alN3!4um", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(validator.getErrorMessages(), errorMsg);
	}

	public void testMaxLength() {
		label = "max1";
		validator = new Validator(activity);
		validator.validates_max_length_of("123", 3, label);
		assertEquals(validator.getErrorMessages(), null);

		label = "max2";
		validator = new Validator(activity);
		validator.validates_max_length_of("1234", 3, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 3);
		assertEquals(validator.getErrorMessages(), errorMsg);
	}

	public void testMinLength() {
		label = "min1";
		validator = new Validator(activity);
		validator.validates_min_length_of("123", 3, label);
		assertEquals(validator.getErrorMessages(), null);

		label = "min2";
		validator = new Validator(activity);
		validator.validates_min_length_of("12", 3, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), label, 3);
		assertEquals(validator.getErrorMessages(), errorMsg);
	}

	public void testLength() {
		label = "length1";
		validator = new Validator(activity);
		validator.validates_length_of("12345", 3, 5, label);
		assertEquals(validator.getErrorMessages(), null);

		label = "length2";
		validator = new Validator(activity);
		validator.validates_length_of("12", 3, 5, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), label, 3);
		assertEquals(validator.getErrorMessages(), errorMsg);

		label = "length3";
		validator = new Validator(activity);
		validator.validates_length_of("123456", 3, 5, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 5);
		assertEquals(validator.getErrorMessages(), errorMsg);
	}

	public void testConfirmation() {
		label = "confirmation1";
		validator = new Validator(activity);
		validator.validates_confirmation_of("value", "value", label);
		assertEquals(validator.getErrorMessages(), null);

		label = "confirmation2";
		validator = new Validator(activity);
		validator.validates_confirmation_of("value1", "value2", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.confirmation_does_not_match), label);
		assertEquals(validator.getErrorMessages(), errorMsg);
	}

	public void testCountErrors() {
		label = "countErrors1";
		validator = new Validator(activity);
		assertEquals(validator.countErrors(), 0);

		validator.validates_presence_of(null, label);
		assertEquals(validator.countErrors(), 1);

		validator.validates_presence_of(null, label);
		assertEquals(validator.countErrors(), 2);

		validator.validates_presence_of(null, label);
		assertEquals(validator.countErrors(), 3);
	}

	public void testGetErrorMessages() {
		validator = new Validator(activity);

		label = "no error";
		validator.validates_presence_of("not null", label);
		assertEquals(validator.getErrorMessages(), null);

		label = "presence";
		validator.validates_presence_of(null, label);
		String errorMsg1 = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(validator.getErrorMessages(), errorMsg1);

		label = "alnum";
		validator.validates_format_of("@alN34um", Validator.ALNUM, label);
		String errorMsg2 = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(validator.getErrorMessages(), errorMsg1+"\n"+errorMsg2);

		label = "max";
		validator.validates_max_length_of("1234", 3, label);
		String errorMsg3 = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 3);
		assertEquals(validator.getErrorMessages(), errorMsg1+"\n"+errorMsg2+"\n"+errorMsg3);
	}
}
