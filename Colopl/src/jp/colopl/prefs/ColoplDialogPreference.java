package jp.colopl.prefs;

import android.content.Context;
import android.content.DialogInterface;
import android.preference.DialogPreference;
import android.util.AttributeSet;

public class ColoplDialogPreference extends DialogPreference {

	private ColoplDialogPreferenceCallback callback;
	
	public interface ColoplDialogPreferenceCallback{
		public void onClickPositiveButton(String prefKey, ColoplDialogPreference preference);
	}
	
	public ColoplDialogPreference(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public void setCallback(ColoplDialogPreferenceCallback callback){
		this.callback = callback;
	}
	
	@Override
	public void onClick(DialogInterface dialog, int which){
		if( which == DialogInterface.BUTTON_POSITIVE ){
			if( callback != null ){
				callback.onClickPositiveButton(getKey(), this);
			}
		}
	}


	
}