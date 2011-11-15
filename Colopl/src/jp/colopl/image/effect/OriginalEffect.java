package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.util.Log;

public class OriginalEffect extends BaseFilterEffect {
	
	public OriginalEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_original);
	}

	@Override
	public Bitmap draw(Bitmap b) {
//		Log.d("SpiaEffetc", "SEPIA: w = " + b.getWidth() + ", h = " + b.getHeight());
		return b;
	}
}