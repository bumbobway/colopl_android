package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.github.droidfu.imageloader.ImageLoader;

public class FooterButtonContainer extends FrameLayout {

	private LayoutInflater inflater = (LayoutInflater)getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	private String targetUrl;
	private FooterButton button;
	private ImageView indicator;
	private View childView;
	
	public FooterButtonContainer(Context context) {
		super(context);
	}
	
	public FooterButtonContainer(Context context, String title, String iconUrl, String targetUrl) {
		this(context);
		this.targetUrl = (targetUrl == null || targetUrl.length() == 0)
							? null
							: targetUrl;
		childView = inflater.inflate(R.layout.footer_button, null);
		indicator = (ImageView)childView.findViewById(R.id.activeapp_indicator);
		TextView tv = (TextView)childView.findViewById(R.id.footerbutton_title);
		tv.setText(title);
		button = (FooterButton)childView.findViewById(R.id.footerbutton);
		ImageLoader.start(iconUrl, button);
		button.setBackgroundResource(R.drawable.toolbar_button_background);
		button.setTargetUrl(targetUrl);
		addView(childView);
	}

	public String getTargetUrl() {
		return targetUrl;
	}
	
	public void updateButton(String title, String iconUrl, String targetUrl) {
		TextView tv = (TextView)childView.findViewById(R.id.footerbutton_title);
		tv.setText(title);
		button = (FooterButton)childView.findViewById(R.id.footerbutton);
		ImageLoader.start(iconUrl, button);
		button.setBackgroundResource(R.drawable.toolbar_button_background);
		button.setTargetUrl(targetUrl);		
	}
	
	@Override
	public void setOnClickListener(OnClickListener l) {
		button.setOnClickListener(l);
	}
	
	public void setActiveAppIndicatorEnabled(boolean enable){
		indicator.setVisibility( enable ? VISIBLE : INVISIBLE);
	}
}
