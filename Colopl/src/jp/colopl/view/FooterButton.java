package jp.colopl.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageButton;

public class FooterButton extends ImageButton {

	String targetUrl;
	
	public FooterButton(Context context) {
		super(context);
	}

	public FooterButton(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}

	public FooterButton(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public String getTargetUrl() {
		return targetUrl;
	}

	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}
	
}
