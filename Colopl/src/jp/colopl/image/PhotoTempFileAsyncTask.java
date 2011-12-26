package jp.colopl.image;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.graphics.Bitmap;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoTempFileAsyncTask extends BetterAsyncTask<Bitmap, Void, File> {

	@SuppressWarnings("unused")
	private static final String TAG = "PhotoTempFileAsyncTask";
	
	PhotoTempFileAsyncTaskListener mListener;

	public PhotoTempFileAsyncTask(Context context) {
		super(context);
	}

	@Override
	protected File doCheckedInBackground(Context context, Bitmap... params)
			throws Exception {
		
		super.doCheckedInBackground(context, params);
		
		File file = ImageUtil.getTempFile(context);
		FileOutputStream out = null;
		try {
			int quality = 95;
			out = new FileOutputStream(file.getAbsolutePath());
			boolean compressed = params[0].compress(Bitmap.CompressFormat.JPEG, quality, out);
			if (!compressed) {
				return null;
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
			mListener.photoTempFileFailure();
		}
	}

	public void setListener(PhotoTempFileAsyncTaskListener listener){
		this.mListener = listener;
	}
	
	public PhotoTempFileAsyncTaskListener getListener(){
		return mListener;
	}

	@Override
	protected void after(Context context, File result) {
		if (isCancelled()) {
			return;
		}
		if (mListener != null) {
			
			if (result == null) {
				mListener.photoTempFileFailure();
			}
			else{
				mListener.photoTempFileSuccess(result);
			}
		}
	}
}
