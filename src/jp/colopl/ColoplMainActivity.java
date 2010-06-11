package jp.colopl;

import java.util.ArrayList;
import java.util.List;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;

/**
 * webViewでコロプラを表示するメインActivity
 */
public class ColoplMainActivity extends Activity implements LocationListener {
	private Handler handler;
	private ProgressDialog progressDialog;
	private LocationManager locationManager;
	private static final int MENU_ID_CHECKIN = (Menu.FIRST + 1);
	private static final int MENU_ID_BUILD   = (Menu.FIRST + 2);
	private static final int MENU_ID_SIGNOUT = (Menu.FIRST + 3);

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        Intent intent = getIntent();
		ColoplUtil.loadWebView(this, intent.getStringExtra("url"));
	}

	// メニューボタン押下時に実行
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		menu.add(Menu.NONE, MENU_ID_CHECKIN, Menu.NONE, R.string.check_in).setIcon(android.R.drawable.ic_menu_myplaces);
		menu.add(Menu.NONE, MENU_ID_BUILD,   Menu.NONE, R.string.build   ).setIcon(android.R.drawable.ic_menu_mapmode);
		menu.add(Menu.NONE, MENU_ID_SIGNOUT, Menu.NONE, R.string.sign_out).setIcon(android.R.drawable.ic_menu_revert);
		return super.onCreateOptionsMenu(menu); 
	}

	//メニューアイテム押下時に実行
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case MENU_ID_CHECKIN:
				requestLocationUpdates(null);
				return true;

			case MENU_ID_BUILD:
				ColoplUtil.alert(this, "施設を建造", "実装中です"); // @tmp
				return true;

			case MENU_ID_SIGNOUT:
				ColoplUser user = ColoplUser.getInstance();
				user.signOut(ColoplMainActivity.this);
				startActivity(new Intent(ColoplMainActivity.this, ColoplAuthActivity.class));
				finish();
				return true;
		}
		return super.onOptionsItemSelected(item);
	}

	// 現在位置を取得
	private void requestLocationUpdates(String locationProvider) {
		locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

		// 利用する位置情報タイプが指定されていない場合、精度の高い方を優先的に利用
		if (locationProvider == null) {
			Criteria criteria = new Criteria();
			criteria.setAccuracy(Criteria.ACCURACY_FINE);
			locationProvider = locationManager.getBestProvider(criteria, true);
		}

		// GPSもWIFIも利用できない場合
		if (locationProvider == null) {
			ColoplUtil.alert(this, getString(R.string.error), getString(R.string.cannot_access_location));

		// 位置情報取得リクエスト
		} else {
			progressDialog = new ProgressDialog(this);
			progressDialog.setIndeterminate(true);
			int msg = locationProvider.equalsIgnoreCase("gps") ? R.string.checking_in_with_gps : R.string.checking_in_with_wifi;
			progressDialog.setMessage(getString(msg));
			if (locationProvider.equalsIgnoreCase("gps") && locationManager.isProviderEnabled("network")) {
				progressDialog.setButton(getString(R.string.use_wifi), new DialogInterface.OnClickListener(){
					public void onClick(DialogInterface dialog, int whichButton) {
						removeLocationUpdates();
						requestLocationUpdates("network");
					}
				});
			}
			progressDialog.setButton2(getString(R.string.cancel), new DialogInterface.OnClickListener(){
				public void onClick(DialogInterface dialog, int whichButton) {
					removeLocationUpdates();
				}
			});
			progressDialog.show();
			locationManager.requestLocationUpdates(locationProvider, 10000, 0, this);
		}
	}

	// 現在位置取得時に実行
	public void onLocationChanged(Location location) {
		// 3km以上の精度は有効とみなさない
		float accuracy = location.getAccuracy();
		if (accuracy > 3000) return;

		// 位置登録の為のワンタイム・トークン取得
		ColoplToken token = new ColoplToken(ColoplConfig.url.checkInToken);
		if (token.getToken() == null) { // 取得失敗
			ColoplUtil.alert(this, getString(R.string.error), getString(R.string.server_connection_error)+" (Code 1-1)");
			removeLocationUpdates();
			return;
		}

		// 位置登録の為のJSON文字列生成
		String json =
			"{\"latitude\":\""+String.valueOf(location.getLatitude())+"\", "+
			 "\"longitude\":\""+String.valueOf(location.getLongitude())+"\", "+
			 "\"accuracy\":\""+String.valueOf(accuracy)+"\", "+
			 "\"token\":\""+token.getToken()+"\"}";

		// JSON文字列をAESで暗号化
		String encryptedJson = null;
		try {
			encryptedJson = ColoplCrypto.getHexString(ColoplCrypto.encryptAes(json));
		} catch(Exception e) {
			ColoplUtil.alert(this, getString(R.string.error), getString(R.string.system_error_occurred)+" (Code 1-2)");
			removeLocationUpdates();
			return;
		}

		// サーバーに位置データをPOSTして結果を取得
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("location", encryptedJson));
		Boolean succeed = ColoplUtil.getResult(ColoplUtil.httpPost(ColoplConfig.url.checkIn, postData));

		// 登録結果の表示
		final String message = (succeed ? "成功" : "失敗"); // @tmp
		handler.post(new Runnable() {
			public void run() {
				ColoplUtil.alert(ColoplMainActivity.this, "登録結果:", message); // @tmp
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
