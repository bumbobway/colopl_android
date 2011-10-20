package jp.colopl.image.effect;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

abstract public class MultipleFilterEffectBase extends BaseFilterEffect {
	
	public MultipleFilterEffectBase(Resources res) {
		super(res);
	}
	
	public Bitmap drawImpl(Bitmap baseBitmap, int drawableRid) {
		
		int width = baseBitmap.getWidth();
		int height = baseBitmap.getHeight();

		Bitmap frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
		Canvas frameCanvas = new Canvas(frameBitmap);
		Drawable frameDrawable = getResources().getDrawable(drawableRid);
		frameDrawable.setBounds(new Rect(0, 0, width, height));
		frameDrawable.draw(frameCanvas);
		
		frameBitmap = multipleFilter(baseBitmap, frameBitmap, width, height);
		
		return frameBitmap;
	}
	
	private Bitmap multipleFilter(Bitmap baseBitmap, Bitmap frameBitmap, int width, int height) {

		int[] srcPixels = new int[width * height];
		int[] framePixels = new int[width * height];
		
		 // Bitmap から Pixel を取得  
		baseBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height);
		frameBitmap.getPixels(framePixels, 0, width, 0, 0, width, height);
		
		multipleFilter(srcPixels, framePixels, width, height);
		frameBitmap.setPixels(srcPixels, 0, width, 0, 0, width, height);

		return frameBitmap;
	}

}