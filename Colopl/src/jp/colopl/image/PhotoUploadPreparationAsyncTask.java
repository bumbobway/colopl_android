package jp.colopl.image;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import jp.colopl.util.DialogUtil;
import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.graphics.Bitmap;
import android.text.style.QuoteSpan;
import android.util.Log;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoUploadPreparationAsyncTask extends BetterAsyncTask<Bitmap, Void, File> {

	private static final String TAG = "PhotoUploadPreparationAsyncTask";
	private static final long MAX_SIZE = 1024 * 1024L;
	private static final long MAX_COMPRESS_TIME = 5;
	private static final int START_QUALITY = 95;
	private static final int MIN_QUALITY = 60;
	
	PhotoUploadPreparationAsyncTaskListener mListener;

	public PhotoUploadPreparationAsyncTask(Context context) {
		super(context);
	}

	@Override
	protected File doCheckedInBackground(Context context, Bitmap... params)
			throws Exception {
		
		super.doCheckedInBackground(context, params);
		
		File file = ImageUtil.getTempFile(context);
		FileOutputStream out = null;
		try {
			int i = 0;
			int quality = 95;
			while(true){
				if( quality < MIN_QUALITY ){
					break;
				}
				out = new FileOutputStream(file.getAbsolutePath());
				boolean compressed = params[0].compress(Bitmap.CompressFormat.JPEG, quality, out);
				if (!compressed) {
					return null;
				}
				long length = file.length();
				if( length < MAX_SIZE ){
					break;
				}
				quality -= 5;
				Log.i(TAG, "file size is " + length +". Next quality is " + quality);
			}
		} catch (IOException e) {
		} finally {
			if (out != null) try { out.close(); } catch (IOException e) {}
		}
		
		if (out == null) {
			return null;
		}
		
		ImageUtil.saveImageInfo(context, file);

		return file;
	}

	
	@Override
	protected void handleError(Context arg0, Exception e) {
		if (mListener != null) {
			mListener.photoPrepFailure();
		}
	}

	public void setListener(PhotoUploadPreparationAsyncTaskListener listener){
		this.mListener = listener;
	}
	
	public PhotoUploadPreparationAsyncTaskListener getListener(){
		return mListener;
	}

	@Override
	protected void after(Context context, File result) {
		if (isCancelled()) {
			return;
		}
		if (mListener != null) {
			
			if (result == null) {
				mListener.photoPrepFailure();
			}
			else{
				mListener.photoPrepSuccess(result);
			}
		}
	}
}
