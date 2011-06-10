package jp.colopl.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;

import org.apache.http.NameValuePair;

 
public class HttpMultipartRequest {
	private static final String BOUNDARY = "----------V2ymHFg03ehbqgZCaKO6jy";
	private String url;
	private List<NameValuePair> postData;
	private String fileName;
	private byte[] fileBytes;
	private String cookie;
	
	public HttpMultipartRequest(String url, List<NameValuePair> postData,
			String fileName, byte[] fileBytes, String cookie) {
		super();
		this.url = url;
		this.postData = postData;
		this.fileName = fileName;
		this.fileBytes = fileBytes;
		this.cookie = cookie;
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
		String[] fileChunks = fileName.split(".");
		String fileType = "image/" + fileChunks[fileChunks.length - 1];
		res.append("Content-Disposition: form-data; name=\"image_upload\"").append("; filename=\"").append(fileName).append("\"\r\n") 
			.append("Content-Type: ").append(fileType).append("\r\n\r\n");
 
		return res.toString();
	}
 
	private byte[] createPostBytes(String boundaryMessage, byte[] fileBytes) {
		String endBoundary = "\r\n--" + BOUNDARY + "--\r\n";
		 
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
 
		byte[] bytes = null;
		
		try {
			bos.write(boundaryMessage.getBytes());
			bos.write(fileBytes);
			bos.write(endBoundary.getBytes());
			bytes = bos.toByteArray();
		} catch (IOException e) {
			//
		} finally {
			try {
				bos.close();
			} catch (IOException e) {
				//
			}
		}
		return bytes;
	}
	
	public String send() {
		
		String boundaryMessage = getBoundaryMessage(postData, fileName);
		 
		byte[] postBytes = createPostBytes(boundaryMessage, fileBytes);
		
		if (postBytes == null) return null;
		
		URLConnection conn = null;
 
		String res = null;

		try {
			conn = new URL(url).openConnection();
		
			conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + BOUNDARY);
 
			conn.setRequestProperty("User-Agent", "Android");
			
			conn.setConnectTimeout(connectionTimeout);
			
			conn.setReadTimeout(readingTimeout);
			
			((HttpURLConnection)conn).setRequestMethod("POST");
			
			if (cookie != null) {
				conn.setRequestProperty("Cookie", cookie);
			}
			
			conn.connect();
			
			// send data
			OutputStream os = conn.getOutputStream();
			os.write(postBytes);
			os.close();
			
			// get response
			InputStream is = new DoneHandlerInputStream(conn.getInputStream());
			res = StringUtil.convertToString(is);
			
		} catch(Exception e) {
			// do nothing
		} finally {
			if (conn != null ) 
				((HttpURLConnection)conn).disconnect();
		}
		return res;
	}
}