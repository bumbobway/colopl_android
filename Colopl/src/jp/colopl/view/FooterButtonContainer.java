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

	public static final int NO_APP_ICON = -1;
	private LayoutInflater inflater = (LayoutInflater)getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	private String targetUrl;
	private FooterButton button;
	private ImageView indicator;
	private View childView;
	private String title;
	private int appId;
	
	public FooterButtonContainer(Context context) {
		super(context);
	}
	
	public FooterButtonContainer(Context context, String title, String iconUrl, String targetUrl) {
		this(context, title, iconUrl, targetUrl, NO_APP_ICON);
	}
	
	public FooterButtonContainer(Context context, String title, String iconUrl, String targetUrl, int appId) {
		this(context);
		this.targetUrl = targetUrl;
		this.title = title;
		this.appId = appId;
		childView = inflater.inflate(R.layout.footer_button, null);
		indicator = (ImageView)childView.findViewById(R.id.activeapp_indicator);
		TextView tv = (TextView)childView.findViewById(R.id.footerbutton_title);
		tv.setText(title);
		button = (FooterButton)childView.findViewById(R.id.footerbutton);
		if( iconUrl != null ){
			ImageLoader.start(iconUrl, button);
		}
		button.setBackgroundResource(R.drawable.toolbar_button_background);
		button.setTargetUrl(targetUrl);
		addView(childView);
	}

	public String getTargetUrl() {
		return targetUrl;
	}
	
	public String getTitle() {
		return title;
	}

	public int getAppId() {
		return appId;
	}
	
	public FooterButton getFooterButton() {
		return button;
	}
	
	public void updateButton(String title, String iconUrl, String targetUrl) {
		TextView tv = (TextView)childView.findViewById(R.id.footerbutton_title);
		this.title = title;
		this.targetUrl = targetUrl;
		tv.setText(title);
		button = (FooterButton)childView.findViewById(R.id.footerbutton);
		ImageLoader.start(iconUrl, button);
		button.setBackgroundResource(R.drawable.toolbar_button_background);
		button.setTargetUrl(targetUrl);		
	}
	
	public void setOnFooterButtonClickListener(OnClickListener l) {
		button.setOnClickListener(l);
	}

	public void setOnFooterButtonLongClickListener(OnLongClickListener l) {
		button.setOnLongClickListener(l);
	}

	public void setActiveAppIndicatorEnabled(boolean enable){
		indicator.setVisibility( enable ? VISIBLE : INVISIBLE);
	}

	public void updateButton(String title, String iconUrl, String targetUrl, int appId) {
		updateButton(title, iconUrl, targetUrl);
		this.appId = appId;
	}
}
