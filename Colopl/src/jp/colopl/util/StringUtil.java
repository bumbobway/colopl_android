package jp.colopl.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.message.BasicNameValuePair;

import android.net.Uri;
import android.util.Log;

public class StringUtil {
	private static final String TAG = "StringUtil";

	/**
	 * ストリームを読み込んで、文字列を返す
	 * 
	 * @param in ストリーム
	 * @return 文字列
	 */
    public static String convertToString(InputStream stream) {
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
           Log.e("StringUtil Error:", e.getMessage());
        } catch(IOException e) {
           Log.e("StringUtil Error:", e.toString());
        } finally {
            try { stream.close(); } catch(IOException e) {}
            if (bufferReader != null) try { bufferReader.close(); } catch(IOException e) {
            	Log.e("StringUtil:", e.toString());
            }
        }
        return null;
    }

	public static String getQueryParamter(String url, String param) {
		List<NameValuePair> params = null;
		try {
			URI uri = new URI(url);
			params = URLEncodedUtils.parse( uri, "UTF-8");
		} catch (URISyntaxException e) {
			Log.e(TAG, "failed to new URI object. url = " + url + ", Exception = " + e.toString());
			return null;
		}
		if( params == null ){
			return null;
		}
		for( NameValuePair nvp : params ){
			String name = nvp.getName();
			String value = nvp.getValue();
			if( name.equals(param) ) {
				return value;
			}
		}
		return null;
	}

	public static boolean isMarketUrl(String url) {
		Uri uri = Uri.parse(url);
		String host = uri.getHost();
		String scheme = uri.getScheme();
		return scheme.equals("auonemkt") || scheme.equals("market") || host.endsWith("market.auone.jp") || host.endsWith("market.android.com");
	}

	public static boolean isSameHost(String appUrlStr, String nowUrlStr) {
		if( appUrlStr == null || nowUrlStr == null ){
			return false;
		}
		
		Uri appUrl = Uri.parse(appUrlStr);
		if (appUrl.getHost() == null) {
			return false;
		}
		
		Uri nowUrl = Uri.parse(nowUrlStr);		
		if (nowUrl.getHost() == null) {
			return false;
		}
		
		return appUrl.getHost().equals(nowUrl.getHost());
	}

}
