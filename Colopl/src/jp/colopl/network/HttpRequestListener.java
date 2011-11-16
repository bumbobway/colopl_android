package jp.colopl.network;

public interface HttpRequestListener {
	void onReceiveResponse(HttpPostAsyncTask request, String response);
	void onReceiveError(HttpPostAsyncTask request, Exception e);
}
