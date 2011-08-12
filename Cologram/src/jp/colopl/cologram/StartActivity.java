package jp.colopl.cologram;

import jp.colopl.cologram.filter.ColorDodgeFilter;
import jp.colopl.cologram.filter.Filter;
import jp.colopl.cologram.filter.MultipleFilter;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.EmbossMaskFilter;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.FloatMath;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

public class StartActivity extends Activity implements View.OnClickListener{
	
	private final float LUMR = 0.3086f;
	private final float LUMG = 0.6094f;
	private final float LUMB = 0.0820f;

	/*
	private final float LUMR = 0.298912f;
	private final float LUMG = 0.586611f;
	private final float LUMB = 0.114478f;
	*/
	
	private final ColorMatrix GREY_NTSC = new ColorMatrix(new float[]{
			LUMR, LUMG, LUMB, 0, 0,
			LUMR, LUMG, LUMB, 0, 0,
			LUMR, LUMG, LUMB, 0, 0,
			0, 0, 0, 1, 0
	});
	
    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        
        Button button1 = (Button) findViewById(R.id.button1);
        button1.setOnClickListener(this);

        Button button2 = (Button) findViewById(R.id.button2);
        button2.setOnClickListener(this);

        Button button3 = (Button) findViewById(R.id.button3);
        button3.setOnClickListener(this);

        Button button4 = (Button) findViewById(R.id.button4);
        button4.setOnClickListener(this);

        Button button5 = (Button) findViewById(R.id.button5);
        button5.setOnClickListener(this);

        Button button6 = (Button) findViewById(R.id.button6);
        button6.setOnClickListener(this);
   
        Button button7 = (Button) findViewById(R.id.button7);
        button7.setOnClickListener(this);
        
        Button button8 = (Button) findViewById(R.id.button8);
        button8.setOnClickListener(this);
        
        Button button9 = (Button) findViewById(R.id.button9);
        button9.setOnClickListener(this);
        
        Button button10 = (Button) findViewById(R.id.button10);
        button10.setOnClickListener(this);
        
        Button button11 = (Button) findViewById(R.id.button11);
        button11.setOnClickListener(this);
        
        Button button12 = (Button) findViewById(R.id.button12);
        button12.setOnClickListener(this);
        
        Button button13 = (Button) findViewById(R.id.button13);
        button13.setOnClickListener(this);        

        Button button14 = (Button) findViewById(R.id.button14);
        button14.setOnClickListener(this);        

        Button buttonF1 = (Button) findViewById(R.id.button_frame1);
        buttonF1.setOnClickListener(this);        

        Button buttonF2 = (Button) findViewById(R.id.button_frame2);
        buttonF2.setOnClickListener(this);        

    }

	@Override
	public void onClick(View v) {
		
		Bitmap bm = BitmapFactory.decodeResource(getApplicationContext().getResources(),
                R.drawable.yoshioka);
		
		switch (v.getId()) {
		case R.id.button2:
			bm = greyScaler(bm);
			break;
		case R.id.button3:
//			bm = yellowizer(bm);
			bm = sepiaPhotoFilter(bm);
			break;
		case R.id.button4:
//			bm = greenifier(bm);
			bm = sepiaColorFilter(bm);
			break;
		case R.id.button5:
			bm = colorReducer(bm);
			break;
		case R.id.button6:
			bm = neonFilter(bm);
			break;
		case R.id.button7:
			bm = woodFilter(bm);
			break;
		case R.id.button8:
			bm = invertedFilter(bm);
			break;
		case R.id.button9:
			bm = goldenFilter(bm);
			break;
		case R.id.button10:
			bm = purpleHazeFilter(bm);
			break;
		case R.id.button11:
			bm = pinkFilter(bm);
			break;
		case R.id.button12:
			bm = highContrast(bm);
			break;
		case R.id.button13:
			bm = sepiaFilter(bm);
			break;
		case R.id.button14:
			bm = fadedColorFilter(bm);
			break;
		case R.id.button_frame1:
			bm = filter1Layerd(bm);
			break;
		case R.id.button_frame2:
			bm = filter2Layerd(bm);
			break;
		}
		
		ImageView iv = (ImageView) findViewById(R.id.imageView1);
		iv.setImageBitmap(bm);
	}	
	
	// 乗算
	private Bitmap filter1Layerd(Bitmap bm) {
		// リソースから Bitmap を取得
		Bitmap frameBm = BitmapFactory.decodeResource(getResources(), R.drawable.frame1);  
		return filter(bm, frameBm, new MultipleFilter());
	}
	
	// 覆い焼き
	private Bitmap filter2Layerd(Bitmap bm) {
		// リソースから Bitmap を取得
		Bitmap frameBm = BitmapFactory.decodeResource(getResources(), R.drawable.frame1);  
		return filter(bm, frameBm, new ColorDodgeFilter());
	}
	
	private Bitmap filter(Bitmap srcBm, Bitmap frameBm, Filter filterLogic){

		// もし編集不可なら、編集可能な Bitmap を複製  
		if (!frameBm.isMutable()) {  
			frameBm = frameBm.copy(Bitmap.Config.ARGB_8888, true);  
		}  
		
		int width = frameBm.getWidth();  
		int height = frameBm.getHeight();  
		int[] srcPixels = new int[width * height];
		int[] framePixels = new int[width * height];

		// Bitmap から Pixel を取得  
		srcBm.getPixels(srcPixels, 0, width, 0, 0, width, height);
		frameBm.getPixels(framePixels, 0, width, 0, 0, width, height);

		filterLogic.filter(srcPixels, framePixels, width, height);

		// Bitmap に Pixel を設定  
		frameBm.setPixels(srcPixels, 0, width, 0, 0, width, height);
		return frameBm;
	}

	public Bitmap greyScaler(Bitmap b) {    
	     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(grayscaleBitmap);
	     Paint p = new Paint();
	     ColorMatrix cm = new ColorMatrix();
	     cm.setSaturation(0);
	     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return grayscaleBitmap;
	}

	public Bitmap yellowizer(Bitmap b) {    
	     Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(filteredBitmap);
	     Paint p = new Paint();
	     LightingColorFilter filter = new LightingColorFilter(0xFFFF00, 10);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return filteredBitmap;
	}	

	public Bitmap greenifier(Bitmap b) {    
	     Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(filteredBitmap);
	     Paint p = new Paint();
	     LightingColorFilter filter = new LightingColorFilter(0x00EE00, 50);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return filteredBitmap;
	}	
	
	public Bitmap colorReducer(Bitmap b) {    
	     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.ARGB_4444);
	     Canvas c = new Canvas(grayscaleBitmap);
	     Paint p = new Paint();
	     ColorMatrix cm = new ColorMatrix();
	     cm.setSaturation(1);
	     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return grayscaleBitmap;
	}

	public Bitmap neonFilter(Bitmap b) {    
	     Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(filteredBitmap);
	     Paint p = new Paint();
	     LightingColorFilter filter = new LightingColorFilter(0xFFFF00, 255);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return filteredBitmap;
	}	

	public Bitmap woodFilter(Bitmap b) {    
	     Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
	     Canvas c = new Canvas(filteredBitmap);
	     Paint p = new Paint();
	     LightingColorFilter filter = new LightingColorFilter(0xDEB887, 1);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     return filteredBitmap;
	}	
	
	public Bitmap invertedFilter(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
        float[] matrix = { 
        -1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 
        0.0f, -1.0f, 0.0f, 1.0f, 0.0f, 
        0.0f, 0.0f, -1.0f, 1.0f, 0.0f, 
        0.0f, 0.0f, 0.0f, 1.0f, 0.0f 
        }; 
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix))); 
        c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}
	
	public Bitmap goldenFilter(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
        float[] matrix = { 
        -1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 
        0.0f, -1.0f, 0.0f, 1.0f, 0.0f, 
        0.0f, 0.0f, -1.0f, 0.0f, 0.0f, 
        0.0f, 0.0f, 0.0f, 1.0f, 0.0f 
        }; 
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix))); 
        c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}
	
	public Bitmap purpleHazeFilter(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
        float[] matrix = { 
        -1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 
        0.0f, -1.0f, 0.0f, 0.0f, 0.0f, 
        0.0f, 0.0f, -1.0f, 1.0f, 0.0f, 
        0.0f, 0.0f, 0.0f, 1.0f, 0.0f 
        }; 
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix))); 
        c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}
	
	public Bitmap pinkFilter(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
        float[] matrix = { 
        1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 
        0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 
        0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 
        0.0f, 0.0f, 0.0f, 1.0f, 0.0f 
        }; 
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix))); 
        c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}
	
	public Bitmap highContrast(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
        float[] matrix = { 
                2.0f, 1.0f, 0.0f, 0.0f, 0.0f, 
                0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 
                0.0f, 0.0f, 2.0f, 0.0f, 0.0f, 
                0.0f, 0.0f, 0.0f, 1.0f, 0.0f 
                }; 
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix))); 
        c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}

	public Bitmap sepiaFilter(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
        float[] matrix = { 
                1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 
                0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 
                0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 
                0.0f, 0.0f, 0.0f, 1.0f, 0.0f
                }; 
        ColorMatrix cm = new ColorMatrix(matrix);
        cm.setRotate(1, 45);
		BlurMaskFilter maskFilter = new BlurMaskFilter(100, BlurMaskFilter.Blur.NORMAL);
		p.setMaskFilter(maskFilter);        
        p.setColorFilter(new ColorMatrixColorFilter(cm)); 
        c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}
	
	public Bitmap fadedColorFilter(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap); 
		Paint p = new Paint(); 
        float[] matrix = { 
        1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 
        0.0f, 0.8f, 0.0f, 0.0f, 0.0f, 
        0.0f, 0.0f, 0.5f, 0.0f, 0.0f, 
        0.0f, 0.0f, 0.0f, .5f, 0.0f 
        }; 
        p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix))); 
        c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}

	
	public Bitmap expFilter(Bitmap b) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.ARGB_8888);
	Canvas c = new Canvas(filteredBitmap); 
	Paint p = new Paint(); 
    float[] matrix = { 
            2.0f, 0.0f, 0.0f, 0.0f, 0.0f, 
            0.5f, 1.0f, 0.0f, 0.0f, 0.0f, 
            0.5f, 0.0f, 1.0f, 0.0f, 0.0f, 
            0.0f, 0.0f, 0.0f, 1.0f, 0.0f
            }; 
    ColorMatrix cm = new ColorMatrix(matrix);
    cm.setRotate(1, 45);
	BlurMaskFilter maskFilter = new BlurMaskFilter(100, BlurMaskFilter.Blur.NORMAL);
	p.setMaskFilter(maskFilter);        
    p.setColorFilter(new ColorMatrixColorFilter(cm)); 
    c.drawBitmap(b, 0, 0, p);
        
        return filteredBitmap;
	}

	public Bitmap sepiaPhotoFilter(Bitmap bm) {
		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(),
	            bm.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);
		ColorMatrix cm = new ColorMatrix(GREY_NTSC);
		ColorMatrix cm1 = sepiaMatrix(30);
		cm.postConcat( cm1 );
		Paint p = new Paint(); 
		p.setColorFilter(new ColorMatrixColorFilter(cm)); 
		c.drawBitmap(bm, 0, 0, p);

		return filteredBitmap;
	}
	
	public Bitmap sepiaColorFilter(Bitmap bm) {
		Bitmap filteredBitmap = Bitmap.createBitmap(bm.getWidth(),
	            bm.getHeight(), Bitmap.Config.ARGB_8888);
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
	
	public Bitmap sepiaFilter(Bitmap b, int alpha) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);
		ColorMatrix cm = new ColorMatrix(GREY_NTSC);
		ColorMatrix cm1 = sepiaMatrix(alpha);
		cm.postConcat( cm1 );
		Paint p = new Paint(); 
		p.setColorFilter(new ColorMatrixColorFilter(cm)); 
		c.drawBitmap(b, 0, 0, p);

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

	
	/// REF. contrast 以外は http://gskinner.com/blog/archives/2007/12/colormatrix_cla.html を参考。
	//       contrast は http://snippets.dzone.com/posts/show/10133 を参考。
	
	public ColorMatrix adjustColor(ColorMatrix cm, int brightness, int contrast, int saturation, int hue) {
		cm = adjustHue(cm, hue);
		cm = adjustContrast(cm, contrast);
		cm = adjustBrightness(cm, brightness);
		cm = adjustSaturation(cm, saturation);
		return cm;
	}

	
	// -100 < value < 100
	private ColorMatrix adjustBrightness(ColorMatrix cm, float value) {
		cm.postConcat(new ColorMatrix(new float[]{
			1,0,0,0,value,
			0,1,0,0,value,
			0,0,1,0,value,
			0,0,0,1,0,
		}));
		return cm;
	}

	public ColorMatrix adjustContrast(ColorMatrix cm, int value) {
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
	private ColorMatrix adjustSaturation(ColorMatrix cm, int saturation){
		float s = saturation/100.f + 1;
		ColorMatrix sm = new ColorMatrix();
		sm.setSaturation(s);
		cm.postConcat(sm);
		return cm;
	}
	
	// -180 < rot <= 180
	private ColorMatrix adjustHue(ColorMatrix cm, int rot){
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

}