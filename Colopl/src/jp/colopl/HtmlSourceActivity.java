package jp.colopl;

import jp.colopl.util.Crypto;
import jp.colopl.util.HTTP;
import android.os.Bundle;
import android.widget.TextView;

public class HtmlSourceActivity extends ColoplActivity implements Runnable {

	private TextView sourceView;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.html_source);
		sourceView = (TextView)findViewById(R.id.source_view);
		showProgressDialog("ソースコード取得中...");
		new Thread(this).start();
	}

	@Override
	public void run() {
		String url = getIntent().getExtras().getString("url");
		long currentTime = System.currentTimeMillis();
		String value = "";
		try {
			value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
		} catch (Exception e) {
			e.printStackTrace();
		}
		String cookie = getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken() + "; "
				+ getConfig().getSession().getName() + "=" + getConfig().getSession().getSid() + "; "
				+ "_dyhsiuj=" + value + "; "
				+ "_yomr" + String.valueOf(currentTime);
		final String source = HTTP.get(url, cookie);
		handler.post(new Runnable() {
			@Override
			public void run() {
				sourceView.setText(source);
				dismissProgressDialog();
			}
		});
	}
}
