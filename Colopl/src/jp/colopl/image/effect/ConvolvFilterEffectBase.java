package jp.colopl.image.effect;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.Log;

abstract public class ConvolvFilterEffectBase extends BaseFilterEffect {
	
	public ConvolvFilterEffectBase(Resources res) {
		super(res);
	}

	protected abstract int[] getConvolvMatrix();
	
	@Override
	public Bitmap draw(Bitmap baseBitmap) {
		
		int width = baseBitmap.getWidth();
		int height = baseBitmap.getHeight();

		Bitmap filteredBitmap = drawImpl(baseBitmap, width, height);
		
		return filteredBitmap;
	}
	
	private Bitmap drawImpl(Bitmap baseBitmap, int width, int height) {

		int[] srcPixels = new int[width * height];
		int[] filteredPixels = new int[width * height];
		
		 // Bitmap から Pixel を取得  
		baseBitmap.getPixels(srcPixels, 0, width, 0, 0, width, height);
		
		int convolveMatrix[] = getConvolvMatrix();
		
		convolveOp(srcPixels, filteredPixels, width, height, convolveMatrix, false);

		Bitmap filteredBitmap = Bitmap.createBitmap(filteredPixels, width, height, Bitmap.Config.ARGB_8888);		

		return filteredBitmap;
	}



}