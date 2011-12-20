package jp.colopl.image;

import java.io.File;
import java.util.List;

import jp.colopl.util.HTTP;
import jp.colopl.util.HttpMultipartRequest;

import org.apache.http.NameValuePair;
import org.json.JSONObject;

import android.content.Context;
import android.util.Log;
import android.widget.ProgressBar;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoUploadAsyncTask extends BetterAsyncTask<Void, Void, Void> implements HttpMultipartRequest.ProgressCallback{
	
	private static final String TAG = "PhotoUploadAsyncTask";
	private static final String JSON_KEY_ACTIVITY_ID = "activityId";
	private static final int FILTER_TYPE_PROFILE_IMAGE = 9999;
	private String mPostUrl;
	private File mImageFile;
	private List<NameValuePair> mPostData;
	private List<String> mCookies;
	private PhotoUploadAsyncTaskDelegate mDelegate;
	private ProgressBar mDeterminateProgressBar;
	private String mActivityId;
	private int mFilterType;
	
	
	public PhotoUploadAsyncTask(Context appContext, String postUrl, File file, List<NameValuePair> postData, List<String> cookies) {
		this(appContext, postUrl, file, postData, cookies, FILTER_TYPE_PROFILE_IMAGE);
	}
	
	public PhotoUploadAsyncTask(Context appContext, String postUrl, File file, List<NameValuePair> postData, List<String> cookies, int filterType) {
		super(appContext);
		this.mPostUrl = postUrl;
		this.mImageFile = file;
		this.mPostData = postData;
		this.mCookies = cookies;
		this.mFilterType = filterType;
	}

	@Override
	protected Void doCheckedInBackground(Context context, Void... params) throws Exception {
		mActivityId = null;
		mPostUrl += ( mPostUrl.indexOf('?') == -1 ) 
						? "?filterType=" + mFilterType
						: "&filterType=" + mFilterType;
		String res = HTTP.postMultipart(mPostUrl, mPostData, mCookies, mImageFile, this);
		if (res != null) {
			JSONObject json = new JSONObject(res);
			int code = json.getJSONObject("status").getInt("code");
			if (code != 100) {
				throw new Exception();
			}
			if( json.has(JSON_KEY_ACTIVITY_ID) ){
				mActivityId = json.getString(JSON_KEY_ACTIVITY_ID);
			}
		} else {
			throw new Exception();
		}
		return null;
	}

	@Override
	protected void handleError(Context context, Exception error) {
		Log.e(TAG, error.toString());
		mDelegate.photoUploadFailure();
		mDeterminateProgressBar = null; 
	}

	@Override
	protected void after(Context context, Void result) {
		if (isCancelled()) {
			return;
		}
		if (mDelegate != null) {
			mDelegate.photoUploadSuccess(mActivityId);
		}
		mDeterminateProgressBar = null; 
	}
	
	public void setDelegate(PhotoUploadAsyncTaskDelegate delegate){
		this.mDelegate = delegate;
	}
	
	public PhotoUploadAsyncTaskDelegate getDelegate(){
		return mDelegate;
	}

	public void setProgressBar(ProgressBar determinateProgressBar) {
		mDeterminateProgressBar = determinateProgressBar;		
	}

	private void setProgress(int percentage) {
		if( percentage < 0 ) percentage = 0;
		if( percentage > 100 ) percentage = 100;
		if( mDeterminateProgressBar != null ){
			mDeterminateProgressBar.setProgress(percentage);
		}
	}

	@Override
	public void progress(int sentTotal, int dataSize) {
		setProgress( sentTotal * 100 / dataSize );
	}
}
