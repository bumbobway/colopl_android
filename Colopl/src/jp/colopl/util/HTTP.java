package jp.colopl.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.CoreProtocolPNames;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import oauth.signpost.commonshttp.CommonsHttpOAuthConsumer;


import jp.colopl.Crypto;
// TODO take this out once you don't need it 
import jp.colopl.config.Config;

// HTTP utility class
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
	public static String getStreamContents(InputStream stream) {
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
	 * @param url 文字列URL
	 * @param cookie クッキー
	 * @return 取得コンテンツ
	 */
	public static String get_old(String url, String cookie) {
		try {
			boolean isSSL = url.startsWith("https://");
			URLConnection http = new URL(url).openConnection();
			http.setRequestProperty("User-Agent", "Android");
			(isSSL ? (HttpsURLConnection)http : (HttpURLConnection)http).setRequestMethod("GET");
			http.setUseCaches(false);
			http.setConnectTimeout(CONNECT_TIMEOUT);
			http.setReadTimeout(READ_TIMEOUT);
			if (cookie != null) {
				http.setRequestProperty("Cookie", cookie);
			}
			http.connect();
			String content = getStreamContents(http.getInputStream());
			(isSSL ? (HttpsURLConnection)http : (HttpURLConnection)http).disconnect();
			return content;
		} catch(Exception e) {
			// ignore
		}
		return null;
	}
	
	public static HttpResponse getResponse(String url, String cookie)
	{
		try {
			
			HttpGet request = new HttpGet(url);
			request.addHeader("User-Agent", "Android");
			
			// TODO: make this from a resource instead of hard code
			String appVersion = "android_2.0.0";
			
			String timeUTC = "" + System.currentTimeMillis();
			
			// TODO: find a better way to get the token. This may cause issues with deleting the app and reinstalling			
			String token = cookie;
			cookie = null;
			
			String oauthConsumerKeyString = Crypto.encrypt(token + ":" + timeUTC);
			String oauthTokenString = Crypto.encrypt(appVersion + ":" + timeUTC);
			
			request.addHeader("oauth_consumer_key", oauthConsumerKeyString);
			request.addHeader("oauth_token", oauthTokenString);
			
			if (cookie != null) {
				request.setHeader("Cookie" , cookie);
			}
			
			// Todo: move these to hidden area in JNI
	        String consumerKey = "ctja3gyRssgQFQmE";
	        String consumerSecret = "exmm2aecswPArbaB";
			
	        // sign the request
	        CommonsHttpOAuthConsumer consumer = new CommonsHttpOAuthConsumer(oauthConsumerKeyString, consumerSecret);
	        //consumer.setTokenWithSecret(ACCESS_TOKEN, TOKEN_SECRET);
	        consumer.setTokenWithSecret(oauthTokenString, null);
	        consumer.sign(request);
			
			// not sure if we need this for HttpGet class
			//boolean isSSL = url.startsWith("https://");
			
			// not sure if we need this for HttpGet class
			//(isSSL ? (HttpsURLConnection)http : (HttpURLConnection)http).setRequestMethod("GET");
			
			// not sure if we need to turn off caching or not...
			//http.setUseCaches(false);

			HttpParams httpParameters = new BasicHttpParams();
			HttpConnectionParams.setConnectionTimeout(httpParameters, CONNECT_TIMEOUT);
			HttpConnectionParams.setSoTimeout(httpParameters, READ_TIMEOUT);
			request.setParams(httpParameters);
			
			// send the request
	        HttpClient httpClient = new DefaultHttpClient();
        	HttpResponse response = httpClient.execute(request);
        	
        	return response;
		}
		catch (Exception e) {
		    e.printStackTrace();
		}
		return null;
	}
	
	public static String get(String url, String cookie) {

        	HttpResponse response = getResponse(url, cookie);
        	int code = response.getStatusLine().getStatusCode();
        	String content = null;
			try {
//				Header[] headers = response.getAllHeaders();
				content = getStreamContents(response.getEntity().getContent());
			} catch (IllegalStateException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			return content;
	}

	/**
	 * 引数のURLにHTTP POSTを行い、取得コンテンツを返す
	 * 
	 * @param url 文字列型のURL
	 * @param postData 送信データ
	 * @return 取得コンテンツ
	 */
	public static String post(String url, List<NameValuePair> postData, String cookie) {
		HttpClient httpclient = new DefaultHttpClient();
		httpclient.getParams().setParameter(CoreProtocolPNames.USE_EXPECT_CONTINUE, false);
		HttpParams httpParams = httpclient.getParams();
		HttpConnectionParams.setConnectionTimeout(httpParams, CONNECT_TIMEOUT);
		HttpConnectionParams.setSoTimeout(httpParams, READ_TIMEOUT);
		HttpProtocolParams.setUserAgent(httpParams, "Android");
		HttpPost httpPost = new HttpPost(url);
		if (cookie != null) {
			httpPost.setHeader("Cookie", cookie);
		}

		try {
			httpPost.setEntity(new UrlEncodedFormEntity(postData, "UTF-8"));
			HttpResponse response = httpclient.execute(httpPost);
			if (response != null) {
				HttpEntity entity = response.getEntity();
				if (entity != null) {
					return getStreamContents(entity.getContent());
				}
			}
		} catch (Exception e) {
			Log.e("Http Error", e.getMessage());
		}
		return null;
	}

	/**
	 * 引数のURLから画像データを読み込んで返す
	 * 
	 * @param url 画像URL
	 * @return 画像Bitmapオブジェクト
	 * @throws IOException 
	 * @throws MalformedURLException 
	 */
	public static Bitmap image(String url) throws MalformedURLException, IOException {
		InputStream stream = null;
		try {
			stream = new URL(url).openStream();
			return BitmapFactory.decodeStream(stream);
		} finally {
			if (stream != null) {
				try { stream.close(); } catch (IOException e) {}
			}
		}
	}
}
