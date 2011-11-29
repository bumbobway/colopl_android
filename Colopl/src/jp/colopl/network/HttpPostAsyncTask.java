package jp.colopl.network;

import java.util.List;

import jp.colopl.config.Config;
import jp.colopl.util.HTTP;

import org.apache.http.NameValuePair;

import android.content.Context;

import com.github.droidfu.concurrent.BetterAsyncTask;

public class HttpPostAsyncTask extends BetterAsyncTask<Void, Void, String> {

	private String url;
	private List<NameValuePair> postData;
	private List<String> cookies;
	private HttpRequestListener listener;
	private int tag;
	
	public void setListener(HttpRequestListener listener) {
		this.listener = listener;
	}

	public int getTag() {
		return tag;
	}

	public void setTag(int tag) {
		this.tag = tag;
	}

	public HttpPostAsyncTask(Context context, String url, List<NameValuePair> postData) {
		super(context);
		this.url = url;
		this.postData = postData;
		Config config = new Config(context);
		this.cookies = HTTP.createCookies(config);
	}
	
	public HttpPostAsyncTask(Context context, String url, List<NameValuePair> postData, List<String> cookies) {
		super(context);
		this.url = url;
		this.postData = postData;
		this.cookies = cookies;
	}

	@Override
	protected String doCheckedInBackground(Context context, Void... noArg)
			throws Exception {
		super.doCheckedInBackground(context, noArg);
		String response = HTTP.post(url, postData, cookies);
		if (response == null) throw new Exception();
		return response;
	}
	
	@Override
	protected void after(Context context, String response) {
		if (listener != null) {
			listener.onReceiveResponse(this, response);
		}
	}

	
	@Override
	protected void handleError(Context context, Exception e) {
		if (listener != null) {
			listener.onReceiveError(this, e);
		}
	}
}
