package jp.colopl;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.json.JSONObject;

public class ColoplUtil {
	public static String readInputStream(InputStream in) {
		try {
			byte content[] = new byte[1024];
			in.read(content);
			in.close();
			return new String(content);
		} catch (Exception e) {
		}
		return null;
	}

	public static String getContentsHttp(String stringURL) {
		try {
			URL url = new URL(stringURL);
			HttpURLConnection http = (HttpURLConnection)url.openConnection();
			http.setRequestMethod("GET");
			http.setConnectTimeout(ColoplConfig.httpTimeout.connect);
			http.setReadTimeout(ColoplConfig.httpTimeout.read);
			http.connect();
			String content = readInputStream(http.getInputStream());
			http.disconnect();
			return content;
		} catch(Exception e) {
		}
		return null;
	}

	public static String getToken() {
		String contents = ColoplUtil.getContentsHttp(ColoplConfig.url.token);
		if (contents != null) {
			try {
				JSONObject json = new JSONObject(contents);
				if (json != null) {
					return json.getString("token");
				}
			} catch(Exception e) {
			}
		}
		return null;
	}

	public static String httpPost(String url, List<NameValuePair> postData) {
		HttpClient httpclient = new DefaultHttpClient();
		HttpParams httpParams = httpclient.getParams();
		HttpConnectionParams.setConnectionTimeout(httpParams, ColoplConfig.httpTimeout.connect);
		HttpConnectionParams.setSoTimeout(httpParams, ColoplConfig.httpTimeout.read);
		HttpPost httppost = new HttpPost(url);

		try {  
			httppost.setEntity(new UrlEncodedFormEntity(postData));
			HttpResponse response = httpclient.execute(httppost);  
			if (response != null) {
				HttpEntity entity = response.getEntity();
				if (entity != null) {
					return readInputStream(entity.getContent());
				}
			}
		} catch (Exception e) {  
		}
		return null;
	}

    public static byte[] encryptAes(String text) throws Exception {
        SecretKeySpec sksSpec = new SecretKeySpec(ColoplConfig.crypto.key.getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, sksSpec);
        return cipher.doFinal(text.getBytes());
    }

    public static String decryptAes(byte[] encrypted) throws Exception {
		SecretKeySpec sksSpec = new SecretKeySpec(ColoplConfig.crypto.key.getBytes(), "AES");
		Cipher cipher = Cipher.getInstance("AES");
		cipher.init(Cipher.DECRYPT_MODE, sksSpec);
		return new String(cipher.doFinal(encrypted));
    }
}
