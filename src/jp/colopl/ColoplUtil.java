package jp.colopl;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import android.util.Log;

public class ColoplUtil {
	public static String getContentsHttp(String stringURL) {
		try {
			URL url = new URL(stringURL);
			HttpURLConnection http = (HttpURLConnection)url.openConnection();
			http.setRequestMethod("GET");
			http.connect();
			InputStream in = http.getInputStream();
			byte b[] = new byte[1024];
			in.read(b);
			in.close();
			http.disconnect();
			return new String(b);
		} catch(Exception e) {
			Log.d("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~", "Error!!!!!");
			return null;
		}
	}
}
