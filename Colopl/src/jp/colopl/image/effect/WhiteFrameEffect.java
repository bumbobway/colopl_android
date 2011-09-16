package jp.colopl.image.effect;

import jp.colopl.R;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

public class WhiteFrameEffect extends BaseFilterEffect {
	public WhiteFrameEffect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return getResources().getString(R.string.filter_white_frame);
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return drawImpl(b, R.drawable.photo_white_frame);
	}

	@Override 
	public Bitmap drawForThumbnail(Bitmap b){
		return drawImpl(b, R.drawable.photo_white_frame_thumb);
	}

	public Bitmap drawImpl(Bitmap bm, int drawableRid) {
		
		int width = bm.getWidth();
		int height = bm.getHeight();
		
		Drawable frameDrawable = getResources().getDrawable(drawableRid);
		frameDrawable.setBounds(new Rect(0, 0, width, height));

		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(), bm.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);

		Paint p = new Paint(); 
		c.drawBitmap(bm, 0, 0, p);
		frameDrawable.draw(c);

		return filteredBitmap;
	}

}