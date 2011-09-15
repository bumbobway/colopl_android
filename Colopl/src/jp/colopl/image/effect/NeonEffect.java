package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;

public class NeonEffect extends BaseFilterEffect {
	public NeonEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_neon);
	}

	@Override
	public Bitmap draw(Bitmap b) {    
	     Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(filteredBitmap);
	     Paint p = new Paint();
	     LightingColorFilter filter = new LightingColorFilter(0xFFFF00, 255);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return filteredBitmap;
	}
}
