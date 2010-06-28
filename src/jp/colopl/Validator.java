package jp.colopl;

import java.util.ArrayList;
import android.content.Context;

// Form validation class
public class Validator {
	private ArrayList<String> errorMessages;
	private String joiner = "\n";

	/**
	 * Constructor
	 */
	public Validator() {
		errorMessages = new ArrayList<String>();
	}

	/**
	 * 未入力validation実行
	 */
	public void validates_presence_of(Context context, String value, String label) {
		if (value.length() == 0) {
			errorMessages.add(String.format(context.getString(R.string.cannot_be_empty), label));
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
		return msgs;
	}
}
