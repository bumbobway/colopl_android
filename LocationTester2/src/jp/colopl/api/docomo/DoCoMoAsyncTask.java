package jp.colopl.api.docomo;

import android.content.Context;
import android.util.Log;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class DoCoMoAsyncTask extends BetterAsyncTask<Void, Void, DoCoMoLocationInfo> {

	private DoCoMoAsyncTaskDelegate delegate;
	
	public DoCoMoAsyncTask(Context context) {
		super(context);
	}

	@Override
	protected DoCoMoLocationInfo doCheckedInBackground(Context context, Void... params) throws Exception {
		DoCoMoAPI docomoAPI = new DoCoMoAPI();
		DoCoMoLocationInfo result = docomoAPI.getLocationInfo();
		return result;
	}

	@Override
	protected void after(Context context, DoCoMoLocationInfo locationInfo) {
		if( delegate == null ){
			return;
		}
		if( locationInfo == null ){
			Log.e("DoCoMoAsyncTask", "doCoMoLocationInfo is null");
			return;
		}
		ResultInfo resultInfo = locationInfo.getResultInfo();
		if( resultInfo == null ){
			Log.i("DoCoMoAsyncTask", "resultInfo is null");
			return;
		}
		if( resultInfo.isResultCodeOK() ){
			Log.i("DoCoMoAsyncTask", "resultCode is not 2000");
			delegate.receiveSuccessDoCoMoLocationInfo(locationInfo);
		}
		else{
			delegate.receiveErrorDoCoMoLocationInfo(locationInfo);
		}
	}

	@Override
	protected void handleError(Context context, Exception arg1) {
		// TODO Auto-generated method stub		
	}

	public void setDelegate(DoCoMoAsyncTaskDelegate delegate){
		this.delegate = delegate;
	}
	
	public DoCoMoAsyncTaskDelegate getDelegate(){
		return delegate;
	}
}
