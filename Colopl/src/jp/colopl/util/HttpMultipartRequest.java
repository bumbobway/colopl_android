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
	private static final String BOUNDARY = "----------V2ymHFg03ehbqgZCaKO6jy";
	private String url;
	private List<NameValuePair> postData;
	private List<String> cookies;
	private String imagePath;
	
	public HttpMultipartRequest(String url, List<NameValuePair> postData,
			List<String> cookies, String imagePath) {
		super();
		this.url = url;
		this.postData = postData;
		this.cookies = cookies;
		this.imagePath = imagePath;
	}

	private int connectionTimeout = 0; 
	private int readingTimeout = 0;
 
	public void setConnectionTimeout(int connectionTimeout) {
		this.connectionTimeout = connectionTimeout;
	}

	public void setReadingTimeout(int readingTimeout) {
		this.readingTimeout = readingTimeout;
	}
	
	private String getBoundaryMessage(List<NameValuePair> postData, String fileName) {
		StringBuffer res = new StringBuffer("--").append(BOUNDARY).append("\r\n");
 
		for (NameValuePair nv : postData) {
			res.append("Content-Disposition: form-data; name=\"").append(nv.getName()).append("\"\r\n")    
				.append("\r\n").append(nv.getValue()).append("\r\n")
				.append("--").append(BOUNDARY).append("\r\n");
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
			try {
				bo.close();
				if (fis != null) fis.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return bo.toByteArray();
	}
	
	public String send() {
		
		URLConnection conn = null;
 
		String res = null;

		try {
			conn = new URL(url).openConnection();
		
			conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + BOUNDARY);
 
			conn.setRequestProperty("User-Agent", "Android");
			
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
			File file =new File(imagePath);
			OutputStream os = conn.getOutputStream();
			os.write(getBoundaryMessage(postData, file.getName()).getBytes());
			os.write(getImageBytes(file));
			String endBoundary = "\r\n--" + BOUNDARY + "--\r\n";
			os.write(endBoundary.getBytes());
			os.close();
			
			// get response
			InputStream is = new DoneHandlerInputStream(conn.getInputStream());
			res = StringUtil.convertToString(is);
			
		} catch(Exception e) {
			Log.d("", e.getMessage());
		} finally {
			if (conn != null ) 
				((HttpURLConnection)conn).disconnect();
		}
		return res;
	}
}