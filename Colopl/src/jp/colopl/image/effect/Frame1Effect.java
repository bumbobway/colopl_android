package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;

public class Frame1Effect extends MultipleFilterEffectBase {
	public Frame1Effect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_frame1);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return drawImpl(b, R.drawable.photo_frame1);
	}

	@Override 
	public Bitmap drawForThumbnail(Bitmap b){
		return drawImpl(b, R.drawable.photo_frame1_thumb);
	}

}