package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

public class EffectButtonContainer extends FrameLayout {
	private EffectButton mButton;
	
	public EffectButtonContainer(Context context) {
		super(context);
	}
	
	public EffectButtonContainer(Context context, String title, Bitmap bm, int effectId) {
		this(context);
		LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View childView = inflater.inflate(R.layout.effect_button, this);
		TextView tv = (TextView)childView.findViewById(R.id.effect_button_title);
		tv.setText(title);
		mButton = (EffectButton)childView.findViewById(R.id.effect_button);
		mButton.setBackgroundDrawable(new BitmapDrawable(bm));
		mButton.setEffectId(effectId);
		setPadding(4, 4, 4, 13);
	}

	
	@Override
	public void setOnClickListener(OnClickListener l) {
		mButton.setOnClickListener(l);
	}
	
	
}
