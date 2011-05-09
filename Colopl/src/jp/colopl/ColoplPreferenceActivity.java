package jp.colopl;

import jp.colopl.api.docomo.DoCoMoAPI;
import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.text.Html;

public class ColoplPreferenceActivity extends PreferenceActivity {

	static private final String KEY_LOCATION_SERVICE = "location_service";
	static private final String KEY_DOCOMO_SPMODE = "prefs_docomospmode";
	static private final String KEY_DOCOMO_SPMODE_CATEGORY = "prefs_docomospmode_category";
	
	private Preference locationServicePref;
	private Preference docomoSpMode;
	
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
}