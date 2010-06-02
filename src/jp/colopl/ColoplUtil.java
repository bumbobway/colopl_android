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

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.webkit.WebView;

// Colopl utility class
public class ColoplUtil {

	/**
	 * ストリームを読み込んで、切断し、取得コンテンツを返す
	 * 
	 * @param in ストリーム
	 * @return コンテンツ
	 */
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

	/**
	 * URLからHTTP経由でコンテンツを取得
	 * 
	 * @param stringURL 文字列URL
	 * @return コンテンツ
	 */
	public static String getContentsHttp(String stringURL) {
		try {
			URL url = new URL(stringURL);
			HttpURLConnection http = (HttpURLConnection)url.openConnection();
			http.setRequestMethod("GET");
			http.setUseCaches(false);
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

	/**
	 * サーバーから設定情報の取得
	 * 
	 * @return 設定情報
	 */
	public static JSONObject getSettings() {
		String settings = ColoplUtil.getContentsHttp(ColoplConfig.url.settings);
		if (settings != null) {
			try {
				return new JSONObject(settings);
			} catch(Exception e) {
				Log.d("getSettings", "Exception", e);
			}
		}
		return null;
	}

	/**
	 * サーバーからトークンを取得
	 * 
	 * @param URL
	 * @return ワンタイムトークン
	 */
	public static String getToken(String url) {
		String contents = ColoplUtil.getContentsHttp(url);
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

	/**
	 * 文字列型のjsonデータから結果をパースして返す
	 * 
	 * @param json コンテンツ
	 * @return 結果
	 */
	public static boolean getResult(String json) {
		if (json != null) {
			try {
				JSONObject obj = new JSONObject(json);
				if (obj != null) {
					return obj.getString("result").equals("true");
				}
			} catch(Exception e) {
			}
		}
		return false;
	}

	/**
	 * 引数のURLにHTTP POSTを行い、リスポンスコンテンツを返す
	 * 
	 * @param url 文字列型のURL
	 * @param postData 送信データ
	 * @return リスポンスコンテンツ
	 */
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


	/**
	 * 引数の文字列をAESで暗号化
	 * 
	 * @param text 暗号化したい文字列
	 * @return 暗号化したバイト列
	 */
    public static byte[] encryptAes(String text) throws Exception {
        SecretKeySpec sksSpec = new SecretKeySpec(ColoplConfig.crypto.key.getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, sksSpec);
        return cipher.doFinal(text.getBytes());
    }

	/**
	 * 引数のバイト列をAES暗号で復元
	 * 
	 * @param encrypted 復元したい暗号データ
	 * @return 復元された暗号データ
	 */
    public static String decryptAes(byte[] encrypted) throws Exception {
		SecretKeySpec sksSpec = new SecretKeySpec(ColoplConfig.crypto.key.getBytes(), "AES");
		Cipher cipher = Cipher.getInstance("AES");
		cipher.init(Cipher.DECRYPT_MODE, sksSpec);
		return new String(cipher.doFinal(encrypted));
    }

	/**
	 * 引数のcontextにアラートを表示
	 * 
	 * @param context アラートを表示するコンテクスト
	 * @param title   アラートのタイトル
	 * @param message アラートのメッセージ
	 */
	public static void alert(Context context, String title, String message) {
		new AlertDialog.Builder(context)
			.setTitle(title)
			.setMessage(message)
			.setCancelable(true)
			.setNeutralButton(android.R.string.ok,
			  new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface dialog, int whichButton){}
		}).show();
	}

	/**
	 * 引数のURLをwebViewで表示
	 * 
	 * @param 表示するURL
	 */
	public static void loadWebView(Activity activity, String url) {
		activity.setContentView(R.layout.main);
		WebView webView = (WebView)activity.findViewById(R.id.webview);
		webView.setWebViewClient(new android.webkit.WebViewClient());
		webView.getSettings().setJavaScriptEnabled(true);
		webView.loadUrl(url);
	}
}
