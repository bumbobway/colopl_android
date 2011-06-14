package jp.colopl.locationtester2;

import java.util.ArrayList;
import jp.colopl.locationtester2.util.LocationUtil;

import com.koozyt.placeengine.PeLocation;
import com.koozyt.placeengine.PeManager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

public class MainActivity extends Activity 
		implements View.OnClickListener, ColoplPhoneStateListenerCallback {
	
	private static final String TAG = "MainActivity";
	private Button buttonStart;
	private Button buttonStop;
	private ListView listView;
	private boolean isReceiverRegistered = false;
	private LocationArrayAdapter adapter;
	private LocationTester2Application application = (LocationTester2Application) getApplication();
	private ColoplPhoneStateListener phoneStateListener;
	
	String dbFilePath = "/sdcard/com.koozyt.sample/databases/pedb.dat";
	static final String PE_APPK = "testkey";
	PeManager pe;
	Object peLock = new Object();
	
	private BroadcastReceiver receiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			Location location = intent.getParcelableExtra("location");
			Log.d(TAG, "onReceive");
			Log.d(TAG, "location = " + location.toString());
			Log.d(TAG, "now = " + System.currentTimeMillis());
			long threshold = 120000; // ドコモAPI の位置情報の時は API の通信にかかる時間を見越して少し余裕を持たせる
			if ((System.currentTimeMillis() - location.getTime()) > threshold) {
				Log.d(TAG, "onReceive: time is old");
				return;
			}
			if( ! location.hasAccuracy() ){
				Log.d(TAG, "onReceive: no Accuracy");
				return;
			}
			updateLogTextView(location);
		}
	};
	private Location locationToRegister;
	
	
	private void updateLogTextView(final Location location){
		adapter.add(location);
		if( locationToRegister == null ){
			locationToRegister = location;
		}
		else if( ! locationToRegister.hasAccuracy() || location.getAccuracy() < locationToRegister.getAccuracy() ){
			Log.d(TAG, "updateMap: update location");
			locationToRegister = location;
			if( hasEnoughAccuracy() ){
				if( hasEnoughAccuracy() ){
					stopLocationMeasurement();
				}
			}
		}
	}

	private boolean hasEnoughAccuracy(){
		return LocationUtil.hasEnoughAccuracy(locationToRegister);
	}
	
	// isReceiverRegistered を排他制御したいので synchronized
	synchronized private void registerLocationReceiver(){ 
		if( isReceiverRegistered  ){
			return;
		}
		isReceiverRegistered = true;
		IntentFilter filter = new IntentFilter(LocationTester2Application.ACTION_CHANGED_LOCATION);
		Log.d(TAG, "registerLocationReceiver");
		registerReceiver(receiver, filter);
	}
	
	// isReceiverRegistered を排他制御したいので synchronized
	synchronized private void unregisterLocationReceiver(){
		if( ! isReceiverRegistered ){
			return;
		}
		Log.d(TAG, "unregisterLocationReceiver");
		unregisterReceiver(receiver);
		isReceiverRegistered = false;
	}
	
    @Override
    public void onCreate(Bundle savedInstanceState) {
    	
    	application = (LocationTester2Application) getApplication();
    	super.onCreate(savedInstanceState );
        setContentView(R.layout.main);
        buttonStart = (Button)findViewById(R.id.button_start);
		buttonStart.setOnClickListener(this);
        buttonStop = (Button)findViewById(R.id.button_stop);
        buttonStop.setOnClickListener(this);
        
        ArrayList<Location> items = new ArrayList<Location>();
        adapter = new LocationArrayAdapter(this, R.layout.list_item, items);
        adapter.setNotifyOnChange(true);
        listView = (ListView)findViewById(android.R.id.list);
        listView.setAdapter(adapter);
        
		try
		{
			pe = new PeManager(this, PE_APPK);
			pe.setLocalDbPath(dbFilePath);
		} catch (Exception ex) {
			Log.e(TAG, "PeManager() throw exception. " + ex.toString());
			return; /* failed */
		}

		phoneStateListener = new ColoplPhoneStateListener(this);
		phoneStateListener.setCallback(this);
		
    }

	@Override
	public void onResume() {
		synchronized(peLock)
		{
			super.onResume();
			pe.postResume();
		}
	}

	@Override
	public void onPause() {
		synchronized(peLock)
		{
			super.onPause();
			pe.preSleep();
		}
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
    		ArrayList<Location> al = new ArrayList<Location>( application.getLocations() );
    		intent.putParcelableArrayListExtra(LogActivity.EXTRAS_KEY_LOCATIONS, al);
    		startActivityForResult(intent, 0);
			return true;
		}
		return super.onOptionsItemSelected(item);
	}

	
    @Override
	protected void onStop() {
		super.onStop();
		stopLocationMeasurement();
		TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
		telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
	}
    
    @Override
	public void onClick(View v) {
    	if (v.getId() == R.id.button_start) {
			setGetLocationButtonEnable(false);
    		adapter.clear();
    		startLocationMeasurement();
//    		new GetLocationTask("getLocation").execute("");
    		new GetLocationTask("online").execute("");
//    		new GetLocationTask("offline").execute("");
    		TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
    		telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CELL_LOCATION);
    	}
    	else if (v.getId() == R.id.button_stop) {
    		stopLocationMeasurement();
			setGetLocationButtonEnable(true);
			TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
			telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
    	}
	}

	private void startLocationMeasurement() {
		boolean started = application.startLocationMeasurement();
		if (!started) {
			new AlertDialog.Builder(MainActivity.this)
					.setTitle(getString(R.string.location_error_title))
					.setMessage( getString(R.string.cannot_access_location) )
					.setCancelable(false)
					.setPositiveButton(R.string.location_settings,
							new DialogInterface.OnClickListener() {
								@Override
								public void onClick(DialogInterface dialog,
										int whichButton) {
									Intent i = new Intent(
											Settings.ACTION_LOCATION_SOURCE_SETTINGS);
									startActivity(i);
									dialog.dismiss();
								}
							}).show();
		}
		else{
			registerLocationReceiver();
		}
	}
	
	private void stopLocationMeasurement() {
		application.stopLocationMeasurement(true);
		unregisterLocationReceiver();
	}
	
	private void setGetLocationButtonEnable(boolean enabled) {
		buttonStart.setEnabled(enabled);
	}
	
	public class GetLocationTask extends AsyncTask<String, Integer, PeLocation> {

		String method;
		public GetLocationTask(String method) {
			this.method = method;
		}
		
		@Override
		protected void onPreExecute() {
			super.onPreExecute();
		}

		@Override
		protected PeLocation doInBackground(String... params) {
			PeLocation result = null;
			synchronized(peLock)
			{
				if (method=="online")
					result = pe.getPeLocationOnline();
				else if (method=="offline")
					result = pe.getPeLocationOffline();
				else
					result = pe.getPeLocation();
			}
			
			return result;
		}

		@Override
		protected void onPostExecute(final PeLocation result) {
			super.onPostExecute(result);
			String msg = "";
			try {

				msg = "(" + method + ")";

				if (result == null) {
					msg += "No Aps";
				} else if (result.getErr() == 0) {
					msg += result.toString() + ", now:" + System.currentTimeMillis()/1000;
				} else {
					msg += "PE Lib Error (" + result.getErr() + ")";
					if(result.getMsg() != null)
					{
						msg += " Msg:" + result.getMsg();
					}
				}
				Log.d(TAG, msg);
				
				if( result.getErr() == 0 ){
					Location location = new Location(LocationTester2Application.PROVIDER_PE);
					location.setLatitude( result.getLatitude() );
					location.setLongitude( result.getLongitude() );
					 // result.getRange() が 2m のような値を返すので range はそのまま使わない
					int range = result.getRange();
					if( range <= 100 ){
						range = 100;
					}
					location.setAccuracy( range );
					location.setTime( result.getTimestamp() * 1000 ); // sec -> msec
					application.onLocationChanged(location);
				}
				else{
					Log.d(TAG, "result.getErr() = " + result.getErr() );
				}

			} catch (Exception e) {
				Log.e(TAG, e.getMessage());
			}
		}
	}

	@Override
	public void onCellLocationChanged(Location location) {
		application.onLocationChanged(location);
		TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
		telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
	}

	@Override
	public void onOtherThanCdmaCellLocationGiven(ColoplPhoneStateListener coloplPhoneStateListener) {
		TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
		telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
	}

	
}
