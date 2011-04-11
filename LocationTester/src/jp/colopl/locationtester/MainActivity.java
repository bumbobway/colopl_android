package jp.colopl.locationtester;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import jp.colopl.locationtester.util.HTTP;
import jp.colopl.locationtester.util.LocationUtil;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.preference.PreferenceManager;
import android.provider.Settings.Secure;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity 
		implements View.OnClickListener, LocationListener {
	private LocationManager locationManager;
	private List<Location> locations = new ArrayList<Location>();
	private List<Location> locationsToSend = new ArrayList<Location>();
	private Timer timer;
	private int mesurementCount;
	private Handler handler = new Handler();
	private RadioGroup radioLocationType;
	private RadioGroup radioDataType;
	private Button buttonStart;
	private Button buttonSendData;
	private TextView textMessage;
	private Date startMesurementDate;
	private WakeLock wakelock;
	private int mesurementId;
	private int sentCount;
	private boolean sentData = true;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        buttonStart = (Button)findViewById(R.id.button_start);
		buttonStart.setOnClickListener(this);
		buttonSendData = (Button)findViewById(R.id.button_send_data);
		buttonSendData.setOnClickListener(this);
		buttonSendData.setEnabled(false);
		radioLocationType = (RadioGroup)findViewById(R.id.location_type);
		radioDataType = (RadioGroup)findViewById(R.id.data_type);
		textMessage = (TextView)findViewById(R.id.text_message);
		locationManager = (LocationManager)getSystemService(Context.LOCATION_SERVICE);
    }

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		
		menu.add(Menu.NONE, Menu.FIRST, Menu.NONE, "位置情報の設定").setIcon(R.drawable.settings);
		menu.add(Menu.NONE, Menu.FIRST + 1, Menu.NONE, "地図で確認する").setIcon(R.drawable.map);
		
		return super.onCreateOptionsMenu(menu); 
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
		case Menu.FIRST:
			startActivityForResult(new Intent(
					android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS),
					0);
			return true;
		case Menu.FIRST + 1:
			Intent intent = new Intent(this, LogActivity.class);
    		ArrayList<Location> al = new ArrayList<Location>(locationsToSend);
    		intent.putParcelableArrayListExtra(LogActivity.EXTRAS_KEY_LOCATIONS, al);
    		startActivityForResult(intent, 0);
			return true;
		}
		return super.onOptionsItemSelected(item);
	}
	
    @Override
	protected void onStop() {
		super.onStop();
		stopLocationMesurement();
		stopMesurement();
		if (wakelock != null && wakelock.isHeld()) {
			wakelock.release();
		}
	}
    
    @Override
	public void onClick(View v) {
    	if (v.getId() == R.id.button_start) {
    		if (!validate()) return;
    		if (!sentData) {
    			new AlertDialog.Builder(MainActivity.this)
		   		.setTitle("確認")
		   		.setMessage("前回の測定データがサーバに送信されていません。新しく測定すると前回の測定データはなくなります。\nよろしいですか？")
		   		.setCancelable(true)
		   		.setPositiveButton("新しく測定する", new DialogInterface.OnClickListener() {
		   			@Override
		   			public void onClick(DialogInterface dialog, int whichButton){
		   				startMesurement();
		   	        	startLocationMesurement();
		   			}
		   		})
		   		.setNegativeButton("キャンセル", new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						dialog.dismiss();
					}
		   		}).show();
    		} else {
    			startMesurement();
            	startLocationMesurement();
    		}
    	} else {
    		showConfirmBeforeSendingDialog();
    	}
	}
    
    private void startTimer() {
		timer = new Timer();
		timer.schedule(new TimerTask() {
				@Override
				public void run() {
					if (locations.size() > 0) {
						handler.post(new Runnable() {
							@Override
							public void run() {
								recordLocation();
							}
						});
					}
				}
			}, 3000, 3000);
	}
    
	@Override
	public void onLocationChanged(Location location) {
		if (radioDataType.getCheckedRadioButtonId() == R.id.data_type_app) {
			if ((System.currentTimeMillis() - location.getTime()) > 5000) return;
		}
		locations.add(location);
		if (radioDataType.getCheckedRadioButtonId() == R.id.data_type_continue) {
			recordLocation();
		}
	}

	@Override
	public void onProviderDisabled(String provider) {}

	@Override
	public void onProviderEnabled(String provider) {}

	@Override
	public void onStatusChanged(final String provider, int status, Bundle extras) {
		final String message;
		if (status == 0) {
			message = "使用できなく";
		} else if (status == 1) {
			message = "一時的に使用できなく";
		} else {
			message = "使用できるように";
		}
		handler.post(new Runnable() {
			@Override
			public void run() {
				Toast.makeText(getApplicationContext(), provider + "が" + message + "なりました", Toast.LENGTH_LONG).show();
			}
		});
	}

	private boolean validate() {
		if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
				&& !locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
			AlertDialog alert = new AlertDialog.Builder(MainActivity.this)
			   .setTitle("エラー")
			   .setMessage("位置情報を取得できません。")
			   .setCancelable(true)
			   .setPositiveButton("OK", 
					   new DialogInterface.OnClickListener() {
				   @Override
				   public void onClick(DialogInterface dialog, int whichButton){
					   dialog.dismiss();
				   }
			   }).create();
		   alert.show();
		   return false;
		}
		if (radioLocationType.getCheckedRadioButtonId() == -1) {
			AlertDialog alert = new AlertDialog.Builder(MainActivity.this)
			   .setTitle("エラー")
			   .setMessage("測定場所を選択してください。")
			   .setCancelable(true)
			   .setPositiveButton("OK", 
					   new DialogInterface.OnClickListener() {
				   @Override
				   public void onClick(DialogInterface dialog, int whichButton){
					   dialog.dismiss();
				   }
			   }).create();
		   alert.show();
		   return false;
		}
		if (radioDataType.getCheckedRadioButtonId() == -1) {
			AlertDialog alert = new AlertDialog.Builder(MainActivity.this)
			   .setTitle("エラー")
			   .setMessage("測定方法を選択してください。")
			   .setCancelable(true)
			   .setPositiveButton("OK", 
					   new DialogInterface.OnClickListener() {
				   @Override
				   public void onClick(DialogInterface dialog, int whichButton){
					   dialog.dismiss();
				   }
			   }).create();
		   alert.show();
		   return false;
		}
		return true;
	}
	
	private void startLocationMesurement() {
		startMesurementDate = new Date(System.currentTimeMillis());
		List<String> providers = locationManager.getProviders(true);
		for (String provider : providers) {
			locationManager.requestLocationUpdates(provider, 0, 0, this);
		}
		if (radioDataType.getCheckedRadioButtonId() == R.id.data_type_app) {
			startTimer();
		}
	}
	
	private void stopLocationMesurement() {
		if (radioDataType.getCheckedRadioButtonId() == R.id.data_type_app) {
			if (timer != null) timer.cancel();
		}
		if (locationManager != null) locationManager.removeUpdates(this);
	}
	
	private void startMesurement() {
		locationsToSend.clear();
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
    	mesurementId =  prefs.getInt("mesurementId", 0);
    	mesurementId = mesurementId + 1;
    	prefs.edit().putInt("mesurementId", mesurementId).commit();
		PowerManager pm = (PowerManager)getSystemService(Context.POWER_SERVICE);
		wakelock = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, this.getClass().getName());
		wakelock.acquire();
		locationsToSend.clear();
		mesurementCount = 0;
		sentData = false;
		buttonStart.setEnabled(false);
		buttonSendData.setEnabled(false);
		for (int i = 0; i < radioLocationType.getChildCount(); i++) {
			radioLocationType.getChildAt(i).setEnabled(false);
		}
		for (int i = 0; i < radioDataType.getChildCount(); i++) {
			radioDataType.getChildAt(i).setEnabled(false);
		}
		Toast.makeText(getApplicationContext(), "位置情報の計測を開始します。", Toast.LENGTH_LONG).show();
		textMessage.setText("計測ID:" + getAndroidId() + "_" + mesurementId + " 位置情報計測中...\n(0/10)");
	}
	
	private void stopMesurement() {
		textMessage.setText("計測ID:" + getAndroidId() + "_" + mesurementId + " 計測終了");
		buttonStart.setEnabled(true);
		buttonSendData.setEnabled(true);
		for (int i = 0; i < radioLocationType.getChildCount(); i++) {
			radioLocationType.getChildAt(i).setEnabled(true);
		}
		for (int i = 0; i < radioDataType.getChildCount(); i++) {
			radioDataType.getChildAt(i).setEnabled(true);
		}
	}
	
	private void recordLocation() {
		Location location = LocationUtil.getMostAccurateLocation(locations);
		locationsToSend.add(location);
		mesurementCount++;
		textMessage.setText("計測ID:" + getAndroidId() + "_" + mesurementId + " 位置情報計測中...\n(" + mesurementCount + "/10)");
		if (mesurementCount == 10) {
			Toast.makeText(getApplicationContext(), "計測が終了しました。", Toast.LENGTH_LONG).show();
			stopLocationMesurement();
			stopMesurement();
			if (wakelock != null && wakelock.isHeld()) {
				wakelock.release();
			}
		} else {
			if (radioDataType.getCheckedRadioButtonId() == R.id.data_type_app) {
				// 位置情報再取得
				stopLocationMesurement();
				startLocationMesurement();
			}
		}
	}
	
	private void sendLocations(final String memo) {
		buttonSendData.setEnabled(false);
		final int count = locationsToSend.size();
		sentCount = 0;
		
		final ProgressDialog progressDialog = new ProgressDialog(this);
		progressDialog.setIndeterminate(true);
		progressDialog.setMessage("測定データ送信中... (0/" + count + ")");
		progressDialog.setCancelable(false);
		progressDialog.show();

		new Thread(new Runnable() {
			@Override
			public void run() {
				
				for( Location location: locationsToSend ){
					List<NameValuePair> postData = new ArrayList<NameValuePair>();
					String provider = location.getProvider();
					postData.add(new BasicNameValuePair("startDateTime", startMesurementDate.toLocaleString()));
					postData.add(new BasicNameValuePair("endDateTime", new Date(System.currentTimeMillis()).toLocaleString()));
					postData.add(new BasicNameValuePair("provider", provider));
					postData.add(new BasicNameValuePair("latitude", "" + location.getLatitude()));
					postData.add(new BasicNameValuePair("longitude", "" + location.getLongitude()));
					postData.add(new BasicNameValuePair("accuracy", "" + location.getAccuracy()));
					postData.add(new BasicNameValuePair("locationDateTime", new Date(location.getTime()).toLocaleString()));
					postData.add(new BasicNameValuePair("memo", memo));
					SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(MainActivity.this);
					int mesurementId =  prefs.getInt("mesurementId", 0);
					postData.add(new BasicNameValuePair("androidId", getAndroidId() + "_" + mesurementId));
					postData.add(new BasicNameValuePair("enabledProvider",
						"GPS:" + locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) + " NETWORK:" + locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)));
					String dataType = "0";
					if (radioDataType.getCheckedRadioButtonId() == R.id.data_type_continue) {
						dataType = "1";
					}
					postData.add(new BasicNameValuePair("dataType", dataType));
					String locationType = "0";
					if (radioLocationType.getCheckedRadioButtonId() == R.id.location_type_outdoor) {
						locationType = "1";
					} else if (radioLocationType.getCheckedRadioButtonId() == R.id.location_type_transportation) {
						locationType = "2";
					}
					postData.add(new BasicNameValuePair("locationType", locationType));
					postData.add(new BasicNameValuePair("deviceName", Build.MODEL));
					postData.add(new BasicNameValuePair("carrier", Build.BRAND));
					postData.add(new BasicNameValuePair("androidVer", Build.VERSION.RELEASE));
					String response = HTTP.post("http://crisis.colopl.jp/gps/locate/", postData);
					if (response != null) {
						Log.d("送信結果", response);
					}
					handler.post(new Runnable(){
						@Override
						public void run(){
							progressDialog.setMessage("測定データ送信中... (" + ++sentCount +"/" + count + ")");
						}
					});
				}

				handler.post(new Runnable(){
					@Override
					public void run(){
						progressDialog.dismiss();
						AlertDialog alert = new AlertDialog.Builder(MainActivity.this)
							   .setTitle("位置情報テスター")
							   .setMessage("測定データの送信が完了しました。")
							   .setCancelable(true)
							   .setPositiveButton("OK", null)
							   .create();
						alert.show();
					}
				});
				
				sentData = true;
			}
		}).start();
		
	}
	
	private void showConfirmBeforeSendingDialog(){
		//コンテキストからインフレータを取得
		LayoutInflater inflater = LayoutInflater.from(this);

		//レイアウトXMLからビュー(レイアウト)をインフレート
		final View confirmDialogView = inflater.inflate(R.layout.confirm_dialog, null);
		(new AlertDialog.Builder(this).setView(confirmDialogView)
				 .setTitle("位置情報テスター")
				 .setMessage("測定が完了しました。メモ(ex.電車で移動中)を記入して送信してください")
				 .setPositiveButton("送信する", new DialogInterface.OnClickListener(){
					@Override
					public void onClick(DialogInterface dialog, int which) {
						 String memo = ((EditText) confirmDialogView.findViewById(R.id.record_memo_text)).getText().toString();
						 sendLocations(memo);
					}
				 }).setNeutralButton("送信しない", null)
				 ).show();
	}
	
	private String getAndroidId() {
		return Secure.getString(getContentResolver(), Secure.ANDROID_ID);
	}
}
