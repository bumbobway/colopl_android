package jp.colopl.image;

import java.util.List;

import jp.colopl.image.PhotoUploadStatusCode.Error;
import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;
import org.json.JSONException;
import org.json.JSONObject;

import android.content.Context;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PhotoUploadAsyncTask extends BetterAsyncTask<Void, Void, PhotoUploadStatusCode.Error>{
	
	private String postUrl;
	private String croppedImagePath;
	private List<NameValuePair> postData;
	private List<String> cookies;
	private PhotoUploadAsyncTaskDelegate delegate;
	
	public PhotoUploadAsyncTask(Context appContext, String postUrl, String croppedImagePath, List<NameValuePair> postData, List<String> cookies) {
		super(appContext);
		this.postUrl = postUrl;
		this.croppedImagePath = croppedImagePath;
		this.postData = postData;
		this.cookies = cookies;		
	}

	@Override
	protected Error doCheckedInBackground(Context context, Void... params)
			throws Exception {
		String res = HTTP.postMultipart(postUrl, postData, cookies, croppedImagePath);
		if (res != null) {
			JSONObject json = null;
			try {
				json = new JSONObject(res);
				int code = json.getJSONObject("status").getInt("code");
				if (code != 100) {
					return PhotoUploadStatusCode.Error.UPLOAD_ERROR;
				}
			} catch (JSONException e) {
			}
		} else {
			return PhotoUploadStatusCode.Error.UPLOAD_ERROR;
		}
		
		return PhotoUploadStatusCode.Error.NONE;
	}

	@Override
	protected void handleError(Context context, Exception error) {
		delegate.photoUploadFailure(PhotoUploadStatusCode.Error.UPLOAD_ERROR);
	}

	@Override
	protected void after(Context context, Error result) {
		if (result == PhotoUploadStatusCode.Error.NONE)
			delegate.photoUploadSuccess();
		else
			delegate.photoUploadFailure(result);
	}
	
	public void setDelegate(PhotoUploadAsyncTaskDelegate delegate){
		this.delegate = delegate;
	}
	
	public PhotoUploadAsyncTaskDelegate getDelegate(){
		return delegate;
	}

}
