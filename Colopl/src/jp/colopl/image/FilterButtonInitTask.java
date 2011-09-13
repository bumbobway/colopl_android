package jp.colopl.image;

import java.util.List;

import jp.colopl.image.effect.Filter;
import jp.colopl.image.effect.ThumbnailData;
import jp.colopl.image.exception.ImageResizeException;
import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.graphics.Bitmap;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class FilterButtonInitTask extends BetterAsyncTask<List<Filter>, ThumbnailData, Void> {
	
	private Bitmap mThumb;
	private int mEdgeSize;
	private FilterButtonInitTaskDelegate mDelegate;
	

	public FilterButtonInitTask(Context context, Bitmap thumb, int edgeSize) throws ImageResizeException {
		super(context);
		mThumb = thumb;
		mEdgeSize = edgeSize;
	}

	@Override
	protected Void doCheckedInBackground(Context context,
			List<Filter>... filters) throws Exception {
		super.doCheckedInBackground(context, filters);
		for (Filter f : filters[0]) {
			try {
				if( isCancelled() ){
					break;
				}
				Bitmap a = f.drawFilter(mThumb);
				Bitmap b = ImageUtil.getSquareImage(a, mEdgeSize);
				publishProgress(new ThumbnailData(b, f.getDisplayName()));
			} catch (ImageResizeException e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	@Override
	protected void onProgressUpdate(ThumbnailData... bms) {
		super.onProgressUpdate(bms);
		if (mDelegate != null) {
			mDelegate.buttonGeneratedProgress(bms[0]);
		}
	}
	
	@Override
	protected void onCancelled() {
		super.onCancelled();
	}

	@Override
	protected void handleError(Context context, Exception ex) {
		if (mDelegate != null ){
			mDelegate.buttonGeneratedFailure(ex);
		}
	}

	@Override
	protected void after(Context context, Void arg1) {
		if (mDelegate != null ){
			mDelegate.buttonGenerateSucceeded();
		}
	}
	
	public void setDelegate(FilterButtonInitTaskDelegate delegate) {
		mDelegate = delegate;
	}
	
	public FilterButtonInitTaskDelegate getDelegate() {
		return mDelegate;
	}
}
