package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class NewSepiaEffect extends BaseFilterEffect {
	public NewSepiaEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_sepia);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return sepiaColorFilter(b);
	}

	public Bitmap sepiaColorFilter(Bitmap bm) {
		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(), bm.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);
		ColorMatrix cm = sepiaMatrix(50);
		Paint p = new Paint(); 
		p.setColorFilter(new ColorMatrixColorFilter(cm)); 
		c.drawBitmap(bm, 0, 0, p);

		return filteredBitmap;
	}


}