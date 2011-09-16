package jp.colopl.image.effect;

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
		return "New Sepia";
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return sepiaColorFilter(b);
	}

	public Bitmap sepiaColorFilter(Bitmap bm) {
		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(), bm.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);
		ColorMatrix cm = new ColorMatrix();
		cm = adjustColor(cm, 10, 70, -35, 9);
		ColorMatrix cm1 = sepiaMatrix(50);
		cm.postConcat( cm1 );
		Paint p = new Paint(); 
		p.setColorFilter(new ColorMatrixColorFilter(cm)); 
		c.drawBitmap(bm, 0, 0, p);

		return filteredBitmap;
	}

	// alpha 0...100
	private ColorMatrix sepiaMatrix(int alpha){
		int a = alpha;
		float sepiaR = 221.f;
		float sepiaG = 193.f;
		float sepiaB = 84.f;
		float r = (sepiaR - 255) * a / 255 / 100 + 1;
		float g = (sepiaG - 255) * a / 255 / 100 + 1 ;
		float b = (sepiaB - 255) * a / 255 / 100 + 1;
		return new ColorMatrix(new float[]{
			r, 0, 0, 0, 0,
			0, g, 0, 0, 0,
			0, 0, b, 0, 0,
			0, 0, 0, 1, 0
		});
	}
}