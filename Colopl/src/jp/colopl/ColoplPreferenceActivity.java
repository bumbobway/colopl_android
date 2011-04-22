package jp.colopl;

import android.content.Context;
import android.location.LocationManager;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.text.Html;

public class ColoplPreferenceActivity extends PreferenceActivity {

	static private final String KEY_LOCATION_SERVICE = "location_service";
	
	private Preference locationServicePref;
	
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        addPreferencesFromResource(R.xml.preferences);
        
        locationServicePref = findPreference(KEY_LOCATION_SERVICE);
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