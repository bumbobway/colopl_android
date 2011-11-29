package jp.colopl.libs;

import android.text.style.ClickableSpan;
import android.view.View;

public class CSpan extends ClickableSpan{
	
	public static final int TYPE_UNKNOWN = 0;
	public static final int TYPE_WIFI_SETTING = 1;
	public static final int TYPE_REGISTER_SETTING = 2;
	
	public static interface OnClickListener {
		public void onClick(View v, int type);
	}
	
	private int mType;
	private OnClickListener mListener;
	
	public CSpan(int type) {
		super();
		mType = type;
	}
	
	public void setOnClickListener(OnClickListener listener){
		mListener = listener;
	}
	
	@Override
	public void onClick(View v){
		if( mListener != null ){
			mListener.onClick(v, mType);
		}
	}

	public void setType(int typeRegisterSetting) {
		mType = typeRegisterSetting;
	}
}
