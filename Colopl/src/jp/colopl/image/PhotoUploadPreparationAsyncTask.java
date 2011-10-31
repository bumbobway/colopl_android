package jp.colopl.image;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import jp.colopl.util.DialogUtil;
import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.graphics.Bitmap;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoUploadPreparationAsyncTask extends BetterAsyncTask<Bitmap, Void, File> {
	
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
			out = new FileOutputStream(file.getAbsolutePath());
			boolean compressed = params[0].compress(Bitmap.CompressFormat.JPEG, 100, out);
			if (!compressed) {
				DialogUtil.showImageResizeErrorDialog(context);
				return null;
			}
		} catch (IOException e) {
		} finally {
			if (out != null) try { out.close(); } catch (IOException e) {}
		}
		
		if (out == null) {
			return null;
		}
		
		return file;
	}

	
	@Override
	protected void handleError(Context arg0, Exception e) {
		mListener.photoPrepFailure(e);
	}

	public void setListener(PhotoUploadPreparationAsyncTaskListener delegate){
		this.mListener = delegate;
	}
	
	public PhotoUploadPreparationAsyncTaskListener getDelegate(){
		return mListener;
	}

	@Override
	protected void after(Context context, File result) {
		if (mListener != null) {
			mListener.photoPrepSuccess(result);
		}
	}
}
