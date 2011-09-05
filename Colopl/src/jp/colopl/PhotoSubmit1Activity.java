package jp.colopl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import jp.colopl.config.Config;
import jp.colopl.image.PhotoUploadAsyncTask;
import jp.colopl.image.PhotoUploadAsyncTaskDelegate;
import jp.colopl.util.Crypto;
import jp.colopl.util.DialogUtil;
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

public class PhotoSubmit1Activity extends ColoplActivity implements OnClickListener, PhotoUploadAsyncTaskDelegate {

	static final String EXTRA_MAIL_ADDRESS = "mailAddress";

	private String imageFilePath;
	private String mailAddress;
	private Bitmap bitmap;
	private ImageView imageView;
	
	private boolean mFlagToSubmit;
	private String mCaption;
	private String mComment;
	private String mPermission;
	private PhotoUploadAsyncTask photoUploadAsyncTask;
	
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
		
		mFlagToSubmit = false;
		mCaption = null;
		mComment = null;
		mPermission = null;
	}

	@Override
	protected void onStart (){
		super.onStart();
		if( mFlagToSubmit == true ){
			mFlagToSubmit = false;
			File file = prepateToUpload();
			if( file != null ){
				uploadImage(file, mCaption, mComment, mPermission);
			}
		}
	}

	@Override
	protected void onStop() {
		super.onStop();
		if (photoUploadAsyncTask != null) photoUploadAsyncTask.cancel(true);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (bitmap != null ) bitmap.recycle();
	}
	
	@Override
	public void onClick(View v) {
		int id = v.getId();
		if( id == R.id.button_left ){
			finish();
		}
		else if ( id == R.id.button_right ){
			Intent intent = new Intent(this, PhotoSubmit2Activity.class );
			startActivityForResult(intent, ColoplApplication.REQUEST_EDIT_PHOTO_ATTRIBUTE_FOR_SUBMIT);
		}	
	}
	
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data){
		if( resultCode != RESULT_OK ){
			return;
		}
		if( requestCode == ColoplApplication.REQUEST_EDIT_PHOTO_ATTRIBUTE_FOR_SUBMIT ) {
			onActivityResultForSubmit(data);
		}
	}
	
	private void onActivityResultForSubmit(Intent data){
		mCaption = data.getStringExtra(PhotoSubmit2Activity.EXTRA_KEY_CAPTION);
		mComment = data.getStringExtra(PhotoSubmit2Activity.EXTRA_KEY_COMMENT);
		mPermission = data.getStringExtra(PhotoSubmit2Activity.EXTRA_KEY_PERMISSION);
		if( mCaption == null ){
			mCaption = "";
		}
		if( mComment == null ){
			mComment = "";
		}
		if( mPermission == null ){
			mPermission = "";
		}
		mFlagToSubmit = true;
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

	private File prepateToUpload(){
		// フィルのコピー
		File file = ImageUtil.getTempFile(this);
		FileOutputStream out = null;
		try {
			out = new FileOutputStream(file.getAbsolutePath());
			boolean compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
			if (!compressed) {
				DialogUtil.showImageResizeErrorDialog(this);
				return null;
			}
		} catch (IOException e) {
		} finally {
			if (out != null) try { out.close(); } catch (IOException e) {}
		}
		
		if (out == null) {
			DialogUtil.showImageReadErrorDialog(this);
			return null;
		}
		showProgressDialog("画像送信中です...");
		return file;
	}

	private void startPhotoUploadAsyncTask(String postUrl, List<NameValuePair> postData,  List<String> cookies, File croppedImage) {
		photoUploadAsyncTask = new PhotoUploadAsyncTask(this, postUrl, croppedImage, postData, cookies);
		photoUploadAsyncTask.setDelegate(this);
		photoUploadAsyncTask.execute((Void[])null);
	}
	
	private void uploadImage(File file, String caption, String comment, String permission) {
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("mainToken", getConfig().getSession().getSid()));
		postData.add(new BasicNameValuePair("mailAddress", mailAddress));
		postData.add(new BasicNameValuePair("permission", permission));
		postData.add(new BasicNameValuePair("caption", caption));
		postData.add(new BasicNameValuePair("comment", comment));
		List<String> cookies = new ArrayList<String>();
		cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
		cookies.add(getConfig().getAppVersionCookieName() + "=" + getConfig().getVersionCode());
		if (Config.debuggable) {
			long currentTime = System.currentTimeMillis();
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
				cookies.add("_dyhsiuj" + "=" + value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			cookies.add("_yomr" + "=" + String.valueOf(currentTime));
		}
		
//		startPhotoUploadAsyncTask(getConfig().getUrlOfPhotoPost(), postData, cookies, file);
	}


	@Override
	public void photoUploadSuccess() {
		dismissProgressDialog();
		finish();
	}

	@Override
	public void photoUploadFailure() {
		dismissProgressDialog();
		DialogUtil.showImageUploadErrorDialog(this);
	}
	

}
