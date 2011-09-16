package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.NinePatchDrawable;

public class WhiteFrameEffect extends BaseFilterEffect {
	public WhiteFrameEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return "WhiteFrame";
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return whiteFrameFilter(b);
	}

	public Bitmap whiteFrameFilter(Bitmap bm) {
		
		int width = bm.getWidth();
		int height = bm.getHeight();
		
		NinePatchDrawable nd = (NinePatchDrawable) getResources().getDrawable(R.drawable.photo_white_frame);
		nd.setBounds(new Rect(0, 0, width, height));

		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(), bm.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);

/*
		ColorMatrix cm = sepiaMatrix(50);
		Paint p = new Paint(); 
		p.setColorFilter(new ColorMatrixColorFilter(cm)); 
*/		
		Paint p = new Paint(); 
		c.drawBitmap(bm, 0, 0, p);
		nd.draw(c);

		return filteredBitmap;
	}

}