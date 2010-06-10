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
import android.content.Intent;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;

public class ColoplActivity extends Activity implements LocationListener {
	private boolean signedIn = false;
	private Handler handler;
	private ProgressDialog progressDialog;
	private LocationManager locationManager;
	private ColoplUser user;
	private static final int MENU_ID_CHECKIN = (Menu.FIRST + 1);
	private static final int MENU_ID_BUILD   = (Menu.FIRST + 2);

	// 画面の作成時に実行
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		// 設定情報の取得
		JSONObject settings = null;
		for (int i=1; i<=5; i++) {
			settings = ColoplUtil.getSettings();
			if (settings == null) {
				if (i != 5) { try { Thread.sleep(100); } catch (Exception e) {} }
			} else {
				break;
			}
		}

		// 設定取得失敗
		if (settings == null || !ColoplConfig.setConfig(settings)) {
			setContentView(R.layout.main);
			ColoplUtil.alert(this, getString(R.string.error), getString(R.string.server_connection_error)+" (Code 1-1)");
			return;
		}

		user = new ColoplUser(this);
		if (!user.isSignedIn()) { // 未ログイン
			displayAuthenticationMenu();
		} else {                  // ログイン済
			handler = new Handler();
			ColoplUtil.loadWebView(this, ColoplConfig.url.home);
		}
	}

	// メニューボタン押下時に実行
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		if (signedIn == true) {
			menu.add(Menu.NONE, MENU_ID_CHECKIN, Menu.NONE, R.string.check_in).setIcon(android.R.drawable.ic_menu_myplaces);
			menu.add(Menu.NONE, MENU_ID_BUILD, Menu.NONE, R.string.build).setIcon(android.R.drawable.ic_menu_mapmode);
		}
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
			ColoplUtil.alert(this, getString(R.string.error), getString(R.string.server_connection_error)+" (Code 1-2)");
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
			ColoplUtil.alert(this, getString(R.string.error), getString(R.string.system_error_occurred)+" (Code 1-3)");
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
				ColoplUtil.alert(ColoplActivity.this, "登録結果:", message); // @tmp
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

	// 認証メニューの表示
	private void displayAuthenticationMenu() {
		setContentView(R.layout.authentication_menu);

		// ログインボタン押下時
		this.findViewById(R.id.signIn).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivityForResult(new Intent(ColoplActivity.this, ColoplSignInActivity.class), 1);
			}
		});
		// 新規登録ボタン押下時
		this.findViewById(R.id.signUp).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivityForResult(new Intent(ColoplActivity.this, ColoplSignUpActivity.class), 2);
			}
		});
		// 機種変更ボタン押下時
		this.findViewById(R.id.changeDevice).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				startActivityForResult(new Intent(ColoplActivity.this, ColoplChangeDeviceActivity.class), 3);
			}
		});
		// ログアウトボタン押下時 (for debugging)
		this.findViewById(R.id.signOut).setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				CookieSyncManager.createInstance(ColoplActivity.this);
				CookieSyncManager.getInstance().sync();
				CookieManager.getInstance().removeAllCookie();
				ColoplUtil.alert(ColoplActivity.this, "完了", "ログアウトしました"); // @tmp
			}
		});
	}

	// Intentから戻ってきた際に実行
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
			String url = data.getStringExtra("url");
			if (url != null) {
				ColoplUtil.loadWebView(ColoplActivity.this, url);
			}
		}
	}
}
