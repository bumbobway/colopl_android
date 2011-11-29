package jp.colopl;

import java.util.ArrayList;

import com.github.droidfu.cachefu.ImageCache;
import com.github.droidfu.imageloader.ImageLoader;

import jp.colopl.api.docomo.DoCoMoAPI;

import jp.colopl.libs.ColoplAppInfo;
import jp.colopl.libs.ShortCutIcon;
import jp.colopl.prefs.ColoplDialogPreference;
import jp.colopl.prefs.ColoplDialogPreference.ColoplDialogPreferenceCallback;
import jp.colopl.util.CacheUtil;
import android.app.Dialog;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.preference.CheckBoxPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.text.Html;

import android.view.KeyEvent;

import android.widget.TextView;
import android.widget.Toast;

public class ColoplPreferenceActivity extends PreferenceActivity implements ColoplDialogPreference.ColoplDialogPreferenceCallback {

	public static final String EXTRA_CHANGED_NOTIFICATION = "changedNotification";
	public static final String EXTRA_CHANGED_SORTINGAPP = "changedSotringApp";
	public static final String EXTRA_NOTIFICATION_SETTING_VALUE = "value_notification";
	public static final String EXTRA_ONLY_AUTO_REGISTER = "autoregister";
	
	protected Handler handler = new Handler();
	private Preference locationServicePref;
	private Preference notificationPref;
	
	private boolean acceptNotification;
	private boolean sortingAppChanged;
	private Dialog progressDialog;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        addPreferencesFromResource(R.xml.preferences);
        
        if( getIntent().getBooleanExtra(EXTRA_ONLY_AUTO_REGISTER, false) ) {
        	PreferenceScreen prefScreen = getPreferenceScreen();
        	Preference locationPrefCategory = removeOtherPrefs(prefScreen, getString(R.string.prefs_category_location_category));
        	if( locationPrefCategory != null ){
        		removeOtherPrefs((PreferenceGroup)locationPrefCategory, getString(R.string.pref_key_autoregister));
        	}
        }
        else{
        	setupPreference();
        }
    }
    
    private Preference removeOtherPrefs( PreferenceGroup prefGroup, String keyToKeep ) {
    	int count = prefGroup.getPreferenceCount();
    	Preference target = null;
    	int i = 0;
    	while( i < count ){
    		Preference pref = prefGroup.getPreference(i);
    		String key = pref.getKey();
    		if( key != null && key.equals(keyToKeep) ){
    			target = pref;
    			break;
    		}
			i += 1;
    	}
    	prefGroup.removeAll();
    	prefGroup.addPreference(target);
    	return target;
    }
    
    private void setupPreference() {
        
        locationServicePref = findPreference(getString(R.string.pref_key_location_service));
        
    	Preference docomoSpMode = findPreference(getString(R.string.pref_key_docomospmode));
    	Preference docomoSpMode2 = findPreference(getString(R.string.pref_key_docomospmode2));
    	Preference docomoDialogOnLaunch = findPreference(getString(R.string.pref_key_docomochkonlaunch));
    	PreferenceCategory docomoCategory = (PreferenceCategory) findPreference(getString(R.string.prefs_category_docomospmode_category));
    	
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

        Preference sortingApp = findPreference(getString(R.string.pref_key_sortingapp));
        sortingApp.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener(){
    		@Override
    		public boolean onPreferenceClick(Preference preference) {
    			Intent intent = new Intent(ColoplPreferenceActivity.this, SortingAppActivity.class);
    			intent.putParcelableArrayListExtra(SortingAppActivity.KEY_APP_LIST, (ArrayList<ColoplApp>) getApplicationContext().getAppConfig().getApps());
    			startActivityForResult(intent, ColoplApplication.REQUEST_SORTING_APP);
    			return true;
    		}
    	});
        
        String prefKeyNotification = getString(R.string.pref_key_notification);
        notificationPref = findPreference(prefKeyNotification);
        acceptNotification = notificationPref.getSharedPreferences().getBoolean(prefKeyNotification, true);
        
        ColoplDialogPreference cachePrefs = (ColoplDialogPreference) findPreference(getString(R.string.pref_key_iconcache));
        cachePrefs.setCallback(this);
        
        ColoplDialogPreference shortcutIconPrefs = (ColoplDialogPreference) findPreference(getString(R.string.pref_key_create_shortcut));
        shortcutIconPrefs.setCallback(this);
        
        setupNotificationPreference();
    }
    
    private void setupNotificationPreference(){
    	// pollingでお知らせを撮るとき飲みバックグラウンドデータの設定を見るので、コロプラアプリからバックグラウンドデータ設定への遷移を用意する
    	if( ColoplApplication.isAvailableC2DM() ){
    		PreferenceCategory notificationCategory = (PreferenceCategory) findPreference("pref_notification_category");
    		Preference backgroundDataPreference = findPreference(getString(R.string.pref_key_backgrounddata));
    		notificationCategory.removePreference( backgroundDataPreference );
    	}
    }
    
    @Override
    protected void onResume(){
    	super.onResume();
    	if( getIntent().getBooleanExtra(EXTRA_ONLY_AUTO_REGISTER, false) ){
    		return;
    	}
    	setLocationServicePrefSummary();
    	checkBackgroundDataSetting();
    }
    
    private void checkBackgroundDataSetting(){
    	if( ColoplApplication.isAvailableC2DM() ){
    		return;
    	}
    	ColoplApplication app = (ColoplApplication) getApplicationContext();
		CheckBoxPreference backgroundDataPreference = (CheckBoxPreference) findPreference(getString(R.string.pref_key_notification));
    	if( !app.isBackgroundDataSetting() ){
    		String prefNotificationKey = getString(R.string.pref_notification_summary_disabled);
    		backgroundDataPreference.setEnabled(false);
    		backgroundDataPreference.setSummary(prefNotificationKey);
    		backgroundDataPreference.setChecked(false);
    	}
    	else{
    		backgroundDataPreference.setEnabled(true);
    		backgroundDataPreference.setSummary(R.string.pref_notification_summary); 		
    	}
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
		if( keyCode == KeyEvent.KEYCODE_BACK && !getIntent().getBooleanExtra(EXTRA_ONLY_AUTO_REGISTER, false) ){
			boolean newSetting = notificationPref.getSharedPreferences().getBoolean(getString(R.string.pref_key_notification), true);
			Intent data = new Intent();
			data.putExtra(EXTRA_CHANGED_NOTIFICATION, !(acceptNotification == newSetting));
			data.putExtra(EXTRA_NOTIFICATION_SETTING_VALUE, newSetting);
			data.putExtra(EXTRA_CHANGED_SORTINGAPP, sortingAppChanged);
			setResult(RESULT_OK, data);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}
    
	@Override
	public void onClickPositiveButton(String prefKey, ColoplDialogPreference preference) {
		
		if( getString(R.string.pref_key_iconcache).equals(prefKey) ) {
			onClickIconCachePositiveButton();
		}
		else if ( getString(R.string.pref_key_create_shortcut).equals(prefKey) ) {
			onClickCreateShortCutPositiveButton();
		}
	}
	
	private void onClickIconCachePositiveButton(){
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

	private void onClickCreateShortCutPositiveButton() {
		ShortCutIcon.createAppShortCutIcon(this);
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
	
	@Override 
	public ColoplApplication getApplicationContext(){
		return (ColoplApplication) super.getApplicationContext();
	}

	@Override
	protected void onActivityResult (int requestCode, int resultCode, Intent data) {
		if (requestCode == ColoplApplication.REQUEST_SORTING_APP) {
			onActivityResultSortingApp(requestCode, resultCode, data);
		}
	}

	private void onActivityResultSortingApp(int requestCode, int resultCode, Intent data) {
		if (resultCode != RESULT_OK) { 
			return;
		}
		ArrayList<Parcelable> newAppList = (ArrayList<Parcelable>) data.getParcelableArrayListExtra(SortingAppActivity.KEY_APP_LIST);
		getApplicationContext().getAppConfig().updateAppSorting(getApplicationContext().getConfig(), newAppList);
		sortingAppChanged = true;
	}

	
}