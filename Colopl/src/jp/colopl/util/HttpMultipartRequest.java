package jp.colopl.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;

import org.apache.http.NameValuePair;

import android.util.Log;

 
public class HttpMultipartRequest {
	
	public interface ProgressCallback {
		public void progress(int sentTotal, int dataSize);
	}
	
	private static final String TAG = "HttpMultipartRequest";
	private static final String BOUNDARY = "----------V2ymHFg03ehbqgZCaKO6jy";
	private String url;
	private String userAgent;
	private List<NameValuePair> postData;
	private List<String> cookies;
	private File file;
	private ProgressCallback mCallback;
	private int connectionTimeout = 15 * 60 * 1000; 
	private int readingTimeout = 15 * 60 * 1000;
	private static final int COUNT_UNIT_BYTES = 4096; // 4096 byteずつ write
	
	/**
	 * コンストラクタ
	 * @param url null不可
	 * @param postData null可
	 * @param cookies null可
	 * @param imagePath null不可
	 * @throws IllegalArgumentException 引数が間違っているとき
	 */
	public HttpMultipartRequest(String url, List<NameValuePair> postData,
			List<String> cookies, String imagePath, String userAgent, ProgressCallback callback) {
		this(url, postData, cookies, new File(imagePath), userAgent, callback);
	}

	/**
	 * コンストラクタ
	 * @param url null不可
	 * @param postData null可
	 * @param cookies null可
	 * @param file null不可
	 * @throws IllegalArgumentException 引数が間違っているとき
	 */
	public HttpMultipartRequest(String url, List<NameValuePair> postData,
			List<String> cookies, File file, String userAgent, ProgressCallback callback) {
		super();
		if (url == null || file == null) {
			throw new IllegalArgumentException();
		}
		this.url = url;
		this.postData = postData;
		this.cookies = cookies;
		this.file = file;
		this.userAgent = userAgent;
		this.mCallback = callback;
	}
	
	/**
	 * 接続タイムアウトを設定する(デフォルト15分)
	 * @param connectionTimeout
	 */
	public void setConnectionTimeout(int connectionTimeout) {
		this.connectionTimeout = connectionTimeout;
	}

	/**
	 * コンテンツ読み込みタイムアウトを設定する(デフォルト15分)
	 * @param readingTimeout
	 */
	public void setReadingTimeout(int readingTimeout) {
		this.readingTimeout = readingTimeout;
	}
	
	private String getBoundaryMessage(List<NameValuePair> postData, String fileName) {
		StringBuffer res = new StringBuffer("--").append(BOUNDARY).append("\r\n");
 
		if (postData != null) {
			for (NameValuePair nv : postData) {
				res.append("Content-Disposition: form-data; name=\"").append(nv.getName()).append("\"\r\n")    
					.append("\r\n").append(nv.getValue()).append("\r\n")
					.append("--").append(BOUNDARY).append("\r\n");
			}
		}
		String[] fileChunks = fileName.split("\\.");
		String fileType = "image/" + fileChunks[fileChunks.length - 1];
		res.append("Content-Disposition: form-data; name=\"file\"").append("; filename=\"").append(fileName).append("\"\r\n") 
			.append("Content-Type: ").append(fileType).append("\r\n\r\n");
 
		return res.toString();
	}
	
	private byte[] getImageBytes(File file) {
		byte[] b = new byte[10];
		FileInputStream fis = null;
		ByteArrayOutputStream bo = new ByteArrayOutputStream();
		try {
			fis = new FileInputStream(file);
			while(fis.read(b)>0){
				bo.write(b);
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try { bo.close(); } catch (IOException e) {}
			if (fis != null) try { fis.close(); } catch (IOException e) {}
		}
		return bo.toByteArray();
	}
	
	/**
	 * マルチパートデータを送る
	 * @return レスポンス
	 */
	public String send() {
		
		URLConnection conn = null;
 
		String res = null;

		try {
			conn = new URL(url).openConnection();
		
			conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + BOUNDARY);
 
			conn.setRequestProperty("User-Agent", userAgent);
			
			conn.setConnectTimeout(connectionTimeout);
			
			conn.setReadTimeout(readingTimeout);
			
			((HttpURLConnection)conn).setRequestMethod("POST");
			
			conn.setDoOutput(true);
			
			if (cookies != null) {
				StringBuffer cookieValue = new StringBuffer();
				for (String cookie : cookies) {
					cookieValue.append(cookie).append("; ");
				}
				conn.setRequestProperty("Cookie", cookieValue.toString());
			}
			
			conn.connect();
			
			// send data
			OutputStream os = conn.getOutputStream();
			os.write(getBoundaryMessage(postData, file.getName()).getBytes());
			byte[] imageBytes = getImageBytes(file);
			int total = imageBytes.length;
			for( int offset = 0; offset < total; ){  // 画像のデータは送信状況をコールバックさせる
				int sizeToSent = COUNT_UNIT_BYTES;
				if( offset + COUNT_UNIT_BYTES > total ){
					sizeToSent = total - offset;
				}
				os.write(imageBytes, offset, sizeToSent );
				offset += sizeToSent;
				if( mCallback != null ){
//					Log.e(TAG, "total = " + total + ", offset = " + offset + ", sizeToSent = " + sizeToSent);
					mCallback.progress(offset, total);
				}
			}
			String endBoundary = "\r\n--" + BOUNDARY + "--\r\n";
			os.write(endBoundary.getBytes());
			os.close();
			
			int respCode = ((HttpURLConnection)conn).getResponseCode();
			if (respCode == 200) {
				// get response
				InputStream is = new DoneHandlerInputStream(conn.getInputStream());
				res = StringUtil.convertToString(is);
			} 
		} catch(IOException e) {
			Log.d("", e.getMessage());
		} finally {
			if (conn != null ) 
				((HttpURLConnection)conn).disconnect();
		}
		return res;
	}
}