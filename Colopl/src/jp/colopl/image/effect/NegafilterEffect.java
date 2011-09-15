package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class NegafilterEffect extends BaseFilterEffect {
	public NegafilterEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_inverted);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
				b.getHeight(), Bitmap.Config.RGB_565);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
       float[] matrix = { 
	       -1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 
	       0.0f, -1.0f, 0.0f, 1.0f, 0.0f, 
	       0.0f, 0.0f, -1.0f, 1.0f, 0.0f, 
	       0.0f, 0.0f, 0.0f, 1.0f, 0.0f 
       }; 
       p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix))); 
       c.drawBitmap(b, 0, 0, p);
       return filteredBitmap;
	}
}
