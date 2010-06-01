package jp.colopl;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;

public class ColoplSignInActivity extends Activity {

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.sign_in);

		// ログインボタン押下時
		final EditText userName = (EditText)this.findViewById(R.id.user_name);
		final EditText password = (EditText)this.findViewById(R.id.password);
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				ColoplUtil.alert(ColoplSignInActivity.this, "user name:", userName.getText().toString());
				ColoplUtil.alert(ColoplSignInActivity.this, "password:",  password.getText().toString());
			}
		});

		// キャンセルボタン押下時
		this.findViewById(R.id.cancel).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				finish();
			}
		});
	}
}
