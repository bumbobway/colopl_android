package jp.colopl.util;


import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;

import jp.colopl.config.Config;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.params.ClientPNames;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.CoreProtocolPNames;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;


/**
 * This input stream won't read() after the underlying stream is exhausted.
 * http://code.google.com/p/android/issues/detail?id=14562
 */
final class DoneHandlerInputStream extends FilterInputStream {
    private boolean done;

    public DoneHandlerInputStream(InputStream stream) {
        super(stream);
    }

    @Override
    public int read(byte[] bytes, int offset, int count) throws IOException {
        if (!done) {
            int result = super.read(bytes, offset, count);
            if (result != -1) {
                return result;
            }
        }
        done = true;
        return -1;
    }
}

// HTTP utility class
public class HTTP {

	// 接続
	private static int CONNECT_TIMEOUT = 10000; 
	// 読み込み
	private static int READ_TIMEOUT = 10000;
	// 接続
	private static int CONNECT_TIMEOUT_FOR_UPLOAD = 5 * 60 * 1000; 
	// 読み込み
	private static int READ_TIMEOUT_FOR_UPLOAD = 5 * 60 * 1000;
	
	private static String userAgent;

	private static String getUserAgent(){
		if( userAgent == null ){
			userAgent = "Android";
		}
		return userAgent;
	}
	
	/**
	 * URLからHTTP経由でコンテンツを取得
	 * 
	 * @param url 文字列URL
	 * @param cookie クッキー
	 * @return 取得コンテンツ
	 */
	public static String get(String url, List<String> cookies) {
		URLConnection http = null;
		String content = null;
		try {
			http = new URL(url).openConnection();
			// Android 2.x以前(1.5,1.6)はUAが設定されないので必須
			http.setRequestProperty("User-Agent", getUserAgent() );
			((HttpURLConnection)http).setRequestMethod("GET");
			http.setUseCaches(false);
			http.setConnectTimeout(CONNECT_TIMEOUT);
			http.setReadTimeout(READ_TIMEOUT);
			if (cookies != null) {
				StringBuilder builder = new StringBuilder();
				for (String cookie : cookies) {
					builder.append(cookie);
					builder.append(";");
				}
				http.setRequestProperty("Cookie", builder.toString());
			}
			http.connect();
			// Android 2.3 で FilterInputStream#read でエラーが発生するため
			InputStream stream = new DoneHandlerInputStream(http.getInputStream());
			content = StringUtil.convertToString(stream);
			((HttpURLConnection)http).disconnect();
			return content;
		} catch(Exception e) {
			if (http != null ) 
				((HttpURLConnection)http).disconnect();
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
	public static String post(String url, List<NameValuePair> postData, List<String> cookies) {
		HttpClient httpclient = new DefaultHttpClient();
		// オートリダイレクトオフ
		httpclient.getParams().setBooleanParameter(ClientPNames.HANDLE_REDIRECTS, false);
		httpclient.getParams().setParameter(CoreProtocolPNames.USE_EXPECT_CONTINUE, false);
		HttpParams httpParams = httpclient.getParams();
		HttpConnectionParams.setConnectionTimeout(httpParams, CONNECT_TIMEOUT);
		HttpConnectionParams.setSoTimeout(httpParams, READ_TIMEOUT);
		// UAが設定されないので必須
		HttpProtocolParams.setUserAgent(httpParams, getUserAgent());
		HttpPost httpPost;
		try { 
			httpPost = new HttpPost(url);
		} catch (NullPointerException e) {
			String error = String.format("The following url is illegal %s", url);
			throw new IllegalArgumentException(error);
		}
		
		for (String cookie : cookies) {
			httpPost.addHeader("Cookie", cookie);
		}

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
					return StringUtil.convertToString(entity.getContent());
				}
			}
		} catch (Exception e) {
			httpPost.abort();
		}
		return null;
	}
	
	/**
	 * 引数のURLにHTTP POSTを行い、取得コンテンツを返す(Multipart)
	 * 
	 * @param url
	 * @param postData
	 * @param cookie
	 * @param imagePath
	 * @return レスポンス文字列、失敗したらnull
	 */
	public static String postMultipart(String url, List<NameValuePair> postData, List<String> cookies, String imagePath, HttpMultipartRequest.ProgressCallback callback) {
		HttpMultipartRequest request = new HttpMultipartRequest(url, postData, cookies, imagePath, getUserAgent(), callback);
		request.setConnectionTimeout(CONNECT_TIMEOUT_FOR_UPLOAD);
		request.setReadingTimeout(READ_TIMEOUT_FOR_UPLOAD);
		return request.send();
	}

	/**
	 * 引数のURLにHTTP POSTを行い、取得コンテンツを返す(Multipart)
	 * 
	 * @param url
	 * @param postData
	 * @param cookie
	 * @param file
	 * @return レスポンス文字列、失敗したらnull
	 */
	public static String postMultipart(String url, List<NameValuePair> postData, List<String> cookies, File file, HttpMultipartRequest.ProgressCallback callback) {
		HttpMultipartRequest request = new HttpMultipartRequest(url, postData, cookies, file, getUserAgent(), callback);
		request.setConnectionTimeout(CONNECT_TIMEOUT_FOR_UPLOAD);
		request.setReadingTimeout(READ_TIMEOUT_FOR_UPLOAD);
		return request.send();
	}
	
	public static InputStream postXML(String url, String xmlData) {
		return postXML(url, xmlData, null);
	}

	/** オートリダイレクトがオフになっていることに注意！ **/
	public static InputStream postXML(String url, String xmlData, List<String> cookies) {
		HttpClient httpclient = new DefaultHttpClient();
		// オートリダイレクト**オン**
		httpclient.getParams().setBooleanParameter(ClientPNames.HANDLE_REDIRECTS, true);
		httpclient.getParams().setParameter(CoreProtocolPNames.USE_EXPECT_CONTINUE, false);
		HttpParams httpParams = httpclient.getParams();
		HttpConnectionParams.setConnectionTimeout(httpParams, CONNECT_TIMEOUT);
		HttpConnectionParams.setSoTimeout(httpParams, READ_TIMEOUT);
		// UAが設定されないので必須
		HttpProtocolParams.setUserAgent(httpParams, "Android");
		HttpPost httpPost = new HttpPost(url);
		if( cookies != null ){
			for (String cookie : cookies) {
				httpPost.addHeader("Cookie", cookie);
			}
		}
		
		try {
			StringEntity reqEntity = new StringEntity(xmlData);
			httpPost.setEntity(reqEntity);
			httpPost.setHeader("Content-Type","application/xml; charset=UTF-8");
			HttpResponse response = httpclient.execute(httpPost);
			if (response != null) {
				HttpEntity entity = response.getEntity();
				if (entity != null) {
					return entity.getContent();
				}
			}
		} catch (Exception e) {
			httpPost.abort();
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
	
	
	public static List<String> createCookies(Config config) {
		List<String> cookies = new ArrayList<String>();
		cookies.add(config.getAndroidTokenCookieName() + "=" + config.generateToken());
		cookies.add(config.getSession().getName() + "=" + config.getSession().getSid());
		cookies.add(config.getAppVersionCookieName() + "=" + config.getVersionCode());
		cookies.add(config.getAppTypeCookieName() + "=" + config.getAppTypeCookieValue());
		if (Config.debuggable) {
			long currentTime = System.currentTimeMillis();
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
				cookies.add("_dyhsiuj" + "=" + value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			cookies.add("_yomr" + "=" + String.valueOf(currentTime));
		}
		return cookies;
	}
}
