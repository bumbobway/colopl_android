package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

public class EffectButtonContainer extends FrameLayout {
	private LayoutInflater inflater = (LayoutInflater)getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	private EffectButton button;
	private ImageView indicator;
	private View childView;
	private int effectId;
	
	public EffectButtonContainer(Context context) {
		super(context);
	}
	
	public EffectButtonContainer(Context context, String title, Bitmap bm, int effectId) {
		this(context);
		childView = inflater.inflate(R.layout.effect_button, null);
		indicator = (ImageView)childView.findViewById(R.id.activeapp_indicator);
		TextView tv = (TextView)childView.findViewById(R.id.effect_button_title);
		tv.setText(title);
		button = (EffectButton)childView.findViewById(R.id.effect_button);
		button.setImageBitmap(bm);
		button.setEffectId(effectId);
		addView(childView);
	}

	
	@Override
	public void setOnClickListener(OnClickListener l) {
		button.setOnClickListener(l);
	}
	
	public void setActiveAppIndicatorEnabled(boolean enable){
		indicator.setVisibility( enable ? VISIBLE : INVISIBLE);
	}
	
}
