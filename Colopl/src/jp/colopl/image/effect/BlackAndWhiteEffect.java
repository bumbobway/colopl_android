package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

public class BlackAndWhiteEffect extends BaseFilterEffect {
	
	public BlackAndWhiteEffect(Resources res) {
		super(res);
	}

	@Override
	public String getName() {
		return getResources().getString(R.string.filter_black_and_white);
	}
	
	@Override
	public Bitmap draw(Bitmap bm) {    
		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(), bm.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);
		Paint p = new Paint(); 
		p.setColorFilter(new ColorMatrixColorFilter(BaseFilterEffect.GREY_NTSC)); 
		c.drawBitmap(bm, 0, 0, p);

		return filteredBitmap;
	}
}
