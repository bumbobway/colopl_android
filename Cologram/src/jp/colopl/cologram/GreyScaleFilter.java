package jp.colopl.cologram;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class GreyScaleFilter implements ImageEffectFilter {

	@Override
	public Bitmap transform(Bitmap b) {
	     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.RGB_565);
		     Canvas c = new Canvas(grayscaleBitmap);
		     Paint p = new Paint();
		     ColorMatrix cm = new ColorMatrix();
		     cm.setSaturation(0);
		     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
		     p.setColorFilter(filter);
		     c.drawBitmap(b, 0, 0, p);
		     return grayscaleBitmap;
	}

}
