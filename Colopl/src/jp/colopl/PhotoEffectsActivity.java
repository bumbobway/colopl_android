package jp.colopl;

import jp.colopl.util.ImageUtil;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LightingColorFilter;
import android.graphics.Matrix;
import android.graphics.NinePatch;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.NinePatchDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

public class PhotoEffectsActivity extends ColoplActivity implements View.OnClickListener {

	private ImageView imageView;
	private Bitmap bitmap;
	private String imageFilePath;
	private ImageView filterLayer;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.photo_effects);
		
		if (getIntent().getData() != null) {
			imageFilePath = ImageUtil.convertToFilePath(this, getIntent().getData());
		} else {
			imageFilePath = ImageUtil.getTempFile(this.getApplicationContext()).getAbsolutePath();
		}
		
		imageView = (ImageView)findViewById(R.id.picture);
		bitmap = getScaleImage();
		imageView.setImageBitmap(bitmap);
		
		Button okButton = (Button)findViewById(R.id.button_ok);
		okButton.setOnClickListener(this);
		
		Button cancelButton = (Button)findViewById(R.id.button_cancel);
		cancelButton.setOnClickListener(this);
		
		Button button1 = (Button) findViewById(R.id.fx1);
		button1.setOnClickListener(this);

		Button button2 = (Button) findViewById(R.id.fx2);
		button2.setOnClickListener(this);

		Button button3 = (Button) findViewById(R.id.fx3);
		button3.setOnClickListener(this);

		Button button4 = (Button) findViewById(R.id.fx4);
		button4.setOnClickListener(this);

		Button button5 = (Button) findViewById(R.id.fx5);
		button5.setOnClickListener(this);

		Button button6 = (Button) findViewById(R.id.fx6);
		button6.setOnClickListener(this);

		Button button7 = (Button) findViewById(R.id.fx7);
		button7.setOnClickListener(this);

		Button button8 = (Button) findViewById(R.id.fx8);
		button8.setOnClickListener(this);
	}

	@Override
	public void onClick(View v) {
		
		if (v.getId() == R.id.button_ok) {
			finish();
			return;
		}
		else if (v.getId() == R.id.button_cancel) {
			finish();
			return;
		}
		
		
		bitmap = getScaleImage();
		switch (v.getId()) {			
			case R.id.fx1:
				bitmap = greyScaler(bitmap);
				break;
			case R.id.fx2:
				bitmap = yellowizer(bitmap);
				break;
			case R.id.fx3:
				bitmap = greenifier(bitmap);
				break;
			case R.id.fx4:
				bitmap = colorReducer(bitmap);
				break;
			case R.id.fx5:
				bitmap = invertedFilter(bitmap);
				break;
			case R.id.fx6:
				bitmap = neonFilter(bitmap);
				break;
			case R.id.fx7:
				bitmap = woodFilter(bitmap);
				break;
			case R.id.fx8:
				bitmap = goldenFilter(bitmap);
				break;
		}
		
		imageView.setImageBitmap(bitmap);		
	}
		
	private Bitmap getScaleImage() {
		BitmapFactory.Options opts = new BitmapFactory.Options();
		// ファイルを読み込まない
		opts.inJustDecodeBounds = true;
		BitmapFactory.decodeFile(imageFilePath, opts);
		int scaleW = opts.outWidth / 320 + 1;
		int scaleH = opts.outHeight / 480 + 1;
		int scale = Math.max(scaleW, scaleH);
		// ファイルを読み込む
		opts.inJustDecodeBounds = false;
		opts.inSampleSize = scale;
		Bitmap scaledBitmap = BitmapFactory.decodeFile(imageFilePath, opts);
		// 画像回転
		final int degrees = ImageUtil.getExifRotationDegrees(imageFilePath);
		Matrix mat = new Matrix();
        mat.postRotate(degrees);
        Bitmap rotatedImage = null;
        if (degrees > 0) {
        	rotatedImage = Bitmap.createBitmap(scaledBitmap, 0, 0, scaledBitmap.getWidth(), scaledBitmap.getHeight(), mat, true);
        	scaledBitmap.recycle();
        } else {
        	rotatedImage = scaledBitmap;
        }		
		return rotatedImage;
	}
	
	public Bitmap greyScaler(Bitmap b) {    
	     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.ARGB_8888);
	     Canvas c = new Canvas(grayscaleBitmap);
	     Paint p = new Paint();
	     ColorMatrix cm = new ColorMatrix();
	     cm.setSaturation(0);
	     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     
	     NinePatchDrawable npd = getNinePatchDrawable(R.drawable.photo_effects_filter1);
	     npd.setBounds(new Rect(0, 0, grayscaleBitmap.getWidth(), grayscaleBitmap.getHeight()));
	     npd.draw(c);
	     
	     return grayscaleBitmap;
	}

	public Bitmap yellowizer(Bitmap b) {    
	     Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.ARGB_8888);
	     Canvas c = new Canvas(filteredBitmap);
	     Paint p = new Paint();
	     LightingColorFilter filter = new LightingColorFilter(0xFFFF00, 10);
	     p.setColorFilter(filter);
	     c.drawBitmap(b, 0, 0, p);
	     
	     NinePatchDrawable npd = getNinePatchDrawable(R.drawable.photo_effects_filter1);
	     npd.setBounds(new Rect(0, 0, filteredBitmap.getWidth(), filteredBitmap.getHeight()));
	     npd.draw(c);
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

	private NinePatchDrawable getNinePatchDrawable(int resId) {
        Bitmap bitmap = getBitmapUnscaled(resId);
        NinePatch np = new NinePatch(bitmap, bitmap.getNinePatchChunk(), null);
        return new NinePatchDrawable(getResources(), np);
    }
	
    private Bitmap getBitmapUnscaled(int resId) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inDensity = opts.inTargetDensity = getResources().getDisplayMetrics().densityDpi;
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), resId, opts);
        return bitmap;
    }

}
