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
				startActivity(new Intent(AuthActivity.this, SignInActivity.class));
			}
		});
		// 新規登録ボタン押下時
		this.findViewById(R.id.signUp).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (AuthActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
					startActivity(new Intent(AuthActivity.this, SignUpActivity.class));
				}
			}
		});
		// 機種変更ボタン押下時
		this.findViewById(R.id.changeDevice).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				if (AuthActivity.this.isEmulator()) {
					toast(getString(R.string.emulator_is_not_allowed));
				} else {
					startActivity(new Intent(AuthActivity.this, ChangeDeviceActivity.class));
				}
			}
		});
	}

	@Override
	public void onResume() {
		// 戻って来た場合
		if (User.getInstance().isSignedIn()) {
			// 既にログイン済みの場合はActivity終了
			finish();
		}

		super.onResume();
	}
}
