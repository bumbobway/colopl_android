package jp.colopl;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;

/**
 * コロプラ認証Activity （認証済みでない場合のみ実行）
 */
public class AuthActivity extends Activity {

	@Override
    public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		User.getInstance().signOut(this);

		requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
		setContentView(R.layout.authentication);
		getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE, R.layout.title);

		// ログインボタン押下時
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivity(new Intent(AuthActivity.this, SignInActivity.class));
			}
		});
		// 新規登録ボタン押下時
		this.findViewById(R.id.signUp).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivity(new Intent(AuthActivity.this, SignUpActivity.class));
			}
		});
		// 機種変更ボタン押下時
		this.findViewById(R.id.changeDevice).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivity(new Intent(AuthActivity.this, ChangeDeviceActivity.class));
			}
		});
	}
}
