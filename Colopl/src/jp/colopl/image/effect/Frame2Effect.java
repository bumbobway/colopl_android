package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;

public class Frame2Effect extends MultipleFilterEffectBase {
	public Frame2Effect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_frame2);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return drawImpl(b, R.drawable.photo_frame2);
	}
	
	@Override 
	public Bitmap drawForThumbnail(Bitmap b){
		return drawImpl(b, R.drawable.photo_frame2_thumb);
	}

}