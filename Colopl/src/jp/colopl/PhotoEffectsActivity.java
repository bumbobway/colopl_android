package jp.colopl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jp.colopl.util.DialogUtil;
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
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import jp.colopl.view.EffectButton;
import jp.colopl.view.EffectButtonContainer;
import jp.colopl.view.ObservableHorizontalScrollView;

public class PhotoEffectsActivity extends ColoplActivity implements View.OnClickListener {

	private ImageView imageView;
	private String imageFilePath;
	private ObservableHorizontalScrollView scrollView;
	int selectedFilter = 0;
	

	private final int BASE_FILTER_ID = 0xC010C010;	//　コロコロ :)
	private final int PREVIEW_MAX_EDGE = 200;
	
	private List<Filter> filterOps = new ArrayList<Filter>();
	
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
		
		// とりあえず、小さい方を使います。
		Bitmap fullSize = getFullImage();
		imageView.setImageBitmap(getPreviewImage(fullSize));
		
		Button okButton = (Button)findViewById(R.id.button_ok);
		okButton.setOnClickListener(this);
		
		Button cancelButton = (Button)findViewById(R.id.button_cancel);
		cancelButton.setOnClickListener(this);
		
		filterOps.add(new Filter("Original", new NoEffect()));
		filterOps.add(new Filter("B&W", new BlackAndWhiteEffect()));
		filterOps.add(new Filter("Gold", new GoldenEffect()));
		filterOps.add(new Filter("Green", new GreenEffect()));
		filterOps.add(new Filter("Grey", new GreyScalerEffect()));
		filterOps.add(new Filter("Invert", new InvertedEffect()));
		filterOps.add(new Filter("Neon", new NeonEffect()));
		filterOps.add(new Filter("Wood", new WoodEffect()));
		filterOps.add(new Filter("Yello", new YellowizerEffect()));
		
		// create asynctask here to create the button effects

		int filterId = BASE_FILTER_ID;
		LinearLayout layout = (LinearLayout) findViewById(R.id.effectsLayout);
		for (Filter f : filterOps) {
			Bitmap after = f.drawFilter(fullSize);
			Bitmap thumb = ImageUtil.resizeBitmapByEdge(after, PREVIEW_MAX_EDGE);
			after.recycle();
			addEffectsButton(layout, thumb, f.getDisplayName(), filterId++);
		}
	}
	
	private void addEffectsButton(LinearLayout layout, Bitmap b, String name, int id) {
		EffectButtonContainer button = new EffectButtonContainer(PhotoEffectsActivity.this, name, b, id);
		button.setLayoutParams(new FrameLayout.LayoutParams(b.getWidth(), b.getHeight()));
		button.setPadding(2, 2, 2, 10);
		button.setOnClickListener(PhotoEffectsActivity.this);
		layout.addView(button);
	}
	
	private void saveImage() {
		
		FileOutputStream out = null;
		try {
			
			Bitmap convert = filterOps.get(selectedFilter).mEffect.draw(getFullImage());
			out = new FileOutputStream(ImageUtil.getTempFile(this.getApplicationContext()).getAbsolutePath());
			boolean compressed = convert.compress(Bitmap.CompressFormat.JPEG, ImageUtil.OUTPUT_QUALITY, out);
			if (!compressed) {
				DialogUtil.showImageResizeErrorDialog(this);
				return;
			}
		} catch (IOException e) {
			//
		} finally {
			if (out != null) try { out.close(); } catch (IOException e) {}
		}
	}

	@Override
	public void onClick(View v) {
		
		if (v.getId() == R.id.button_ok) {
			saveImage();
			finish();
			return;
		}
		else if (v.getId() == R.id.button_cancel) {
			finish();
			return;
		}	
		
		selectedFilter = ((EffectButton)v).getEffectId() - BASE_FILTER_ID;
		Bitmap after = filterOps.get(selectedFilter).mEffect.draw(getFullImage());
		imageView.setImageBitmap(getPreviewImage(after));
		after.recycle();
	}
		
	private Bitmap getPreviewImage(Bitmap bm)  {
		int scaleW = bm.getWidth() / 320 + 1;
		int scaleH = bm.getHeight() / 480 + 1;
		
		int scale = Math.max(scaleW, scaleH);
		Bitmap scaledImage = Bitmap.createBitmap(bm, 0, 0, bm.getWidth(), bm.getHeight(), null, true);
		return scaledImage;
	}
	
	private Bitmap getFullImage() {
		Bitmap imageFile = BitmapFactory.decodeFile(imageFilePath);
		// 画像回転
		final int degrees = ImageUtil.getExifRotationDegrees(imageFilePath);
		Matrix mat = new Matrix();
        mat.postRotate(degrees);
        Bitmap rotatedImage = null;
        if (degrees > 0) {
        	rotatedImage = Bitmap.createBitmap(imageFile, 0, 0, imageFile.getWidth(), imageFile.getHeight(), mat, true);
        	imageFile.recycle();
        } else {
        	rotatedImage = imageFile;
        }		
		return rotatedImage;
	}
	
	public interface FilterEffect {
		public Bitmap draw(Bitmap b);
	}
	
	abstract public class BaseFilterEffect implements FilterEffect {
	}
	
	public class Filter {
		private String mDisplayName;
		
		private FilterEffect mEffect;
		
		public Filter(String name, FilterEffect effect) {
			mDisplayName = name;
			mEffect = effect;
		}
		
		public String getDisplayName() {
			return mDisplayName;
		}
		
		protected Bitmap drawFilter(Bitmap b) {
			return mEffect.draw(b);
		}
	}
	
	public class NoEffect extends BaseFilterEffect {
		
		@Override
		public Bitmap draw(Bitmap b) {
			return b;
		}
	}
	
	public class BlackAndWhiteEffect extends BaseFilterEffect {
		
		@Override
		public Bitmap draw(Bitmap b) {    
		     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.RGB_565);
		     Canvas c = new Canvas(grayscaleBitmap);
		     Paint p = new Paint();
		     ColorMatrix cm = new ColorMatrix();
		     cm.setSaturation(0);
		     ColorMatrixColorFilter filter = new ColorMatrixColorFilter(cm);
			c.drawBitmap(b, 0, 0, p);	     
		    
			return grayscaleBitmap;
		}
	}
	
	public class GreyScalerEffect extends BaseFilterEffect {
		
		@Override
		public Bitmap draw(Bitmap b) {    
		     Bitmap grayscaleBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.RGB_565);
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
	}

		
	public class YellowizerEffect extends BaseFilterEffect {
		@Override
		public Bitmap draw(Bitmap b) {    
			Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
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
	}	

	public class GreenEffect extends BaseFilterEffect {
		@Override
		public Bitmap draw(Bitmap b) {
			Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
	            b.getHeight(), Bitmap.Config.RGB_565);
		     Canvas c = new Canvas(filteredBitmap);
		     Paint p = new Paint();
		     LightingColorFilter filter = new LightingColorFilter(0x00EE00, 50);
		     p.setColorFilter(filter);
		     c.drawBitmap(b, 0, 0, p);
		     return filteredBitmap;
		}
	}	
	
	public class ColorReducerEffect extends BaseFilterEffect {
		@Override
		public Bitmap draw(Bitmap b) {    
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
	}

	public class NeonEffect extends BaseFilterEffect {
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

	public class WoodEffect extends BaseFilterEffect {
		@Override
		public Bitmap draw(Bitmap b) {    
		     Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
		            b.getHeight(), Bitmap.Config.RGB_565);
		     Canvas c = new Canvas(filteredBitmap);
		     Paint p = new Paint();
		     LightingColorFilter filter = new LightingColorFilter(0xDEB887, 1);
		     p.setColorFilter(filter);
		     c.drawBitmap(b, 0, 0, p);
		     return filteredBitmap;
		}	
	}
	
	public class InvertedEffect extends BaseFilterEffect {
		@Override
		public Bitmap draw(Bitmap b) {
			Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
			            b.getHeight(), Bitmap.Config.RGB_565);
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
	}
	
	public class GoldenEffect extends BaseFilterEffect {
		@Override
		public Bitmap draw(Bitmap b) {
			Bitmap filteredBitmap = Bitmap.createBitmap(b.getWidth(),
			            b.getHeight(), Bitmap.Config.RGB_565);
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
	