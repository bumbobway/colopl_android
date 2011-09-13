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
	
	public static final int TASK_TYPE_FILTER_BUTTON_THUMBNAIL = 1;
	public static final int TASK_TYPE_FILTER_IMAGE = 2;

	private Bitmap mThumb;
	private FilterButtonInitTaskDelegate mDelegate;
	private int mTaskType;
	

	public FilterButtonInitTask(Context context, int type, Bitmap thumb) throws ImageResizeException {
		super(context);
		mThumb = thumb;
		mTaskType = type;
	}

	@Override
	protected Void doCheckedInBackground(Context context, List<Filter>... filters) throws Exception {
		super.doCheckedInBackground(context, filters);
		for (Filter f : filters[0]) {
			if( isCancelled() ){
				break;
			}
			Bitmap filteredBitmap = f.drawFilter(mThumb);
			publishProgress(new ThumbnailData(filteredBitmap, f.getDisplayName()));
		}
		return null;
	}

	@Override
	protected void onProgressUpdate(ThumbnailData... bms) {
		super.onProgressUpdate(bms);
		if (mDelegate != null) {
			mDelegate.buttonGeneratedProgress(mTaskType, bms[0]);
		}
	}
	
	@Override
	protected void onCancelled() {
		super.onCancelled();
	}

	@Override
	protected void handleError(Context context, Exception ex) {
		if (mDelegate != null ){
			mDelegate.buttonGeneratedFailure(mTaskType, ex);
		}
	}

	@Override
	protected void after(Context context, Void arg1) {
		if (mDelegate != null ){
			mDelegate.buttonGenerateSucceeded(mTaskType);
		}
	}
	
	public void setDelegate(FilterButtonInitTaskDelegate delegate) {
		mDelegate = delegate;
	}
	
	public FilterButtonInitTaskDelegate getDelegate() {
		return mDelegate;
	}
}
