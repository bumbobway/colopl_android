package jp.colopl;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class RichImageView extends LinearLayout {
	
	public ImageView imageView;
	public TextView textView;
	public String targetUrl;
	
	public RichImageView(Context context) {
		super(context);
		initElements(context, null);
	}
	
	public RichImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
		initElements(context, attrs);
	}
	
	public void initElements(Context context, AttributeSet attrs) {
		
		if (attrs != null)
			textView = new TextView(context, attrs);
		else
			textView = new TextView(context);
		
		if (attrs != null)
			imageView = new ImageView(context, attrs);
		else
			imageView = new ImageView(context);
		
		targetUrl = "";
	}
	
	public void setTargetUrl(String url) {
		targetUrl = url;
	}

	public String getTargetUrl() {
		return targetUrl;
	}
}
