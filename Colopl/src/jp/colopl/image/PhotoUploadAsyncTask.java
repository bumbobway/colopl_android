package jp.colopl.image;

import java.util.List;

import jp.colopl.image.PhotoUploadStatusCode;
import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;
import org.json.JSONObject;

import android.content.Context;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoUploadAsyncTask extends BetterAsyncTask<Void, Void, PhotoUploadStatusCode>{
	
	private String mPostUrl;
	private String mCroppedImagePath;
	private List<NameValuePair> mPostData;
	private List<String> mCookies;
	private PhotoUploadAsyncTaskDelegate mDelegate;
	
	public PhotoUploadAsyncTask(Context appContext, String postUrl, String croppedImagePath, List<NameValuePair> postData, List<String> cookies) {
		super(appContext);
		this.mPostUrl = postUrl;
		this.mCroppedImagePath = croppedImagePath;
		this.mPostData = postData;
		this.mCookies = cookies;		
	}

	@Override
	protected PhotoUploadStatusCode doCheckedInBackground(Context context, Void... params)
			throws Exception {
		String res = HTTP.postMultipart(mPostUrl, mPostData, mCookies, mCroppedImagePath);
		if (res != null) {
			JSONObject json = new JSONObject(res);
			int code = json.getJSONObject("status").getInt("code");
			if (code != 100) {
				return PhotoUploadStatusCode.UPLOAD_ERROR;
			}
		} else {
			return PhotoUploadStatusCode.UPLOAD_ERROR;
		}
		
		return PhotoUploadStatusCode.NONE;
	}

	@Override
	protected void handleError(Context context, Exception error) {
		mDelegate.photoUploadFailure(PhotoUploadStatusCode.UPLOAD_ERROR);
	}

	@Override
	protected void after(Context context, PhotoUploadStatusCode result) {
		if (mDelegate != null) {
			if (result == PhotoUploadStatusCode.NONE) {
				mDelegate.photoUploadSuccess();
			} else {
				mDelegate.photoUploadFailure(result);
			}
		}
	}
	
	public void setDelegate(PhotoUploadAsyncTaskDelegate delegate){
		this.mDelegate = delegate;
	}
	
	public PhotoUploadAsyncTaskDelegate getDelegate(){
		return mDelegate;
	}

}
