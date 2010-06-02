package jp.colopl;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;

/**
 * 機種変更Activity
 */
public class ColoplChangeDeviceActivity extends Activity {

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.change_device);

		// 送信ボタン押下時
		final EditText input = (EditText)this.findViewById(R.id.url);
		this.findViewById(R.id.submit).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				String url = input.getText().toString();
				if (url.startsWith(ColoplConfig.url.changeDevice)) {
					ColoplUtil.loadWebView(ColoplChangeDeviceActivity.this, url);
				} else {
					ColoplUtil.alert(ColoplChangeDeviceActivity.this, getString(R.string.error), getString(R.string.invalid_url));
				}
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
