package jp.colopl;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;

/**
 * 機種変更時にパスワードと秘密の質問を設定、もしくはパスワードの再入力を行うActivity
 */
public class EditAccountActivity extends ColoplActivity {
	private String token;
	private String tokenId;

	// Intentで起動
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		Intent intent = getIntent();
		this.token   = intent.getStringExtra("token");
		this.tokenId = intent.getStringExtra("tokenId");

		if (intent.getStringExtra("password").equals("set")) {
			confirmPassword();
		} else {
			editAccount();
		}
	}

	// パスワードの確認
	private void confirmPassword() {
		setContentView(R.layout.confirm_password);
		final EditText _password = (EditText)this.findViewById(R.id.password);
		
		// 送信ボタン押下時
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String password = _password.getText().toString();
				Validator validator = new Validator();
				validator.validates_presence_of(EditAccountActivity.this, password, getString(R.string.password));
				if (validator.countErrors() > 0) {
					alert(getString(R.string.error), validator.getErrorMessages());
				} else {
					alert("validation", "passed!");
				}
			}
		});
	}

	// ユーザー名、アカウント、秘密の質問の設定
	private void editAccount() {
		setContentView(R.layout.edit_account);
		final EditText _username = (EditText)this.findViewById(R.id.username);
		final EditText _password = (EditText)this.findViewById(R.id.password);
		final EditText _question = (EditText)this.findViewById(R.id.question);
		final EditText _answer   = (EditText)this.findViewById(R.id.answer);

		// 送信ボタン押下時
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String username = _username.getText().toString();
				String password = _password.getText().toString();
				String question = _question.getText().toString();
				String answer   =   _answer.getText().toString();

				Validator validator = new Validator();
				validator.validates_presence_of(EditAccountActivity.this, username, getString(R.string.username));
				validator.validates_presence_of(EditAccountActivity.this, password, getString(R.string.password));
				validator.validates_presence_of(EditAccountActivity.this, question, getString(R.string.question));
				validator.validates_presence_of(EditAccountActivity.this, answer,   getString(R.string.answer));

				if (validator.countErrors() > 0) {
					alert(getString(R.string.error), validator.getErrorMessages());
				} else {
					alert("validation", "passed!");
				}
			}
		});
	}
}
