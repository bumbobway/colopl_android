package jp.colopl.image.effect;

import jp.colopl.R;
import jp.colopl.util.ImageUtil;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.Log;

public class SepiaEffect extends BaseFilterEffect {
	public SepiaEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_sepia);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		int width = b.getWidth();
		int height = b.getHeight();
//		Log.d("SpiaEffetc", "SEPIA: w = " + width + ", h = " + height);
		Bitmap filteredBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
		Canvas c = new Canvas(filteredBitmap);
		Paint p = new Paint();
		c.drawBitmap(b, 0, 0, p);
		
		Bitmap filterColor = ImageUtil.getScaledBitmapFromResource(getResources(), R.drawable.effect_sepia_30, width, height);
		c.drawBitmap(filterColor, 0, 0, null);	
		
		filterColor = ImageUtil.getScaledBitmapFromResource(getResources(), R.drawable.oldphotofilter2_alpha, width, height);
		c.drawBitmap(filterColor, 0, 0, null);

//		Log.d("SpiaEffetc", "SEPIA: w = " + filteredBitmap.getWidth() + ", h = " + filteredBitmap.getHeight());
		return filteredBitmap;
	}
}