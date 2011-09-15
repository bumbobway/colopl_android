package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class BlackAndWhiteEffect extends BaseFilterEffect {
	
	BlackAndWhiteEffect(Resources res) {
		super(res);
	}

	@Override
	public String getName() {
		return getResources().getString(R.string.filter_black_and_white);
	}
	
	@Override
	public Bitmap draw(Bitmap b) {    
		Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
				b.getHeight(), Bitmap.Config.ARGB_4444);
		Canvas c = new Canvas(grayscaleBitmap);
		Paint p = new Paint();
		ColorMatrix cm = new ColorMatrix();

		ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
		p.setColorFilter(filter);
		cm.setSaturation(0);
		c.drawBitmap(b, 0, 0, p);

		return grayscaleBitmap;
	}
}
