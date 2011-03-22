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
	
	public FooterButtonContainer(Context context) {
		super(context);
	}
	
	public FooterButtonContainer(Context context, String title, String iconUrl, String targetUrl) {
		this(context);
		this.targetUrl = targetUrl;
		View view = inflater.inflate(R.layout.footer_button, null);
		indicator = (ImageView)view.findViewById(R.id.activeapp_indicator);
		TextView tv = (TextView)view.findViewById(R.id.footerbutton_title);
		tv.setText(title);
		button = (FooterButton)view.findViewById(R.id.footerbutton);
		ImageLoader.start(iconUrl, button);
		button.setBackgroundResource(R.drawable.toolbar_button);
		button.setTargetUrl(targetUrl);
		FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.FILL_PARENT, 
				FrameLayout.LayoutParams.WRAP_CONTENT);
		//lp.setMargins(0, -20, 0, 0);
		button.setLayoutParams(lp);
		addView(view);
	}

	public String getTargetUrl() {
		return targetUrl;
	}

	@Override
	public void setOnClickListener(OnClickListener l) {
		button.setOnClickListener(l);
	}
	
	public void setActiveAppIndicatorEnabled(boolean enable){
		indicator.setVisibility( enable ? VISIBLE : INVISIBLE);
	}
}
