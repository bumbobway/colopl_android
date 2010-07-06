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

	public void testValidator() {
		this.activity = this.getActivity();

		// validates_presence_of
		label = "presence1";
		validator = new Validator(activity);
		validator.validates_presence_of(null, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "presence2";
		validator = new Validator(activity);
		validator.validates_presence_of("", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		validator = new Validator(activity);
		validator.validates_presence_of("not null", label);
		assertEquals(null, validator.getErrorMessages());


		// validates_format_of
		label = "format1";
		validator = new Validator(activity);
		validator.validates_format_of("alphabetonly", "^[a-z]+$", label);
		assertEquals(null, validator.getErrorMessages());

		label = "format2";
		validator = new Validator(activity);
		validator.validates_format_of("2numberadded", "^[a-z]+$", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_invalid_format), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "format3";
		validator = new Validator(activity);
		validator.validates_format_of("BIG", "^[a-z]+$", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_invalid_format), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		// validates_format_of alnum
		label = "alnum1";
		validator = new Validator(activity);
		validator.validates_format_of("alphaBetonly", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum2";
		validator = new Validator(activity);
		validator.validates_format_of("12alNum34", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum3";
		validator = new Validator(activity);
		validator.validates_format_of("12alN34um56", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum4";
		validator = new Validator(activity);
		validator.validates_format_of("alN34um", Validator.ALNUM, label);
		assertEquals(null, validator.getErrorMessages());

		label = "alnum5";
		validator = new Validator(activity);
		validator.validates_format_of("@alN34um", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "alnum6";
		validator = new Validator(activity);
		validator.validates_format_of("alN34um?", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "alnum7";
		validator = new Validator(activity);
		validator.validates_format_of("alN3!4um", Validator.ALNUM, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validates_max_length_of
		label = "max1";
		validator = new Validator(activity);
		validator.validates_max_length_of("123", 3, label);
		assertEquals(null, validator.getErrorMessages());

		label = "max2";
		validator = new Validator(activity);
		validator.validates_max_length_of("1234", 3, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 3);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validates_min_length_of
		label = "min1";
		validator = new Validator(activity);
		validator.validates_min_length_of("123", 3, label);
		assertEquals(null, validator.getErrorMessages());

		label = "min2";
		validator = new Validator(activity);
		validator.validates_min_length_of("12", 3, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), label, 3);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validates_length_of
		label = "length1";
		validator = new Validator(activity);
		validator.validates_length_of("12345", 3, 5, label);
		assertEquals(null, validator.getErrorMessages());

		label = "length2";
		validator = new Validator(activity);
		validator.validates_length_of("12", 3, 5, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), label, 3);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "length3";
		validator = new Validator(activity);
		validator.validates_length_of("123456", 3, 5, label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 5);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validates_confirmation_of
		label = "confirmation1";
		validator = new Validator(activity);
		validator.validates_confirmation_of("value", "value", label);
		assertEquals(null, validator.getErrorMessages());

		label = "confirmation2";
		validator = new Validator(activity);
		validator.validates_confirmation_of("value1", "value2", label);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.confirmation_does_not_match), label);
		assertEquals(errorMsg, validator.getErrorMessages());


		// validator.countErrors
		label = "countErrors1";
		validator = new Validator(activity);
		assertEquals(0, validator.countErrors());

		validator.validates_presence_of(null, label);
		assertEquals(1, validator.countErrors());

		validator.validates_presence_of(null, label);
		assertEquals(2, validator.countErrors());

		validator.validates_presence_of(null, label);
		assertEquals(3, validator.countErrors());


		// getErrorMessages
		validator = new Validator(activity);

		label = "no error";
		validator.validates_presence_of("not null", label);
		assertEquals(null, validator.getErrorMessages());

		label = "presence";
		validator.validates_presence_of(null, label);
		String errorMsg1 = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), label);
		assertEquals(errorMsg1, validator.getErrorMessages());

		label = "alnum";
		validator.validates_format_of("@alN34um", Validator.ALNUM, label);
		String errorMsg2 = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), label);
		assertEquals(errorMsg1+"\n"+errorMsg2, validator.getErrorMessages());

		label = "max";
		validator.validates_max_length_of("1234", 3, label);
		String errorMsg3 = String.format(activity.getString(jp.colopl.R.string.is_too_long), label, 3);
		assertEquals(errorMsg1+"\n"+errorMsg2+"\n"+errorMsg3, validator.getErrorMessages());


		// validates_username
		String username = activity.getString(jp.colopl.R.string.username);

		label = "username1";
		validator = new Validator(activity);
		validator.validates_username("shouldbeok");
		assertEquals(null, validator.getErrorMessages());

		label = "username2";
		validator = new Validator(activity);
		validator.validates_username(null);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), username);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "username3";
		validator = new Validator(activity);
		validator.validates_username("invalid_format");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), username);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "username4";
		validator = new Validator(activity);
		validator.validates_username("s");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), username, 5);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "username5";
		validator = new Validator(activity);
		validator.validates_username("tooooooooooolongpassword");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), username, 16);
		assertEquals(errorMsg, validator.getErrorMessages());

		// validates_password
		String password = activity.getString(jp.colopl.R.string.password);

		label = "password1";
		validator = new Validator(activity);
		validator.validates_password("shouldbeok");
		assertEquals(null, validator.getErrorMessages());

		label = "password2";
		validator = new Validator(activity);
		validator.validates_password(null);
		errorMsg = String.format(activity.getString(jp.colopl.R.string.cannot_be_empty), password);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "password3";
		validator = new Validator(activity);
		validator.validates_password("invalid_format");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.must_be_alnum), password);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "password4";
		validator = new Validator(activity);
		validator.validates_password("s");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_short), password, 5);
		assertEquals(errorMsg, validator.getErrorMessages());

		label = "password5";
		validator = new Validator(activity);
		validator.validates_password("tooooooooooolongpassword");
		errorMsg = String.format(activity.getString(jp.colopl.R.string.is_too_long), password, 16);
		assertEquals(errorMsg, validator.getErrorMessages());
	}
}
