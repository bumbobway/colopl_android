package jp.colopl;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONException;
import org.json.JSONObject;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;

/**
 * 機種変更Activity
 */
public class ChangeDeviceActivity extends ColoplActivity {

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
				if (!url.startsWith(Config.url.changeDevice)) {
					alert(getString(R.string.error), getString(R.string.invalid_change_device_url));
				} else {
					String ticket = getParameter(url, "t");
					String pid    = getParameter(url, "p");
					if (ticket == null || pid == null) {
						alert(getString(R.string.error), getString(R.string.invalid_change_device_url));
					} else {
						List<NameValuePair> postData = new ArrayList<NameValuePair>(2);
						postData.add(new BasicNameValuePair("ticket", ticket));
						postData.add(new BasicNameValuePair("id",     pid));

						try {
							JSONObject obj = new JSONObject(HTTP.post(url, postData));
							if (obj == null) {
								alert(getString(R.string.error), getString(R.string.server_connection_error));
							} else if (!obj.getString("ticket").equals("valid")) {
								alert(getString(R.string.error), getString(R.string.invalid_change_device_url));
							} else {
								Intent intent = new Intent(ChangeDeviceActivity.this, EditAccountActivity.class);
								intent.putExtra("token",    obj.getString("token"));
								intent.putExtra("tokenId",  obj.getString("id"));
								intent.putExtra("password", obj.getString("password"));
								startActivity(intent);
							}
						} catch(JSONException e) {
							alert(getString(R.string.error), getString(R.string.server_connection_error));
						}
					}
				}
			}
		});
	}
	
	/**
	 * 引数のURLからnameに該当するパラメーターの値を返す
	 *   
	 * @param url URL
	 * @param name パラメーター名
	 * @return パラメーターの値
	 */
	private static String getParameter(String url, String name) {
		try {
			String query = new URL(url).getQuery();
			for (String param : query.split("&")) {
				if (param.startsWith(name+"=")) {
					return param.substring(name.length()+1); 
				}
			}
		} catch (Exception e) {
		}
		return null;
	}
}
