package jp.colopl;

import java.util.ArrayList;
import java.util.regex.Pattern;
import android.content.Context;

// Form validation class
public class Validator {
	private ArrayList<String> errorMessages;
	private String joiner = "\n";
	private Context context;
	final static String ALNUM = "alnum";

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
	 * @param context コンテキスト
	 * @param value   値
	 * @param label   表示ラベル
	 */
	public void validates_presence_of(String value, String label) {
		if (value.length() == 0) {
			errorMessages.add(String.format(context.getString(R.string.cannot_be_empty), label));
		}
	}

	/**
	 * format validation
	 *
	 * @param context コンテキスト
	 * @param value   値
	 * @param regexp  フォーマット（正規表現）
	 * @param label   表示ラベル
	 */
	public void validates_format_of(String value, String format, String label) {
		if (value.length() == 0) return;

		int errorCode = R.string.cannot_be_empty;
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
	 * @param context コンテキスト
	 * @param value   値
	 * @param max     最大文字数
	 * @param label   表示ラベル
	 */
	public void validates_max_length_of(String value, int max, String label) {
		if (value.length() != 0 && value.length() > max) {
			errorMessages.add(String.format(context.getString(R.string.is_too_long), label, max));
		}
	}

	/**
	 * 最小文字数のvalidation
	 *
	 * @param context コンテキスト
	 * @param value   値
	 * @param min     最小文字数
	 * @param label   表示ラベル
	 */
	public void validates_min_length_of(String value, int min, String label) {
		if (value.length() != 0 && value.length() < min) {
			errorMessages.add(String.format(context.getString(R.string.is_too_short), label, min));
		}
	}

	/**
	 * 最小＆最大文字数のvalidation
	 *
	 * @param context コンテキスト
	 * @param value   値
	 * @param min     最小文字数
	 * @param max     最大文字数
	 * @param label   表示ラベル
	 */
	public void validates_length_of(String value, int min, int max, String label) {
		if (value.length() == 0) return;

		if (value.length() > max) {
			errorMessages.add(String.format(context.getString(R.string.is_too_long), label, max));
		} else if (value.length() < min) {
			errorMessages.add(String.format(context.getString(R.string.is_too_short), label, min));
		}
	}


	/**
	 * 入力値が確認用のものと一致するかを検証
	 *
	 * @param context コンテキスト
	 * @param value   値
	 * @param confirm 
	 * @param label   表示ラベル
	 */
	public void validates_confirmation_of(String value, String confirm, String label) {
		if (!value.equals(confirm)) {
			errorMessages.add(String.format(context.getString(R.string.confirmation_does_not_match), label));
		}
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
