package jp.colopl.image.effect;

import jp.colopl.R;
import jp.colopl.util.ImageUtil;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

public class DarkGreenEffect extends BaseFilterEffect {
	public DarkGreenEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_green);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		int width = b.getWidth();
		int height = b.getHeight();
		Bitmap filteredBitmap = Bitmap.createBitmap(width, height,
				Bitmap.Config.RGB_565);
		Canvas c = new Canvas(filteredBitmap);
		Paint p = new Paint();
		c.drawBitmap(b, 0, 0, p);

		Bitmap filterColor = ImageUtil.getScaledBitmapFromResource(getResources(), R.drawable.effect_green25, width, height);
		c.drawBitmap(filterColor, 0, 0, null);

		filterColor = ImageUtil.getScaledBitmapFromResource(getResources(), R.drawable.effect_dark_gradation, width, height);
		c.drawBitmap(filterColor, 0, 0, null);
		return filteredBitmap;
	}
}	
