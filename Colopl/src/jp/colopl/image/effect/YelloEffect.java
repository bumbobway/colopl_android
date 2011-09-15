package jp.colopl.image.effect;

import jp.colopl.R;
import jp.colopl.util.ImageUtil;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;

public class YelloEffect extends BaseFilterEffect {
	public YelloEffect(Resources res) {
		super(res);
	}

	@Override
	public String getName() {
		return getResources().getString(R.string.filter_yellow);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		int height = b.getHeight();
		int width = b.getWidth();
		Bitmap filteredBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
		Canvas c = new Canvas(filteredBitmap);
		Paint p = new Paint();
		LightingColorFilter filter = new LightingColorFilter(0xFFFF00, 10);
		p.setColorFilter(filter);
		c.drawBitmap(b, 0, 0, p);

		Bitmap filterColor = ImageUtil
				.getScaledBitmapFromResource(getResources(),
						R.drawable.oldphotofilter3_alpha, width, height);
		c.drawBitmap(filterColor, 0, 0, null);

		return filteredBitmap;
	}
}
