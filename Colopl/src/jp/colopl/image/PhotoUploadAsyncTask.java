package jp.colopl.image;

import java.io.File;
import java.util.List;

import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;
import org.json.JSONObject;

import android.content.Context;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoUploadAsyncTask extends BetterAsyncTask<Void, Void, Void>{
	
	private String mPostUrl;
	private File mImageFile;
	private List<NameValuePair> mPostData;
	private List<String> mCookies;
	private PhotoUploadAsyncTaskDelegate mDelegate;
	
	public PhotoUploadAsyncTask(Context appContext, String postUrl, File file, List<NameValuePair> postData, List<String> cookies) {
		super(appContext);
		this.mPostUrl = postUrl;
		this.mImageFile = file;
		this.mPostData = postData;
		this.mCookies = cookies;		
	}

	@Override
	protected Void doCheckedInBackground(Context context, Void... params)
			throws Exception {
		String res = HTTP.postMultipart(mPostUrl, mPostData, mCookies, mImageFile);
		if (res != null) {
			JSONObject json = new JSONObject(res);
			int code = json.getJSONObject("status").getInt("code");
			if (code != 100) {
				throw new Exception();
			}
		} else {
			throw new Exception();
		}
		return null;
	}

	@Override
	protected void handleError(Context context, Exception error) {
		mDelegate.photoUploadFailure();
	}

	@Override
	protected void after(Context context, Void result) {
		if (mDelegate != null) {
			mDelegate.photoUploadSuccess();
		}
	}
	
	public void setDelegate(PhotoUploadAsyncTaskDelegate delegate){
		this.mDelegate = delegate;
	}
	
	public PhotoUploadAsyncTaskDelegate getDelegate(){
		return mDelegate;
	}

}
