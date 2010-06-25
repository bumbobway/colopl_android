package jp.colopl;

import android.os.Bundle;

/**
 * 機種変更時にパスワードと秘密の質問を設定するActivity
 */
public class EditAccountActivity extends ColoplActivity {

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.edit_account);
	}
}
