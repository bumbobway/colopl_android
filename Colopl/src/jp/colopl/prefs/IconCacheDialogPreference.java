package jp.colopl.prefs;

import android.content.Context;
import android.content.DialogInterface;
import android.preference.DialogPreference;
import android.util.AttributeSet;

public class IconCacheDialogPreference extends DialogPreference {

	private IconCacheDialogPreferenceCallback callback;
	
	public interface IconCacheDialogPreferenceCallback{
		public void onClickPositiveButton(IconCacheDialogPreference preference);
	}
	
	public IconCacheDialogPreference(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public void setCallback(IconCacheDialogPreferenceCallback callback){
		this.callback = callback;
	}
	
	@Override
	public void onClick(DialogInterface dialog, int which){
		if( which == DialogInterface.BUTTON_POSITIVE ){
			if( callback != null ){
				callback.onClickPositiveButton(this);
			}
		}
	}


	
}