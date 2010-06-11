package jp.colopl;

import java.io.InputStream;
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
import org.json.JSONException;
import org.json.JSONObject;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;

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
	public static String getContentsHttp(String stringURL, String cookie) {
		try {
			URL url = new URL(stringURL);
			HttpURLConnection http = (HttpURLConnection)url.openConnection();
			http.setRequestProperty("User-Agent", "Android");
			http.setRequestMethod("GET");
			http.setUseCaches(false);
			http.setConnectTimeout(ColoplConfig.httpTimeout.connect);
			http.setReadTimeout(ColoplConfig.httpTimeout.read);
			if (cookie != null) { http.setRequestProperty("Cookie", cookie); }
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
		String settings = ColoplUtil.getContentsHttp(ColoplConfig.url.settings, null);
		if (settings != null) {
			try {
				return new JSONObject(settings);
			} catch(JSONException e) {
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
		String contents = ColoplUtil.getContentsHttp(url, null);
		if (contents != null) {
			try {
				JSONObject json = new JSONObject(contents);
				if (json != null) {
					return json.getString("token");
				}
			} catch(JSONException e) {
			}
		}
		return null;
	}

	/**
	 * Jsonのresultの値をboolで返す
	 * 
	 * @param json コンテンツ
	 * @return 結果
	 */
	public static boolean getResult(String json) {
		if (json != null) {
			try {
				JSONObject obj = new JSONObject(json);
				if (obj != null) {
					return obj.getString("result").equals("ok");
				}
			} catch(JSONException e) {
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
		HttpProtocolParams.setUserAgent(httpParams, "Android");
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
	 * 引数のcontextにアラートを表示
	 * 
	 * @param context アラートを表示するコンテクスト
	 * @param title	  アラートのタイトル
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
		activity.setContentView(R.layout.webview);
		WebView webView = (WebView)activity.findViewById(R.id.webview);
		webView.clearCache(true);
		webView.setWebViewClient(new WebViewClient());
		webView.getSettings().setJavaScriptEnabled(true);
		webView.loadUrl(url);
	}

	/**
	 * 引数のurlとクッキーの名前から、該当するクッキーを返す
	 * 
	 * @param クッキーの値
	 */
	public static String getCookie(String url, String name) {
		CookieManager cookieManager = CookieManager.getInstance();
		String[] cookies = cookieManager.getCookie(url).split(";");
		for (int i=0; i<cookies.length; i++) {
			if (cookies[i].startsWith(name+"=")) {
				return cookies[i].substring(name.length()+1).trim();
			}
		}
		return null;
	}

	/**
	 * クッキーをセット
	 * 
	 * @param  context コンテキスト
	 * @param  domain  クッキーのドメイン
	 * @param  name    クッキーの名前
	 * @param  value   クッキーの値
	 */
	public static void setCookie(Context context, String domain, String name, String value) {
		CookieManager cookieManager = CookieManager.getInstance();
		String cookieString = name+"="+value+"; domain="+domain;
		cookieManager.setCookie(domain, cookieString); 
		CookieSyncManager.createInstance(context);
		CookieSyncManager.getInstance().sync();
	}
}
