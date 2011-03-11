package jp.colopl;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.github.droidfu.imageloader.ImageLoader;

public class FooterButton extends FrameLayout {

	private LayoutInflater inflater = (LayoutInflater)getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	private String targetUrl;
	
	public FooterButton(Context context) {
		super(context);
	}
	
	public FooterButton(Context context, String title, String iconUrl, String targetUrl) {
		this(context);
		this.targetUrl = targetUrl;
		View view = inflater.inflate(R.layout.footer_button, null);
		TextView tv = (TextView)view.findViewById(R.id.footerbutton_title);
		tv.setText(title);
		ImageView iv = (ImageView)view.findViewById(R.id.footerbutton_image);
		ImageLoader.start(iconUrl, iv);
		addView(view);
	}

	public String getTargetUrl() {
		return targetUrl;
	}
}
