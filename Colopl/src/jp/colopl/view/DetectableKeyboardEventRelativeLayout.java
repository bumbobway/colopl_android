package jp.colopl.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.RelativeLayout;

public class DetectableKeyboardEventRelativeLayout extends RelativeLayout {
	public interface KeyboardListener {
		void onKeyboardShown();
		void onKeyboardHidden();
	}
	
	private static final int MIN_KEYBOARD_HEIGHT = 100;
	private KeyboardListener keyboardListener;
	
	public DetectableKeyboardEventRelativeLayout(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public DetectableKeyboardEventRelativeLayout(Context context) {
		super(context);
	}

	public void setKeyboardListener(KeyboardListener keyboardListener) {
		this.keyboardListener = keyboardListener;
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		super.onMeasure(widthMeasureSpec, heightMeasureSpec);
		if (keyboardListener == null) {
			return;
		}
		int proposedheight = MeasureSpec.getSize(heightMeasureSpec);
	    int actualHeight = getHeight();
	    final int difference = actualHeight - proposedheight;
	    if (difference == 0) {
	    	return;
	    }
	    getHandler().post(new Runnable() {
			@Override
			public void run() {
				if (difference > MIN_KEYBOARD_HEIGHT){
			    	keyboardListener.onKeyboardShown();
			    } else if (difference < -MIN_KEYBOARD_HEIGHT) {
			    	keyboardListener.onKeyboardHidden();
			    }
			}
		});
	}
}
