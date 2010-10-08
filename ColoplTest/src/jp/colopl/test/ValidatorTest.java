package jp.colopl.test;

import jp.colopl.StartActivity;
import jp.colopl.config.Validator;
import android.app.Activity;
import android.test.ActivityInstrumentationTestCase2;

public class ValidatorTest extends ActivityInstrumentationTestCase2<StartActivity> {
	String label, errorMsg;
	Activity activity;
	Validator validator;

	public ValidatorTest() {
		super("jp.colopl", StartActivity.class);
	}

	public void testValidator() {
		this.activity = this.getActivity();

		// validatesPresenceOf
		label = "presence1";
		validator = new Validator(activity);
		validator.validatesPresenceOf(null, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "presence2";
		validator = new Validator(activity);
		validator.validatesPresenceOf("", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesPresenceOf("not null", label);
		assertEquals(null, validator.getErrorMessages());


		// validatesFormatOf
		label = "format1";
		validator = new Validator(activity);
		validator.validatesFormatOf("alphabetonly", "^[a-z]+$", label);
		assertEquals(null, validator.getErrorMessages());

		label = "format2";
		validator = new Validator(activity);
		validator.validatesFormatOf("2numberadded", "^[a-z]+$", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_invalid_format), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "format3";
		validator = new Validator(activity);
		validator.validatesFormatOf("BIG", "^[a-z]+$", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_invalid_format), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		// validatesFormatOf alnum
		label = "alnum1";
		validator = new Validator(activity);
		validator.validatesFormatOf("alphaBetonly", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum2";
		validator = new Validator(activity);
		validator.validatesFormatOf("12alNum34", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum3";
		validator = new Validator(activity);
		validator.validatesFormatOf("12alN34um56", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum4";
		validator = new Validator(activity);
		validator.validatesFormatOf("alN34um", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum5";
		validator = new Validator(activity);
		validator.validatesFormatOf("@alN34um", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "alnum6";
		validator = new Validator(activity);
		validator.validatesFormatOf("alN34um?", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "alnum7";
		validator = new Validator(activity);
		validator.validatesFormatOf("alN3!4um", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validatesMaxLengthOf
		label = "max1";
		validator = new Validator(activity);
		validator.validatesMaxLengthOf("123", 3, label);
		assertEquals(null, validator.getErrorMessages());

		label = "max2";
		validator = new Validator(activity);
		validator.validatesMaxLengthOf("1234", 3, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 3);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validatesMinLengthOf
		label = "min1";
		validator = new Validator(activity);
		validator.validatesMinLengthOf("123", 3, label);
		assertEquals(null, validator.getErrorMessages());

		label = "min2";
		validator = new Validator(activity);
		validator.validatesMinLengthOf("12", 3, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), label, 3);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validatesLengthOf
		label = "length1";
		validator = new Validator(activity);
		validator.validatesLengthOf("12345", 3, 5, label);
		assertEquals(null, validator.getErrorMessages());

		label = "length2";
		validator = new Validator(activity);
		validator.validatesLengthOf("12", 3, 5, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), label, 3);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "length3";
		validator = new Validator(activity);
		validator.validatesLengthOf("123456", 3, 5, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 5);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validatesConfirmationOf
		label = "confirmation1";
		validator = new Validator(activity);
		validator.validatesConfirmationOf("value", "value", label);
		assertEquals(null, validator.getErrorMessages());

		label = "confirmation2";
		validator = new Validator(activity);
		validator.validatesConfirmationOf("value1", "value2", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.confirmation_does_not_match), label);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validator.countErrors
		label = "countErrors1";
		validator = new Validator(activity);
		assertEquals(0, validator.countErrors());

		validator.validatesPresenceOf(null, label);
		assertEquals(1, validator.countErrors());

		validator.validatesPresenceOf(null, label);
		assertEquals(2, validator.countErrors());

		validator.validatesPresenceOf(null, label);
		assertEquals(3, validator.countErrors());


		// getErrorMessages
		validator = new Validator(activity);

		label = "no error";
		validator.validatesPresenceOf("not null", label);
		assertEquals(null, validator.getErrorMessages());

		label = "presence";
		validator.validatesPresenceOf(null, label);
		String errorMsg1 = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(errorMsg1, validator.getErrorMessages());

		label = "alnum";
		validator.validatesFormatOf("@alN34um", Validator.ALNUM, label);
		String errorMsg2 = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg1+"\n"+errorMsg2, validator.getErrorMessages());

		label = "max";
		validator.validatesMaxLengthOf("1234", 3, label);
		String errorMsg3 = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 3);
		assertEquals(errorMsg1+"\n"+errorMsg2+"\n"+errorMsg3, validator.getErrorMessages());


		// validatesUsername
		String username = activity.getString(jp.colopl.R.string.username);

		validator = new Validator(activity);
		validator.validatesUsername("shouldbeok");
		assertEquals(null, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesUsername(null);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), username);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesUsername("invalid_format");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), username);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesUsername("s");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), username, 5);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesUsername("tooooooooooolongpassword");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), username, 16);
		assertEquals(errorMsg, validator.getErrorMessages());

		// validatesPassword
		String password = activity.getString(jp.colopl.R.string.password);

		validator = new Validator(activity);
		validator.validatesPassword("shouldbeok");
		assertEquals(null, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesPassword(null);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), password);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesPassword("invalid_format");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), password);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesPassword("s");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), password, 5);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validatesPassword("tooooooooooolongpassword");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), password, 16);
		assertEquals(errorMsg, validator.getErrorMessages());
	}
}
