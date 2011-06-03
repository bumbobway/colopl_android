package jp.colopl.view;

import android.content.Context;
import android.util.AttributeSet;

public class ImageButton extends android.widget.ImageButton {

	private final int DISABLE_ALPHA_LEVEL = 75;
	private final int ENABLE_ALPHA_LEVEL = 255;
	
	public ImageButton(Context context) {
		super(context);
	}

	public ImageButton(Context context, AttributeSet attrs) {
		super(context, attrs);
	}
	
	public ImageButton(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	@Override
	public void setEnabled(boolean enabled) {
		super.setEnabled(enabled);
		setAlpha(enabled ? ENABLE_ALPHA_LEVEL : DISABLE_ALPHA_LEVEL);
	}
	
}
