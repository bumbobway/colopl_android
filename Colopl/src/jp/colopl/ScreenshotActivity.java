package jp.colopl;

import java.io.IOException;

import jp.colopl.util.HTTPMultiPart;

import org.apache.http.ParseException;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Picture;
import android.graphics.Rect;
import android.graphics.RectF;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;

public class ScreenshotActivity extends ColoplActivity {
	
	public static final String PictureWidth = "picture_width";
	public static final String PictureHeight = "picture_height";
	public static final String PictureOffset = "picture_offset";
	
	private static String uploadUrl = "http://gitter.colopl.jp/c/c/photo/upload";
	private static String filePath = "/sdcard/download/teddy_20bear.gif";
	

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		setContentView(R.layout.screenshot);
		
		int width = getIntent().getExtras().getInt(ScreenshotActivity.PictureWidth);
		int height = getIntent().getExtras().getInt(ScreenshotActivity.PictureHeight);
		int offset = getIntent().getExtras().getInt(ScreenshotActivity.PictureOffset);
		
		Picture p = ((ColoplApplication) getApplication()).screenShot;
		Bitmap bSrc = Bitmap.createBitmap( p.getWidth(), p.getHeight(), Bitmap.Config.ARGB_8888);
		Canvas cSrc = new Canvas(bSrc);
	    p.draw(cSrc);  

	    Bitmap bDst = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
		ImageView viewBitmap = (ImageView)findViewById(R.id.screenshot);
		
		Rect rSrc = new Rect(0, offset / 2, width, offset / 2 + height);
		Rect rDst = new Rect(0, 0, width, height);
		Canvas cDst = new Canvas(bDst);
		cDst.drawBitmap(bSrc, rSrc, rDst, null);
		viewBitmap.setImageBitmap(bDst);
		bSrc.recycle();
		
//		ImageView viewBitmap = (ImageView)findViewById(R.id.screenshot);
//		
//		
//		Matrix m = new Matrix();
//		RectF drawableRect = new RectF(0, 0, p.getWidth(), p.getHeight());
//		RectF viewRect = new RectF(0, 0, width, height);
//		m.setRectToRect(drawableRect, viewRect, Matrix.ScaleToFit.START);
//		viewBitmap.setImageBitmap(bSrc);
//		viewBitmap.setImageMatrix(m);
//		viewBitmap.setScaleType(ScaleType.MATRIX);
		
		shootSound();
		
//		sendPhoto();
	}

	private void sendPhoto() {
		/*
		String tokenId = getConfig().getSession().getSid();
		try {
			// use cookies when this is working
			HTTPMultiPart.uploadFile(uploadUrl, filePath, tokenId, null);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}*/
	}
	
	private void shootSound() {
	    AudioManager meng = (AudioManager)getSystemService(Context.AUDIO_SERVICE);
	    int volume = meng.getStreamVolume(AudioManager.STREAM_NOTIFICATION);
	    
	    if (volume != 0) {
	    	MediaPlayer cameraSound = MediaPlayer.create(this, Uri.parse("file:///system/media/audio/ui/camera_click.ogg"));
	    	cameraSound.start();
	    }
	}

}
