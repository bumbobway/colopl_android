package jp.colopl;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.multipart.FilePart;
import org.apache.commons.httpclient.methods.multipart.MultipartRequestEntity;
import org.apache.commons.httpclient.methods.multipart.Part;
import org.apache.commons.httpclient.methods.multipart.StringPart;
import org.apache.http.ParseException;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Picture;
import android.graphics.Rect;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import jp.colopl.util.HTTP;

public class ScreenshotActivity extends ColoplActivity {
	
	public static final String PictureWidth = "picture_width";
	public static final String PictureHeight = "picture_height";
	public static final String PictureOffset = "picture_offset";
	
	public static void uploadFile(String postURL, String filePath, String mainToken) throws HttpException, IOException{
		HttpClient client = new HttpClient();
		PostMethod post = new PostMethod(postURL);

		String responseURLString = null;

		// リクエストヘッダやパラメータなど、送信の前処理.

		File f = new File(filePath);
		Part [] parts = {
		new FilePart("file", f),
		new StringPart("mainToken", mainToken)
		};

		post.setRequestEntity(
		new MultipartRequestEntity(parts, post.getParams())
		);
		
		client.getHttpConnectionManager().getParams().setConnectionTimeout(5000);

		// リクエストの実行.
		int status;
		status = client.executeMethod(post);
		// レスポンスの表示処理など.
		if (status == HttpStatus.SC_OK) {
			System.out.println("UPLOAD COMPLETE SUCCESSFULLY.");
			byte [] responseBody = post.getResponseBody();
			responseURLString = new String(responseBody);
			
			int i = 1;
			++i;
		}
	}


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
		
		shootSound();
		
		String tokenId = getConfig().getSession().getSid();
		try {
			uploadFile("http://gitter.colopl.jp/c/c/photo/upload", "/sdcard/download/teddy_20bear.gif", tokenId);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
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
