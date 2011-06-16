package jp.colopl.util;


import java.io.BufferedReader;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;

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
import android.util.Log;


/**
 * This input stream won't read() after the underlying stream is exhausted.
 * http://code.google.com/p/android/issues/detail?id=14562
 */
final class DoneHandlerInputStream extends FilterInputStream {
    private boolean done;

    public DoneHandlerInputStream(InputStream stream) {
        super(stream);
    }

    @Override public int read(byte[] bytes, int offset, int count) throws IOException {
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
	 * URLからHTTP経由でコンテンツを取得
	 * 
	 * @param url 文字列URL
	 * @param cookie クッキー
	 * @return 取得コンテンツ
	 */
	public static String get(String url, String cookie) {
		URLConnection http = null;
		String content = null;
		try {
			http = new URL(url).openConnection();
			// Android 2.x以前(1.5,1.6)はUAが設定されないので必須
			http.setRequestProperty("User-Agent", "Android");
			((HttpURLConnection)http).setRequestMethod("GET");
			http.setUseCaches(false);
			http.setConnectTimeout(CONNECT_TIMEOUT);
			http.setReadTimeout(READ_TIMEOUT);
			if (cookie != null) {
				http.setRequestProperty("Cookie", cookie);
			}
			http.connect();
			InputStream stream = http.getInputStream();
			stream = new DoneHandlerInputStream(stream);
			content = getStreamContents(stream);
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
		HttpProtocolParams.setUserAgent(httpParams, "Android");
		HttpPost httpPost = new HttpPost(url);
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
					return getStreamContents(entity.getContent());
				}
			}
		} catch (Exception e) {
			httpPost.abort();
		}
		return null;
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
}
