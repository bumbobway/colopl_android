package jp.colopl.image.effect;

import jp.colopl.R;
import jp.colopl.util.ImageUtil;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.NinePatchDrawable;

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
	     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(grayscaleBitmap);
	     Paint p = new Paint();
	     ColorMatrix cm = new ColorMatrix();
	     cm.setSaturation(0);
	     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     
	     NinePatchDrawable npd = ImageUtil.getNinePatchDrawable(getResources(), R.drawable.photo_effects_filter1);
	     npd.setBounds(new Rect(0, 0, grayscaleBitmap.getWidth(), grayscaleBitmap.getHeight()));
	     npd.draw(c);
	     
	     return grayscaleBitmap;
	}
}
