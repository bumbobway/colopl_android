package jp.colopl;

import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;

/**
 * ログインActivity
 */
public class ColoplSignInActivity extends Activity {

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.sign_in);

		// ログインボタン押下時
		final EditText username = (EditText)this.findViewById(R.id.user_name);
		final EditText password = (EditText)this.findViewById(R.id.password);
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				// ワンタイム・トークンの取得
				ColoplToken token = new ColoplToken(ColoplSignInActivity.this, ColoplConfig.url.signInToken);
				if (token.getId() == null || token.getEncryptedToken() == null) { // 取得失敗
					ColoplUtil.alert(ColoplSignInActivity.this, getString(R.string.error), getString(R.string.server_connection_error)+" (Code 3-1)");
					return;
				}

				// ログイン情報をpost
				List<NameValuePair> postData = new ArrayList<NameValuePair>(2);
				postData.add(new BasicNameValuePair("username", username.getText().toString()));
				postData.add(new BasicNameValuePair("password", password.getText().toString()));
				postData.add(new BasicNameValuePair("token",    token.getEncryptedToken()));
				String contents = ColoplUtil.httpPost(ColoplConfig.url.signIn, postData);
				Boolean result = ColoplUtil.getResult(contents);
				ColoplUtil.alert(ColoplSignInActivity.this, "コンテンツ", contents); // @tmp
				ColoplUtil.alert(ColoplSignInActivity.this, "結果", ((result == true) ? "ok" : "no")); // @tmp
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
