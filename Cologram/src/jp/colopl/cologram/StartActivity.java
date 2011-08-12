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
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

public class StartActivity extends Activity implements View.OnClickListener{
	
	private ColorMatrix greyNTSC = new ColorMatrix(new float[]{
			0.298912f, 0.586611f, 0.114478f, 0, 0,
			0.298912f, 0.586611f, 0.114478f, 0, 0,
			0.298912f, 0.586611f, 0.114478f, 0, 0,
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
                R.drawable.tucano);
		
		switch (v.getId()) {
		case R.id.button2:
			bm = greyScaler(bm);
			break;
		case R.id.button3:
			bm = yellowizer(bm);
			break;
		case R.id.button4:
			bm = greenifier(bm);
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

	public Bitmap sepiaPhotoFilter(Bitmap b, int alpha) {
		Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas c = new Canvas(filteredBitmap);
		ColorMatrix cm = new ColorMatrix(greyNTSC);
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
	
}