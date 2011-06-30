package jp.colopl.image;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import jp.colopl.image.exception.ImageReadException;
import jp.colopl.image.exception.ImageResizeException;
import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoCropAsyncTask extends BetterAsyncTask<Void, Void, Void>{
	
	private PhotoCropAsyncTaskDelegate mDelegate;

	public PhotoCropAsyncTask(Context context) {
		super(context);
	}

	@Override
	protected Void doCheckedInBackground(Context context, Void... params)
			throws Exception {
		File photo = ImageUtil.getTempFile(context);								
		
		Bitmap input = null;				
		input = BitmapFactory.decodeFile(photo.getAbsolutePath());
		if (input == null) {
			throw new ImageReadException();
		}
		
		int originalWidth = input.getWidth();
		int originalHeight = input.getHeight();
						
		Bitmap resizedImage = null;
		if (originalWidth > ImageUtil.THUMBNAIL_MAX_SIZE && originalHeight > ImageUtil.THUMBNAIL_MAX_SIZE) { 
			resizedImage = ImageUtil.resizeBitmapByEdge(input, ImageUtil.SCALE_DOWN_SIZE);
			input.recycle();
		} else {
			resizedImage = input;
		}
		
		int newWidth = resizedImage.getWidth();
		int newHeight = resizedImage.getHeight();
		int cropAmount = ImageUtil.SCALE_DOWN_SIZE - ImageUtil.THUMBNAIL_MAX_SIZE;
		int startX, startY;
		if (newWidth > newHeight) {
			startX = cropAmount / 2;
			startY = 0;
		} else {
			startX = 0;
			startY = cropAmount / 2;
		}
		
		// 端を確認するため
		int squareEdge = Math.min(Math.min(newWidth, newHeight), ImageUtil.THUMBNAIL_MAX_SIZE);
		if (startX + squareEdge > resizedImage.getWidth()) {
			throw new ImageResizeException();
		} else if (startY + squareEdge > resizedImage.getHeight()) {
			throw new ImageResizeException();
		}				
		Bitmap squareImage = Bitmap.createBitmap(resizedImage, startX, startY, squareEdge, squareEdge);
		resizedImage.recycle();
		
		// replace this with reflection method when ready
		final int degrees = ImageUtil.getExifRotationDegrees(photo.getAbsolutePath());
		Matrix mat = new Matrix();
        mat.postRotate(degrees);
        
        Bitmap rotatedImage = null;
        if (degrees > 0) {
        	rotatedImage = Bitmap.createBitmap(squareImage, 0, 0, squareImage.getWidth(), squareImage.getHeight(), mat, true);
        	squareImage.recycle();
        } else {
        	rotatedImage = squareImage;
        }

		FileOutputStream out = null;
		boolean saved = false;
		try {
			File tempFile = ImageUtil.getTempFile(context);	
			out = new FileOutputStream(tempFile);
			saved = rotatedImage.compress(Bitmap.CompressFormat.JPEG, ImageUtil.OUTPUT_QUALITY, out);
		} catch (IOException e) {
			// なにもしなくてもいい、outはnull
		} finally {
			if (out != null) { 
				out.close();
			}
		}
		
		rotatedImage.recycle();
		if (!saved) {
			throw new ImageResizeException();
		}

		return null;
	}

	@Override
	protected void handleError(Context arg0, Exception e) {
		mDelegate.photoCropFailure(e);
	}

	public void setDelegate(PhotoCropAsyncTaskDelegate delegate){
		this.mDelegate = delegate;
	}
	
	public PhotoCropAsyncTaskDelegate getDelegate(){
		return mDelegate;
	}

	@Override
	protected void after(Context context, Void result) {
		if (mDelegate != null) {
			mDelegate.photoCropSuccess();
		}
	}	
}
