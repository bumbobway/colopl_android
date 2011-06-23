package jp.colopl.image;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoCropAsyncTask extends BetterAsyncTask<Void, Void, PhotoUploadStatusCode.Error>{
	
	PhotoCropAsyncTaskDelegate delegate;

	public PhotoCropAsyncTask(Context context) {
		super(context);
	}

	@Override
	protected PhotoUploadStatusCode.Error doCheckedInBackground(Context context, Void... params)
			throws Exception {
		File photo = ImageUtil.getTempFile(context);								
		
		Bitmap input = null;				
		input = BitmapFactory.decodeFile(photo.getAbsolutePath());
		if (input == null) {
			return PhotoUploadStatusCode.Error.READ_ERROR;
		}
		
		int originalWidth = input.getWidth();
		int originalHeight = input.getHeight();
						
		Bitmap resizedImage = null;
		if (originalWidth > ImageUtil.ThumbnailMaxEdge && originalHeight > ImageUtil.ThumbnailMaxEdge) { 
			resizedImage = ImageUtil.resizeBitmapByEdge(input, ImageUtil.ScaleDownSize);
			input.recycle();
		} else {
			resizedImage = input;
		}
		
		int newWidth = resizedImage.getWidth();
		int newHeight = resizedImage.getHeight();
		int cropAmount = ImageUtil.ScaleDownSize - ImageUtil.ThumbnailMaxEdge;
		int startX, startY;
		if (newWidth > newHeight) {
			startX = cropAmount / 2;
			startY = 0;
		} else {
			startX = 0;
			startY = cropAmount / 2;
		}
		
		// 端を確認するため
		int squareEdge = Math.min(Math.min(newWidth, newHeight), ImageUtil.ThumbnailMaxEdge);
		if (startX + squareEdge > resizedImage.getWidth()) {
			return PhotoUploadStatusCode.Error.RESIZE_ERROR;
		} else if (startY + squareEdge > resizedImage.getHeight()) {
			return PhotoUploadStatusCode.Error.RESIZE_ERROR;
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
			saved = rotatedImage.compress(Bitmap.CompressFormat.JPEG, ImageUtil.OutputQuality, out);
		} catch (IOException e) {
			// なにもしなくてもいい、outはnull
		} finally {
			if (out != null) { 
				out.close();
			}
		}
		
		rotatedImage.recycle();
		if (!saved) {
			return PhotoUploadStatusCode.Error.RESIZE_ERROR;
		}

		return PhotoUploadStatusCode.Error.NONE;
	}

	@Override
	protected void handleError(Context arg0, Exception arg1) {
		delegate.photoCropFailure(PhotoUploadStatusCode.Error.READ_ERROR);
	}

	public void setDelegate(PhotoCropAsyncTaskDelegate delegate){
		this.delegate = delegate;
	}
	
	public PhotoCropAsyncTaskDelegate getDelegate(){
		return delegate;
	}

	@Override
	protected void after(Context context, PhotoUploadStatusCode.Error result) {
		if (delegate != null) {
			if (result == PhotoUploadStatusCode.Error.NONE)
				delegate.photoCropSuccess();
			else
				delegate.photoCropFailure(result);
		}
	}	
}
