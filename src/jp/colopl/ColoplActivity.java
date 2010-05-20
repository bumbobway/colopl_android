package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONObject;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.webkit.WebView;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.app.AlertDialog; // @debug

public class ColoplActivity extends Activity implements LocationListener {
	private Handler handler;
	private ProgressDialog progressDialog;
	private LocationManager locationManager;
	private static final int MENU_ID_CHECKIN = (Menu.FIRST + 1);
	private static final int MENU_ID_BUILD	 = (Menu.FIRST + 2);

	// 画面の作成時
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.main);
		handler = new Handler();

		WebView webView = (WebView)findViewById(R.id.webview);
		webView.setWebViewClient(new android.webkit.WebViewClient());
		webView.getSettings().setJavaScriptEnabled(true);
		webView.loadUrl(ColoplConfig.url.home);
	}

	// メニューボタン押下時
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		menu.add(Menu.NONE, MENU_ID_CHECKIN, Menu.NONE, "位置登録").setIcon(android.R.drawable.ic_menu_myplaces);
		menu.add(Menu.NONE, MENU_ID_BUILD, Menu.NONE, "建設").setIcon(android.R.drawable.ic_menu_mapmode);
		return super.onCreateOptionsMenu(menu); 
	}

	//メニューアイテム押下時
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case MENU_ID_CHECKIN:
				requestLocationUpdates(null);
				return true;

			case MENU_ID_BUILD:
				new AlertDialog.Builder(this)
					.setTitle("施設を建造")
					.setMessage("実装中です")
					.setCancelable(true)
					.setNeutralButton(android.R.string.ok,
					  new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int whichButton){}
				}).show(); 
				return true;
		}
		return super.onOptionsItemSelected(item);
	}

	// 現在位置の取得
	private void requestLocationUpdates(String locationProvider) {
		locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
		if (locationProvider == null) {
			Criteria criteria = new Criteria();
			criteria.setAccuracy(Criteria.ACCURACY_FINE);
			locationProvider = locationManager.getBestProvider(criteria, true);
		}
		if (locationProvider == null) {
			new AlertDialog.Builder(this)
				.setTitle("位置登録エラー")
				.setMessage("位置情報が取得できません。携帯電話の設定画面から位置情報通知機能を有効にして下さい。")
				.setCancelable(true)
				.setNeutralButton(android.R.string.ok,
				  new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton){}
			}).show();
		} else {
			progressDialog = new ProgressDialog(this);
			progressDialog.setIndeterminate(true);
			progressDialog.setMessage(locationProvider.toUpperCase()+"位置情報取得中");
			if (locationProvider.equalsIgnoreCase("gps") && locationManager.isProviderEnabled("network")) {
				progressDialog.setButton("WIFIを利用", new DialogInterface.OnClickListener(){
					public void onClick(DialogInterface dialog, int whichButton) {
						removeLocationUpdates();
						requestLocationUpdates("network");
					}
				});
			}
			progressDialog.setButton2("中止", new DialogInterface.OnClickListener(){
				public void onClick(DialogInterface dialog, int whichButton) {
					removeLocationUpdates();
				}
			});

			progressDialog.show();
			locationManager.requestLocationUpdates(locationProvider, 10000, 0, this);
		}
	}

	// 現在位置が取得できた場合
	public void onLocationChanged(Location location) {
		// 3km以上の精度は有効とみなさない
		float accuracy = location.getAccuracy();
		if (accuracy > 3000) return;

		// 位置登録の為のone time token取得
		String token = null;
		for (int i=0; i<3; i++) {
			token = ColoplUtil.getToken();
			if (token != null) break;
		}
		if (token == null) {
			new AlertDialog.Builder(this)
				.setTitle("位置登録エラー")
				.setMessage("システムエラーが発生しました")
				.setCancelable(true)
				.setNeutralButton(android.R.string.ok,
				  new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int whichButton){}
			}).show();
			return;
		}

		// 位置登録の為のJSON文字列生成
		String json =
			"{\"latitude\":\""+String.valueOf(Math.round(location.getLatitude()*3600))+"\" "+
			 "\"longitude\":\""+String.valueOf(Math.round(location.getLongitude()*3600))+"\" "+
			 "\"accuracy\":\""+String.valueOf(accuracy)+"\" "+
			 "\"token\":\""+token+"\"}";

		// JSON文字列をAESで暗号化
		char[] encoded = null;
		try {
			byte[] encryptedJson = ColoplUtil.encryptAes(json);
			encoded = Base64Coder.encode(encryptedJson); 
		} catch(Exception e) {
			Log.d("--- encryptAes Exception ---", "here", e);
		}
		final char[] encodedJson = encoded;

		// サーバーに位置データをPOSTして結果を取得
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("location", json));
		String result = ColoplUtil.httpPost(ColoplConfig.url.checkIn, postData);
		Boolean stat = false;
		if (result != null) {
			try {
				JSONObject jsonObject = new JSONObject(result);
				if (jsonObject != null && jsonObject.getString("result").equals("ok")) {
					stat = true;
				}
			} catch(Exception e) {
			}
		}
		final String body = stat ? "ok" : "no";

		// 取得結果の表示
    	handler.post(new Runnable() {
    		public void run() {
    			new AlertDialog.Builder(ColoplActivity.this)
    				.setTitle("結果")
    				.setMessage(String.valueOf(encodedJson))
    				.setCancelable(true)
    				.setNeutralButton(android.R.string.ok,
    				  new DialogInterface.OnClickListener() {
    					public void onClick(DialogInterface dialog, int whichButton){}
    			}).show();
    		}
    	});

		// 位置情報のアップデートを中止
		removeLocationUpdates();
	}

	// LocationListenerの実装に必要なメソッド
	public void onProviderDisabled(String provider) {}
	public void onProviderEnabled(String provider) {}
	public void onStatusChanged(String provider, int status, Bundle extras) {}

	// Location listeningを中止
	private void removeLocationUpdates() {
		if (locationManager != null) {
			locationManager.removeUpdates(this);
		}
		if (progressDialog != null && progressDialog.isShowing()) {
			progressDialog.dismiss();
		}
	}
}
