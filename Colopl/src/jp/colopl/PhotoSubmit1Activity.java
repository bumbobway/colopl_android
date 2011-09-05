package jp.colopl;

import jp.colopl.util.ImageUtil;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager.LayoutParams;
import android.widget.Button;
import android.widget.ImageView;

public class PhotoSubmit1Activity extends ColoplActivity implements OnClickListener {

	static final String EXTRA_MAIL_ADDRESS = "mailAddress";

	private String imageFilePath;
	private String mailAddress;
	private Bitmap bitmap;
	private ImageView imageView;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.photo_submit1);
		
		if (getIntent().getData() != null) {
			// 初代 Experia は getIntent().getData() は content:// が入っているので、convertToFilePath 内部の query で そこのファイルパスを取得する
			// Experia Arc は getIntent().getData() は file://mnt/sdcard/jp.colopl/image.jpeg が入っていて
			//   convertToFilePath 内部での query が失敗し、 Cursor が null になるので imageFilePath も null が帰る。
			imageFilePath = ImageUtil.convertToFilePath(this, getIntent().getData());
		}
		if( imageFilePath == null ) {
			imageFilePath = ImageUtil.getTempFile(this.getApplicationContext()).getAbsolutePath();
		}
		mailAddress = getIntent().getExtras().getString(EXTRA_MAIL_ADDRESS);
		imageView = (ImageView)findViewById(R.id.picture);
		bitmap = getScaleImage();
		imageView.setImageBitmap(bitmap);
		
		Button backButton = (Button) findViewById(R.id.button_left);
		backButton.setOnClickListener(this);

		Button nextButton = (Button) findViewById(R.id.button_right);
		nextButton.setOnClickListener(this);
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


	@Override
	public void onClick(View v) {
		int id = v.getId();
		if( id == R.id.button_left ){
			finish();
		}
		else if ( id == R.id.button_right ){
/*
			Intent intent = new Intent(this, PhotoSubmit2Activity.class );
			startActivityForResult(intent, ColoplApplication.REQUEST_EDIT_PHOTO_ATTRIBUTE_FOR_SUBMIT);
*/
		}
		
	}
}
