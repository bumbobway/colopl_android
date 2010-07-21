package jp.colopl;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;

/**
 * コロプラ認証Activity （認証済みでない場合のみ実行）
 */
public class AuthActivity extends ColoplActivity {
	@Override
    public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.authentication);

		// ログインボタン押下時
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				Intent intent = new Intent(AuthActivity.this, SignInActivity.class);
				startActivityForResult(intent, Config.ACTIVITY_ID_SIGN_IN);
			}
		});
		// 新規登録ボタン押下時
		this.findViewById(R.id.signUp).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (AuthActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
					Intent intent = new Intent(AuthActivity.this, SignUpActivity.class);
					startActivityForResult(intent, Config.ACTIVITY_ID_SIGN_UP);
				}
			}
		});
		// 機種変更ボタン押下時
		this.findViewById(R.id.changeDevice).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (AuthActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
					Intent intent = new Intent(AuthActivity.this, ChangeDeviceActivity.class);
					startActivityForResult(intent, Config.ACTIVITY_ID_CHANGE_DEVICE);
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
