package jp.colopl.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.List;

import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.HttpVersion;
import org.apache.http.NameValuePair;
import org.apache.http.ProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.RedirectHandler;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.client.DefaultRedirectHandler;
import org.apache.http.impl.conn.tsccm.ThreadSafeClientConnManager;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.CoreProtocolPNames;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.ExecutionContext;
import org.apache.http.protocol.HttpContext;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import oauth.signpost.commonshttp.CommonsHttpOAuthConsumer;
import oauth.signpost.OAuthConsumer;
import oauth.signpost.basic.DefaultOAuthConsumer;
import oauth.signpost.http.*;


import jp.colopl.Crypto;
import jp.colopl.R;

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
	
	public static void signRequest(HttpRequestBase request, String oauthToken) {
		
		try {	
			// TODO make this from a resource instead of hard code
			String appVersion = "android_2.0.0";
			
			String timeUTC = "" + System.currentTimeMillis();
			
			String oauthConsumerKeyString = Crypto.encrypt(oauthToken + ":" + timeUTC);
			String oauthTokenString = Crypto.encrypt(appVersion + ":" + timeUTC);
			
			request.addHeader("oauth_consumer_key", oauthConsumerKeyString);
			request.addHeader("oauth_token", oauthTokenString);
			
			// TODO move these to hidden area in JNI
	        String consumerSecret = "exmm2aecswPArbaB";
			
	        // sign the request
	        CommonsHttpOAuthConsumer consumer = new CommonsHttpOAuthConsumer(oauthConsumerKeyString, consumerSecret);
	        consumer.setTokenWithSecret(oauthTokenString, null);
	        consumer.sign(request);	
		}
		catch (Exception e) {
		    e.printStackTrace();
		}
	}
	
	public static HttpResponse getResponse(String url, String token)
	{
		try {
			
			HttpGet request = new HttpGet(url);
			request.addHeader("User-Agent", "Android");
			
			signRequest(request, token);
			
			HttpParams httpParameters = new BasicHttpParams();
			HttpConnectionParams.setConnectionTimeout(httpParameters, CONNECT_TIMEOUT);
			HttpConnectionParams.setSoTimeout(httpParameters, READ_TIMEOUT);
			request.setParams(httpParameters);
			
			SchemeRegistry schemeRegistry = new SchemeRegistry();
			boolean isSSL = false;
			if (url.startsWith("https:"))
				isSSL = true;
			
			//if (isSSL)				
				schemeRegistry.register(new Scheme("https", SSLSocketFactory.getSocketFactory(), 443));
			//else
				schemeRegistry.register(new Scheme("http", PlainSocketFactory.getSocketFactory(), 80));

			// not sure if these protocol params are needed
			HttpProtocolParams.setVersion(httpParameters, HttpVersion.HTTP_1_1); 
			HttpProtocolParams.setUseExpectContinue(httpParameters, false); 
			
			ClientConnectionManager cm = new ThreadSafeClientConnManager(httpParameters, schemeRegistry); 
			
			// send the request
	        HttpClient httpClient = new DefaultHttpClient(cm, httpParameters) {
	        	@Override
				protected RedirectHandler createRedirectHandler()
	        	{
	        		return new DefaultRedirectHandler() {
	        			public URI getLocationURI(HttpResponse response, HttpContext context)
	        			{
	        				try {
	        					URI redirectUri = super.getLocationURI(response, context);
								return redirectUri;
							} catch (ProtocolException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							return null;
	        			}
	        			
	        			public boolean isRedirectRequested(HttpResponse response, HttpContext context)
	        			{
	        				return false;
	        			}
	        		};
	        	}
	        	
	        };
	        HttpContext context = new BasicHttpContext();
        	HttpResponse response = httpClient.execute(request, context);
        	
        	return response;
		}
		catch (Exception e) {
		    e.printStackTrace();
		}
		return null;
	}
	
	public static String get_old(String url, String token) {
		String content = null;
		
		try {
			HttpURLConnection.setFollowRedirects(false);
			HttpURLConnection http = (HttpURLConnection)new URL(url).openConnection();
			
			http.setRequestProperty("User-Agent", "Android");
			
			http.setUseCaches(false);
			http.setConnectTimeout(CONNECT_TIMEOUT);
			http.setReadTimeout(READ_TIMEOUT);
			//http.setRequestMethod("GET");
			
			String appVersion = "android_2.0.0";
			
			String timeUTC = "" + System.currentTimeMillis();
			
			String oauthConsumerKeyString = Crypto.encrypt(token + ":" + timeUTC);
			String oauthTokenString = Crypto.encrypt(appVersion + ":" + timeUTC);
			
			http.setRequestProperty("oauth_consumer_key", oauthConsumerKeyString);
			http.setRequestProperty("oauth_token", oauthTokenString);
			
			// TODO move these to hidden area in JNI
	        String consumerSecret = "exmm2aecswPArbaB";
			
	        // sign the request
	        OAuthConsumer consumer = new DefaultOAuthConsumer(oauthConsumerKeyString, consumerSecret);
	        consumer.setTokenWithSecret(oauthTokenString, null);
	        consumer.sign(http);
			
			http.connect();
		
			content = getStreamContents(http.getInputStream());
        	
        	int code = http.getResponseCode();
        	if (code != HttpStatus.SC_OK)
        	{
        		if (code == HttpStatus.SC_MOVED_TEMPORARILY)
        		{
//        			String redirectUrl = response.getFirstHeader("Location").getValue();
//        			response = getResponse(redirectUrl, token);
//        			if (response != null)
//        				code = response.getStatusLine().getStatusCode();
        			String redirectUrl = http.getRequestProperty("location");
        			
        			
        			int j = 9;
        			++j;
        		}
        		else
        		{
//	        		HttpUriRequest currentReq = (HttpUriRequest) context.getAttribute(ExecutionContext.HTTP_REQUEST);
//	                HttpHost currentHost = (HttpHost) context.getAttribute(ExecutionContext.HTTP_TARGET_HOST);
//	                String currentUrl = currentHost.toURI() + currentReq.getURI();
	                
	                // TODO, handle errors here
	        		int i = 9;
	        		++i;
        		}
        	}
        	
        	http.disconnect();
        	
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			int i = 9;
    		++i;
		}
			
		return content;
	}

	public static String get(String url, String token) {

        	HttpResponse response = getResponse(url, token);
        	if (response == null)
        	{
        		//TODO: Error handling here
        		
        		return null;
        	}
        	
        	
        	int code = response.getStatusLine().getStatusCode();
        	if (code != HttpStatus.SC_OK)
        	{
        		if (code == HttpStatus.SC_MOVED_TEMPORARILY)
        		{
        			String redirectUrl = response.getFirstHeader("Location").getValue();
        			response = getResponse(redirectUrl, token);
        			if (response != null)
        				code = response.getStatusLine().getStatusCode();
        			int j = 9;
        			++j;
        		}
        		else
        		{
//	        		HttpUriRequest currentReq = (HttpUriRequest) context.getAttribute(ExecutionContext.HTTP_REQUEST);
//	                HttpHost currentHost = (HttpHost) context.getAttribute(ExecutionContext.HTTP_TARGET_HOST);
//	                String currentUrl = currentHost.toURI() + currentReq.getURI();
	                
	                // TODO, handle errors here
	        		int i = 9;
	        		++i;
        		}
        	}
        	String content = null;
			try {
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
	public static String post(String url, List<NameValuePair> postData, String token) {
		HttpClient httpclient = new DefaultHttpClient();
		
		// enable this if you need to handle redirects
//		{
//        	@Override
//			protected RedirectHandler createRedirectHandler()
//        	{
//        		return new DefaultRedirectHandler() {
//        			public boolean isRedirectRequested(HttpResponse response, HttpContext context) {
//        				return false;
//        			}
//        		};
//        	}
//        	
//        };
		httpclient.getParams().setParameter(CoreProtocolPNames.USE_EXPECT_CONTINUE, false);
		HttpParams httpParams = httpclient.getParams();
		HttpConnectionParams.setConnectionTimeout(httpParams, CONNECT_TIMEOUT);
		HttpConnectionParams.setSoTimeout(httpParams, READ_TIMEOUT);
		HttpProtocolParams.setUserAgent(httpParams, "Android");
		HttpPost httpPost = new HttpPost(url);

		try {
			if (postData != null && postData.size() > 0)
				httpPost.setEntity(new UrlEncodedFormEntity(postData, "UTF-8"));
			
			signRequest(httpPost, token);
			
			HttpResponse response = httpclient.execute(httpPost);
			int code = response.getStatusLine().getStatusCode();
        	if (code != HttpStatus.SC_OK)
        	{
        		if (code == HttpStatus.SC_MOVED_TEMPORARILY)
        		{
        			String redirectUrl = response.getFirstHeader("Location").getValue();
        			response = getResponse(redirectUrl, token);
        			code = response.getStatusLine().getStatusCode();
        			int j = 9;
        			++j;
        		}
        	}
        	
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
