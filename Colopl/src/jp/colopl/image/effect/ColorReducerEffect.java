package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class ColorReducerEffect extends BaseFilterEffect {
	ColorReducerEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_reduced);
	}

	@Override
	public Bitmap draw(Bitmap b) {    
	     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.ARGB_4444);
	     Canvas c = new Canvas(grayscaleBitmap);
	     Paint p = new Paint();
	     ColorMatrix cm = new ColorMatrix();
	     cm.setSaturation(1);
	     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return grayscaleBitmap;
	 }
}
