package jp.colopl.image;

import jp.colopl.image.effect.Filter;
import jp.colopl.image.effect.ThumbnailData;
import android.content.Context;
import android.graphics.Bitmap;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class FilterButtonInitTask extends BetterAsyncTask<Filter, ThumbnailData, Void> {
	
	public static final int TASK_TYPE_FILTER_BUTTON_THUMBNAIL = 1;
	public static final int TASK_TYPE_FILTER_IMAGE = 2;

	private Bitmap mThumb;
	private FilterButtonInitTaskDelegate mDelegate;
	private int mTaskType;
	private int mEffectId;

	public FilterButtonInitTask(Context context, int type, Bitmap thumb) {
		super(context);
		mThumb = thumb;
		mTaskType = type;
		mEffectId = 0;
	}

	@Override
	protected Void doCheckedInBackground(Context context, Filter ... filters) throws Exception {
		super.doCheckedInBackground(context, filters);
		for (Filter f : filters) {
			if( isCancelled() ){
				break;
			}
			Bitmap filteredBitmap = f.drawFilter(mThumb, mTaskType == TASK_TYPE_FILTER_BUTTON_THUMBNAIL);
			publishProgress(new ThumbnailData(filteredBitmap, f.getDisplayName()));
		}
		return null;
	}

	@Override
	protected void onProgressUpdate(ThumbnailData... bms) {
		super.onProgressUpdate(bms);
		if (mDelegate != null) {
			mDelegate.buttonGeneratedProgress(mTaskType, bms[0], mEffectId);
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
		if (isCancelled()) {
			return;
		}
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

	public void setEffectId(int effectId) {
		mEffectId = effectId;		
	}

	public int getEffectId() {
		return mEffectId;
	}
	
}
