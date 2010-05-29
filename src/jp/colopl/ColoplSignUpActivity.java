package jp.colopl;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class ColoplSignUpActivity extends Activity {

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		TextView display = new TextView(this);
		display.setText("新規登録");
		setContentView(display);
	}
}
