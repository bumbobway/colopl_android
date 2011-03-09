package jp.colopl;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class RichImageView extends LinearLayout {
	
	public ImageView imageView;
	public TextView textView;
	
	public RichImageView(Context context) {
		super(context);
	}
	
	public RichImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
		
		textView = new TextView(context, attrs);
		imageView = new ImageView(context, attrs);
	}

	@Override
	protected void onLayout(boolean changed, int l, int t, int r, int b) {
		super.onLayout(changed, l, t, r, b);
		
		/// 
	}

}
