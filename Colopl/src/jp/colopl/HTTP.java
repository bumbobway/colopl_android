package jp.colopl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;

// HTTP utility class
public class HTTP {

	/**
	 * ストリームを読み込んで、切断し、取得コンテンツを返す
	 * 
	 * @param in ストリーム
	 * @return コンテンツ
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
			// ignore
		} catch(IOException e) {
			// ignore
		} finally {
			try { stream.close(); } catch(IOException e) {}
			if (streamReader != null) try { streamReader.close(); } catch(IOException e) {}
			if (bufferReader != null) try { bufferReader.close(); } catch(IOException e) {}
		}
		return null;
	}

	/**
	 * URLからHTTP経由でコンテンツを取得
	 * 
	 * @param stringURL 文字列URL
	 * @param cookie クッキー
	 * @return コンテンツ
	 */
	public static String get(String stringURL, String cookie) {
		try {
			URL url = new URL(Config.token.add(stringURL));
			HttpURLConnection http = (HttpURLConnection)url.openConnection();
			http.setRequestProperty("User-Agent", "Android");
			http.setRequestMethod("GET");
			http.setUseCaches(false);
			http.setConnectTimeout(Config.httpTimeout.connect);
			http.setReadTimeout(Config.httpTimeout.read);
			if (cookie != null) {
				http.setRequestProperty("Cookie", cookie);
			}
			http.connect();
			String content = getStreamContents(http.getInputStream());
			http.disconnect();
			return content;
		} catch(Exception e) {
			// ignore
		}
		return null;
	}

	/**
	 * 引数のURLにHTTP POSTを行い、リスポンスコンテンツを返す
	 * 
	 * @param url 文字列型のURL
	 * @param postData 送信データ
	 * @return リスポンスコンテンツ
	 */
	public static String post(String url, List<NameValuePair> postData, String cookie) {
		HttpClient httpclient = new DefaultHttpClient();
		HttpParams httpParams = httpclient.getParams();
		HttpConnectionParams.setConnectionTimeout(httpParams, Config.httpTimeout.connect);
		HttpConnectionParams.setSoTimeout(httpParams, Config.httpTimeout.read);
		HttpProtocolParams.setUserAgent(httpParams, "Android");
		HttpPost httpPost = new HttpPost(Config.token.add(url));
		if (cookie != null) {
			httpPost.setHeader("Cookie", cookie);
		}

		try {
			httpPost.setEntity(new UrlEncodedFormEntity(postData));
			HttpResponse response = httpclient.execute(httpPost);
			if (response != null) {
				HttpEntity entity = response.getEntity();
				if (entity != null) {
					return getStreamContents(entity.getContent());
				}
			}
		} catch (Exception e) {
			// ignore
		}
		return null;
	}
}
