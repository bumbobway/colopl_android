package jp.colopl.network;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;
import jp.colopl.util.LocationUtil;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.content.Context;
import android.location.Location;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class PostLocationAsyncTask extends BetterAsyncTask<Void, Void, String>{
	
	String mPostUrl;
	HashMap<String, Location> mLocations = new HashMap<String, Location>();
	Config mConfig;
	PostLocationAsyncTaskDelegate mDelegate;

	public PostLocationAsyncTask(Context context, String postUrl, HashMap<String, Location> locations, Config config) {
		super(context);
		
		mPostUrl = postUrl;
		mLocations = locations;	
		mConfig = config;
	}

	@Override
	protected String doCheckedInBackground(Context context, Void... noArg)
			throws Exception {
		super.doCheckedInBackground(context, noArg);
		
	
		ArrayList<Location> loc = new ArrayList<Location>();
		loc.add(LocationUtil.getMostAccurateLocation(mLocations));
		final String locations = LocationUtil.getEncryptedLocations(loc);
		
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("location", locations));
		String response = HTTP.post(mPostUrl, postData, HTTP.createCookies(mConfig));;
		return response;
	}

	
	@Override
	protected void after(Context arg0, String arg1) {
		mDelegate.onPostLocation(arg1);
	}

	
	@Override
	protected void handleError(Context arg0, Exception e) {
		mDelegate.onPostLocation(null);
	}

	public void setDelegate(PostLocationAsyncTaskDelegate delegate){
		this.mDelegate = delegate;
	}
	
	public PostLocationAsyncTaskDelegate getDelegate(){
		return mDelegate;
	}

}
