package jp.colopl;

import java.io.File;
import java.io.FilenameFilter;
import java.util.Set;

import com.github.droidfu.cachefu.AbstractCache;
import com.github.droidfu.cachefu.ImageCache;
import com.github.droidfu.imageloader.ImageLoader;

import jp.colopl.api.docomo.DoCoMoAPI;

import jp.colopl.prefs.IconCacheDialogPreference;
import jp.colopl.util.CacheUtil;
import android.app.Dialog;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceCategory;
import android.text.Html;

import android.view.KeyEvent;

import android.widget.TextView;
import android.widget.Toast;

public class ColoplPreferenceActivity extends PreferenceActivity implements IconCacheDialogPreference.IconCacheDialogPreferenceCallback {

	public static final String EXTRA_CHANGED_NOTIFICATION = "changedNotification";
	
	static private final String KEY_LOCATION_SERVICE = "location_service";
	static private final String KEY_DOCOMO_SPMODE = "prefs_docomospmode";
	static private final String KEY_DOCOMO_SPMODE2 = "prefs_docomospmode2";
	static private final String KEY_DOCOMO_CHECK_ONLAUNCH = "prefs_docomochkonlaunch";
	static private final String KEY_DOCOMO_SPMODE_CATEGORY = "prefs_docomospmode_category";
	static private final String KEY_NOTIFICATION = "pref_notification";
	static private final String KEY_ICON_CACHE ="prefs_iconcache";
	
	protected Handler handler = new Handler();
	private Preference locationServicePref;
	private Preference notificationPref;
	
	private boolean acceptNotification;
	private IconCacheDialogPreference cachePrefs;
	private Dialog progressDialog;
	
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        addPreferencesFromResource(R.xml.preferences);
        
        locationServicePref = findPreference(KEY_LOCATION_SERVICE);
        
    	Preference docomoSpMode = findPreference(KEY_DOCOMO_SPMODE);
    	Preference docomoSpMode2 = findPreference(KEY_DOCOMO_SPMODE2);
    	Preference docomoDialogOnLaunch = findPreference(KEY_DOCOMO_CHECK_ONLAUNCH);
    	PreferenceCategory docomoCategory = (PreferenceCategory) findPreference(KEY_DOCOMO_SPMODE_CATEGORY);
    	
        if( !((ColoplApplication) getApplicationContext()).isCarrierDoCoMo() ){
        	getPreferenceScreen().removePreference( docomoCategory );
        }
        else if( !((ColoplApplication) getApplicationContext()).isMobileConnectivity() ) {
        	docomoSpMode.setEnabled(false);
        	docomoSpMode.setSummary(R.string.prefs_needed_mobile_connectivity);
        	docomoSpMode2.setEnabled(false);
        	docomoSpMode2.setSummary(R.string.prefs_needed_mobile_connectivity);
        	docomoDialogOnLaunch.setEnabled(false);
        	docomoDialogOnLaunch.setSummary(R.string.prefs_needed_mobile_connectivity);
        }
        else{
        	docomoSpMode.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener(){
        		@Override
        		public boolean onPreferenceClick(Preference preference) {
        			startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DoCoMoAPI.SETTING_SITE_URL) ));
        			return true;
        		}
        	});
        	docomoSpMode2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener(){
        		@Override
        		public boolean onPreferenceClick(Preference preference) {
        			startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DoCoMoAPI.SETTING_SITE_APP_URL) ));
        			return true;
        		}
        	});
        }
        
        notificationPref = findPreference(KEY_NOTIFICATION);
        acceptNotification = notificationPref.getSharedPreferences().getBoolean(KEY_NOTIFICATION, true);
        cachePrefs = (IconCacheDialogPreference) findPreference(KEY_ICON_CACHE);
        cachePrefs.setCallback(this);
        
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
    
	@Override
	public void onClickPositiveButton(IconCacheDialogPreference preference) {
		new Thread(new Runnable(){

			@Override
			public void run() {
				showProgressDialog(getString(R.string.prefs_iconcache_deleting), false);
				ImageCache imageCache = ImageLoader.getImageCache();
				CacheUtil.removeAllWithStringPrefix(imageCache, "http");		
				dismissProgressDialog();
				handler.post(new Runnable() {
					@Override
					public void run() {
						Toast.makeText(ColoplPreferenceActivity.this, R.string.prefs_iconcache_delete_complete, Toast.LENGTH_LONG).show();
					}
				});
			}
			
		}).start();
	}

    
	/**
	 * Progress dialogの表示
	 * 
	 * @param メッセージ
	 * @param cancelable on / off
	 */
	protected void showProgressDialog(final String message, final boolean cancelable) {
		handler.post(new Runnable() {
			@Override
			public void run() {
			    progressDialog = new Dialog(ColoplPreferenceActivity.this, R.style.Dialog);
			    progressDialog.setCancelable(cancelable);
			    progressDialog.setContentView(R.layout.custom_progress_dialog);
		        //message変更
			    TextView dialogMessage = (TextView) progressDialog.findViewById(R.id.progressDialogMessage);
			    dialogMessage.setText(message);
			    progressDialog.show();
			}
		});
	}

	/**
	 * Progress dialogを消す
	 */
	protected void dismissProgressDialog() {
		handler.post(new Runnable() {
			@Override
			public void run() {
				if (progressDialog != null && progressDialog.isShowing()) {
					progressDialog.dismiss();
				}
			}
		});
	}
	
}