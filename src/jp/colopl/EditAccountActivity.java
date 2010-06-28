package jp.colopl;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;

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

		// 送信ボタン押下時
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				// TODO: 実装
			}
		});
	}

	// ユーザー名、アカウント、秘密の質問の設定
	private void editAccount() {
		setContentView(R.layout.edit_account);

		// 送信ボタン押下時
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				// TODO: 実装
			}
		});
	}
}
