package jp.colopl.image.effect;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.util.Log;

abstract public class BaseFilterEffect implements FilterEffect {
	
	protected static final float LUMR = 0.3086f;
	protected static final float LUMG = 0.6094f;
	protected static final float LUMB = 0.0820f;

	/*
	protected static final float LUMR = 0.298912f;
	protected static final float LUMG = 0.586611f;
	protected static final float LUMB = 0.114478f;
	*/
	
	protected static final ColorMatrix GREY_NTSC = new ColorMatrix(new float[]{
			LUMR, LUMG, LUMB, 0, 0,
			LUMR, LUMG, LUMB, 0, 0,
			LUMR, LUMG, LUMB, 0, 0,
			0, 0, 0, 1, 0
	});
	
	Resources mRes;
	
	BaseFilterEffect(Resources res) {
		this.mRes = res;
	}
	
	protected Resources getResources() {
		return mRes;
	}
	
	public String getName() {
		return new String();
	}

	@Override 
	public Bitmap drawForThumbnail(Bitmap b){
		return draw(b);
	}
	
	// 新しいフィルタを追加する時の effectClassList に追加すれば OK
	@SuppressWarnings("unchecked")
	public static Class<? extends BaseFilterEffect>[] getFilterClassList() {
		return new Class[]{
				OriginalEffect.class, WhiteFrameEffect.class, Frame1Effect.class, Frame2Effect.class,NewSepiaEffect.class, ForFoodEffect.class, ForSceneEffect.class, BlackAndWhiteEffect.class, 
				GoldenEffect.class, NegafilterEffect.class 
				//SepiaEffect.class, OldEffect.class, ColdEffect.class, DarkEffect.class,
				// GreyEffect.class, WoodEffect.class,  DarkPinkEffect.class, DarkGreenEffect.class, 
				// NeonEffect.class, YelloEffect.class 
		};
	}
	
	/// REF. contrast 以外は http://gskinner.com/blog/archives/2007/12/colormatrix_cla.html を参考。
	//       contrast は http://snippets.dzone.com/posts/show/10133 を参考。
	
	protected ColorMatrix adjustColor(ColorMatrix cm, int brightness, int contrast, int saturation, int hue) {
		cm = adjustHue(cm, hue);
		cm = adjustContrast(cm, contrast);
		cm = adjustBrightness(cm, brightness);
		cm = adjustSaturation(cm, saturation);
		return cm;
	}

	
	// -100 < value < 100
	protected ColorMatrix adjustBrightness(ColorMatrix cm, float value) {
		cm.postConcat(new ColorMatrix(new float[]{
			1,0,0,0,value,
			0,1,0,0,value,
			0,0,1,0,value,
			0,0,0,1,0,
		}));
		return cm;
	}

	protected ColorMatrix adjustContrast(ColorMatrix cm, int value) {
		if( value < -100 || value > 100 ){
			return cm;
		}
	    float scale = value/100f + 1.f;
	    float translate = (-.5f * scale + .5f) * 255.f;
	    float[] array = new float[] {
	        scale, 0, 0, 0, translate,
	        0, scale, 0, 0, translate,
	        0, 0, scale, 0, translate,
	        0, 0, 0, 1, 0};
	    cm.postConcat(new ColorMatrix(array));
	    return cm;
	}
	
	// saturation -100(grey) ... 0(identical) ... 100
	protected ColorMatrix adjustSaturation(ColorMatrix cm, int saturation){
		float s = saturation/100.f + 1;
		ColorMatrix sm = new ColorMatrix();
		sm.setSaturation(s);
		cm.postConcat(sm);
		return cm;
	}
	
	// -180 < rot <= 180
	protected ColorMatrix adjustHue(ColorMatrix cm, int rot){
		float lumR = 0.213f;
		float lumG = 0.715f;
		float lumB = 0.072f;

		double radians = (rot * Math.PI / 180);

		float cos = (float) Math.cos(radians);
		float sin = (float) Math.sin(radians);

		cm.postConcat(new ColorMatrix(new float[]{
				lumR + cos * (1 - lumR) + sin * -lumR      , lumG + cos * -lumG      + sin * -lumG, lumB + cos * -lumB      + sin * (1 - lumB), 0, 0,
				lumR + cos * -lumR      + sin * 0.143f      , lumG + cos * (1 - lumG) + sin * 0.140f, lumB + cos * -lumB      + sin * -0.283f    , 0, 0,
				lumR + cos * -lumR      + sin * -(1 - lumR), lumG + cos * -lumG      + sin * lumG , lumB + cos * (1 - lumB) + sin * lumB      , 0, 0,
				0, 0, 0, 1, 0
		}));
		return cm;

	}
	
	
	// alpha 0...100
	protected ColorMatrix sepiaMatrix(int alpha){
		ColorMatrix cm = new ColorMatrix();
		cm = adjustColor(cm, 10, 70, -35, 9);

		int a = alpha;
		float sepiaR = 221.f;
		float sepiaG = 193.f;
		float sepiaB = 84.f;
		float r = (sepiaR - 255) * a / 255 / 100 + 1;
		float g = (sepiaG - 255) * a / 255 / 100 + 1 ;
		float b = (sepiaB - 255) * a / 255 / 100 + 1;
		ColorMatrix cm1 = new ColorMatrix(new float[]{
			r, 0, 0, 0, 0,
			0, g, 0, 0, 0,
			0, 0, b, 0, 0,
			0, 0, 0, 1, 0
		});
		cm.postConcat( cm1 );
		return cm;
	}
	
	public void multipleFilter(int[] targetPixels, int[] layeredPixels, int width, int height) {
		// Pixel 操作部分  
		for (int y = 0; y < height; y++) {   
			int offset = y * width;
			for (int x = 0; x < width; x++) {
				int idx = x + offset;
				int src = targetPixels[idx];
				int frm = layeredPixels[idx];
				targetPixels[idx] = Color.argb(
						Color.alpha(src),
						Color.red(src)   * Color.red(frm) / 255,
						Color.green(src) * Color.green(frm) / 255,
						Color.blue(src) * Color.blue(frm) / 255 
				);  
			}   
		}
	}
	
	
}

