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
	private LocationManager locationManager;
	
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
		locationManager = (LocationManager)getSystemService(Context.LOCATION_SERVICE);

        addPreferencesFromResource(R.xml.preferences);
        
        locationServicePref = findPreference(KEY_LOCATION_SERVICE);
    }
    
    @Override
    protected void onResume(){
    	super.onResume();
    	setLocationServicePrefSummary();
    }
    
    private void setLocationServicePrefSummary(){
    	boolean networkOn = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    	boolean gpsOn = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    	locationServicePref.setSummary( Html.fromHtml(String.format( 
    			getString(R.string.pref_location_services_summary),
    			networkOn ? "する" : "しない",
    			gpsOn ? "する" : "しない"
    		)));
    }
}