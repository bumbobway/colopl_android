package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class ForSceneEffect extends BaseFilterEffect {
	public ForSceneEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_for_scene);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return forSceneFilter(b);
	}

	public Bitmap forSceneFilter(Bitmap bm) {
		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(), bm.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);
		ColorMatrix cm = new ColorMatrix();
		ColorMatrix cm1 = redPlus20BlueMinus20();
		cm.postConcat( cm1 );
//		cm = adjustContrast(cm, 15);
		Paint p = new Paint(); 
		p.setColorFilter(new ColorMatrixColorFilter(cm)); 
		c.drawBitmap(bm, 0, 0, p);

		return filteredBitmap;
	}

	// alpha 0...100
	private ColorMatrix redPlus20BlueMinus20(){
		return new ColorMatrix(new float[]{
				1.0f,  0,  0,    0, 0,
				0.0f,  1.20f,  0,    0, 0,
				0.0f,  0,  1.10f, 0, 0,
				0, 0,  0,  1,    0
		});
	}


}