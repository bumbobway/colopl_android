package jp.colopl;

import java.util.ArrayList;
import java.util.regex.Pattern;
import android.content.Context;

/**
 * Validation class
 */
public class Validator {

	/* エラーメッセージ */
	private ArrayList<String> errorMessages;
	/* エラーメッセージ連結文字列 */
	private String joiner = "\n";
	/* R.string.xxx を取得するContext */
	private Context context;
	/* Format validation定数: alnum */
	public final static String ALNUM = "alnum";

	/**
	 * Constructor
	 */
	public Validator(Context context) {
		this.context = context;
		errorMessages = new ArrayList<String>();
	}

	/**
	 * 未入力validation
	 * 
	 * @param value   値
	 * @param label   表示ラベル
	 */
	public void validates_presence_of(String value, String label) {
		if (value == null || value.length() == 0) {
			errorMessages.add(String.format(context.getString(R.string.cannot_be_empty), label));
		}
	}

	/**
	 * format validation
	 *
	 * @param value   値
	 * @param format  フォーマット
	 * @param label   表示ラベル
	 */
	public void validates_format_of(String value, String format, String label) {
		if (value == null || value.length() == 0) return;

		int errorCode = R.string.is_invalid_format;
		if (format.equals(ALNUM)) {
			format = "^[a-zA-Z0-9]+$";
			errorCode = R.string.must_be_alnum;
		}

		if (!Pattern.matches(format, value)) {
			errorMessages.add(String.format(context.getString(errorCode), label));
		}
	}

	/**
	 * 最大文字数のvalidation
	 *
	 * @param value   値
	 * @param max     最大文字数
	 * @param label   表示ラベル
	 */
	public void validates_max_length_of(String value, int max, String label) {
		if (value == null) return;
		if (value.length() != 0 && value.length() > max) {
			errorMessages.add(String.format(context.getString(R.string.is_too_long), label, max));
		}
	}

	/**
	 * 最小文字数のvalidation
	 *
	 * @param value   値
	 * @param min     最小文字数
	 * @param label   表示ラベル
	 */
	public void validates_min_length_of(String value, int min, String label) {
		if (value == null) return;
		if (value.length() != 0 && value.length() < min) {
			errorMessages.add(String.format(context.getString(R.string.is_too_short), label, min));
		}
	}

	/**
	 * 最小＆最大文字数のvalidation
	 *
	 * @param value   値
	 * @param min     最小文字数
	 * @param max     最大文字数
	 * @param label   表示ラベル
	 */
	public void validates_length_of(String value, int min, int max, String label) {
		if (value == null || value.length() == 0) return;

		if (value.length() > max) {
			errorMessages.add(String.format(context.getString(R.string.is_too_long), label, max));
		} else if (value.length() < min) {
			errorMessages.add(String.format(context.getString(R.string.is_too_short), label, min));
		}
	}

	/**
	 * 入力値が確認用のものと一致するかを検証
	 *
	 * @param value   値
	 * @param confirm 値（確認用）
	 * @param label   表示ラベル
	 */
	public void validates_confirmation_of(String value, String confirm, String label) {
		if (!value.equals(confirm)) {
			errorMessages.add(String.format(context.getString(R.string.confirmation_does_not_match), label));
		}
	}

	/**
	 * Colopl platform username validations
	 *
	 * @param username ユーザー名
	 */
	public void validates_username(String username) {
		this.validates_presence_of(username, context.getString(R.string.username));
		this.validates_format_of(username, Validator.ALNUM, context.getString(R.string.username));
		this.validates_length_of(username, 5, 16, context.getString(R.string.username));
	}

	/**
	 * Colopl platform password validations
	 *
	 * @param password パスワード
	 */
	public void validates_password(String password) {
		this.validates_presence_of(password, context.getString(R.string.password));
		this.validates_format_of(password, Validator.ALNUM, context.getString(R.string.password));
		this.validates_length_of(password, 5, 16, context.getString(R.string.password));
	}

	/**
	 * エラーの数を返す
	 * 
	 * @return エラーの数
	 */
	public int countErrors() {
		return errorMessages.size();
	}

	/**
	 * エラーメッセージを文字列で返す
	 * 
	 * @return エラーメッセージ
	 */
	public String getErrorMessages() {
		if (countErrors() == 0) return null;

		String msgs = "";
		for (String m : errorMessages) msgs += m+joiner;
		return msgs.trim();
	}
}
