package jp.colopl.locationtester2.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.List;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.params.ClientPNames;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.CoreProtocolPNames;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;

import android.util.Log;

public class HTTP {

	// 接続
	private static int CONNECT_TIMEOUT = 10000; 
	// 読み込み
	private static int READ_TIMEOUT = 10000;
	
	/**
	 * ストリームを読み込んで、切断し、取得コンテンツを返す
	 * 
	 * @param in ストリーム
	 * @return 取得コンテンツ
	 */
    private static String getStreamContents(InputStream stream) {
        InputStreamReader streamReader = null;
        BufferedReader bufferReader = null;
        try {
            streamReader = new InputStreamReader(stream, "UTF-8");
            bufferReader = new BufferedReader(streamReader);
            StringBuilder builder = new StringBuilder();
            for (String line = null; (line = bufferReader.readLine()) != null;) {
               builder.append(line).append("\n");
            }
            return builder.toString();
        } catch(UnsupportedEncodingException e) {
           Log.e("HTTP Error:", e.getMessage());
        } catch(IOException e) {
           Log.e("HTTP Error:", e.toString());
        } finally {
            try { stream.close(); } catch(IOException e) {}
            if (bufferReader != null) try { bufferReader.close(); } catch(IOException e) {
            	Log.e("HTTP Error:", e.toString());
            }
       }
        return null;
    }
    
	/**
	 * 引数のURLにHTTP POSTを行い、取得コンテンツを返す
	 * 
	 * @param url 文字列型のURL
	 * @param postData 送信データ
	 * @return 取得コンテンツ
	 */
	public static String post(String url, List<NameValuePair> postData) {
		HttpClient httpclient = new DefaultHttpClient();
		// オートリダイレクトオフ
		httpclient.getParams().setBooleanParameter(ClientPNames.HANDLE_REDIRECTS, false);
		httpclient.getParams().setParameter(CoreProtocolPNames.USE_EXPECT_CONTINUE, false);
		HttpParams httpParams = httpclient.getParams();
		HttpConnectionParams.setConnectionTimeout(httpParams, CONNECT_TIMEOUT);
		HttpConnectionParams.setSoTimeout(httpParams, READ_TIMEOUT);
		// UAが設定されないので必須
		HttpProtocolParams.setUserAgent(httpParams, "Android");
		HttpPost httpPost = new HttpPost(url);

		try {
			httpPost.setEntity(new UrlEncodedFormEntity(postData, "UTF-8"));
			HttpResponse response = httpclient.execute(httpPost);
			if (response != null) {
				HttpEntity entity = response.getEntity();
				Header header = response.getFirstHeader("Location");
				// リダイレクトの場合、リダイレクト先のアドレスをリターン
				if (header != null) {
					return header.getValue();
				}
				if (entity != null) {
					return getStreamContents(entity.getContent());
				}
			}
		} catch (Exception e) {
			httpPost.abort();
		}
		return null;
	}
}
