package jp.colopl;

import jp.colopl.api.docomo.DoCoMoAPI;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.text.Html;
import android.view.KeyEvent;

public class ColoplPreferenceActivity extends PreferenceActivity {

	public static final String EXTRA_CHANGED_NOTIFICATION = "changedNotification";
	
	static private final String KEY_LOCATION_SERVICE = "location_service";
	static private final String KEY_DOCOMO_SPMODE = "prefs_docomospmode";
	static private final String KEY_DOCOMO_SPMODE_CATEGORY = "prefs_docomospmode_category";
	static private final String KEY_NOTIFICATION = "pref_notification";
	
	private Preference locationServicePref;
	private Preference docomoSpMode;
	private Preference notificationPref;
	
	private boolean acceptNotification;
	
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        addPreferencesFromResource(R.xml.preferences);
        
        locationServicePref = findPreference(KEY_LOCATION_SERVICE);
        
        docomoSpMode = findPreference(KEY_DOCOMO_SPMODE);
        if( !DoCoMoAPI.isAvailableDoCoMoAPI((ColoplApplication) getApplicationContext()) ){
        	getPreferenceScreen().removePreference( findPreference(KEY_DOCOMO_SPMODE_CATEGORY) );
        }
        else{
        	docomoSpMode.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener(){
        		@Override
        		public boolean onPreferenceClick(Preference preference) {
        			startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DoCoMoAPI.SETTING_SITE_URL) ));
        			return true;
        		}
        	});
        }
        
        notificationPref = findPreference(KEY_NOTIFICATION);
        acceptNotification = notificationPref.getSharedPreferences().getBoolean(KEY_NOTIFICATION, true);
    }
    
    @Override
    protected void onResume(){
    	super.onResume();
    	setLocationServicePrefSummary();
    }
    
    private void setLocationServicePrefSummary(){
    	boolean networkOn = ((ColoplApplication) getApplication()).isNetworkLocationEnabled();
    	boolean gpsOn = ((ColoplApplication) getApplication()).isGPSLocationEnabled();
    	locationServicePref.setSummary( Html.fromHtml(String.format( 
    			getString(R.string.pref_location_services_summary),
    			networkOn ? "する" : "しない",
    			gpsOn ? "する" : "しない"
    		)));
    }

    @Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) { // 戻るボタンはキャンセル扱い
			boolean newSetting = notificationPref.getSharedPreferences().getBoolean(KEY_NOTIFICATION, true);
			Intent data = new Intent();
			data.putExtra(EXTRA_CHANGED_NOTIFICATION, !(acceptNotification == newSetting));
			setResult(RESULT_OK, data);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}
    
}