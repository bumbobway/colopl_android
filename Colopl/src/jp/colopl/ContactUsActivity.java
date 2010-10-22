package jp.colopl;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;

public class ContactUsActivity extends Activity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.contact_us);
		findViewById(R.id.mailTo).setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				Uri uri = Uri.parse("mailto:change@colopl.jp");
				Intent intent = new Intent(Intent.ACTION_SENDTO, uri);
				//intent.setType("text/plain");
				intent.putExtra(Intent.EXTRA_SUBJECT, "【Android】パスワード問い合わせ");
				intent.putExtra(Intent.EXTRA_TEXT, "コロニー番号：\n秘密の質問の答え：\n");
				intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				startActivity(intent);
			}
		});
	}

}
