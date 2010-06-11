package jp.colopl;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;

/**
 * コロプラ認証Activity （認証済みでない場合のみ実行）
 */
public class ColoplAuthActivity extends Activity {

	@Override
    public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.authentication);
		ColoplUser.getInstance().signOut(this);

		// ログインボタン押下時
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivity(new Intent(ColoplAuthActivity.this, ColoplSignInActivity.class));
			}
		});
		// 新規登録ボタン押下時
		this.findViewById(R.id.signUp).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivity(new Intent(ColoplAuthActivity.this, ColoplSignUpActivity.class));
			}
		});
		// 機種変更ボタン押下時
		this.findViewById(R.id.changeDevice).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivity(new Intent(ColoplAuthActivity.this, ColoplChangeDeviceActivity.class));
			}
		});
	}
}
