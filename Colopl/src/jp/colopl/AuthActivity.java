package jp.colopl;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;

/**
 * コロプラ認証Activity （認証済みでない場合のみ実行）
 */
public class AuthActivity extends ColoplActivity {

	// 画面作成時
	@Override
    public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.authentication);
		User.getInstance().signOut(); // 念の為、不要なユーザー情報を全てクリア

		// ログインボタン押下時
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivityForResult(new Intent(AuthActivity.this, SignInActivity.class), 0);
			}
		});
		// 新規登録ボタン押下時
		this.findViewById(R.id.signUp).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (AuthActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
					startActivityForResult(new Intent(AuthActivity.this, SignUpActivity.class), 0);
				}
			}
		});
		// 機種変更ボタン押下時
		this.findViewById(R.id.changeDevice).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (AuthActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
					startActivityForResult(new Intent(AuthActivity.this, ChangeDeviceActivity.class), 0);
				}
			}
		});
	}

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
			finish();
		}
	}
}
