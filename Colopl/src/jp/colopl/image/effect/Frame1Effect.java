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

public class Frame1Effect extends BaseFilterEffect {
	public Frame1Effect(Resources res) {
		super(res);
	}
	
	@Override
	public String getName() {
		return "Frame1";
	}

	@Override
	public Bitmap draw(Bitmap b) {
		return sepiaColorFilter(b);
	}

	public Bitmap sepiaColorFilter(Bitmap bm) {
		
		int width = bm.getWidth();
		int height = bm.getHeight();
		
		Bitmap frameOrg = BitmapFactory.decodeResource(getResources(), R.drawable.frame1);
		Bitmap frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
		Canvas frameCanvas = new Canvas(frameBitmap);
		frameCanvas.drawBitmap(frameOrg, new Rect(0, 0, frameOrg.getWidth(), frameOrg.getHeight()), new Rect(0, 0, width, height), new Paint());
		
		int[] srcPixels = new int[width * height];
		int[] framePixels = new int[width * height];
		
		 // Bitmap から Pixel を取得  
		bm.getPixels(srcPixels, 0, width, 0, 0, width, height);
		frameBitmap.getPixels(framePixels, 0, width, 0, 0, width, height);
		
		multipleFilter(srcPixels, framePixels, width, height);
		frameBitmap.setPixels(srcPixels, 0, width, 0, 0, width, height);

		return frameBitmap;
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