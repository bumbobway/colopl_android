package jp.colopl.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.Button;
import android.widget.ImageButton;

public class EffectButton extends Button {
	
	public int effectId = 0;
	
	public EffectButton(Context context) {
		super(context);
	}

	public EffectButton(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	public EffectButton(Context context, AttributeSet attrs) {
		super(context, attrs);
	}
	
	public void setEffectId(int id) {
		effectId = id;
	}
	
	public int getEffectId() {
		return effectId;
	}
}