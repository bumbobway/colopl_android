package jp.colopl.image.effect;

import jp.colopl.R;
import jp.colopl.util.ImageUtil;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class GreyScalerEffect extends BaseFilterEffect {
	
	public GreyScalerEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_grey);
	}

	@Override
	public Bitmap draw(Bitmap b) {    
	    int width = b.getWidth();
		int height = b.getHeight();
		Bitmap grayscaleBitmap = Bitmap.createBitmap(width,
	            height, Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(grayscaleBitmap);
	     Paint p = new Paint();
	     ColorMatrix cm = new ColorMatrix();
	     cm.setSaturation(0);
	     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     
	     Bitmap filterColor = ImageUtil.getScaledBitmapFromResource(getResources(), R.drawable.oldphotofilter3_alpha, width, height);
	     c.drawBitmap(filterColor, 0, 0, null);
	     
	     return grayscaleBitmap;
	}
}
