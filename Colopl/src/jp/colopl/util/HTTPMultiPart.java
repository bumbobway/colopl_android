package jp.colopl.util;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jp.colopl.config.Config;

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.multipart.FilePart;
import org.apache.commons.httpclient.methods.multipart.MultipartRequestEntity;
import org.apache.commons.httpclient.methods.multipart.Part;
import org.apache.commons.httpclient.methods.multipart.StringPart;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.params.HttpProtocolParams;

public class HTTPMultiPart {

	public static boolean uploadFile(String postURL, String filePath, String mainToken, List<String> cookies) throws HttpException, IOException{
		boolean success = false;
		HttpClient client = new HttpClient();
		PostMethod post = new PostMethod(postURL);
				
		if( cookies != null ){
			for (String cookie : cookies) {
				post.addRequestHeader("Cookie", cookie);
			}
		}
		post.addRequestHeader("User-Agent", "Android");
		
		String responseURLString = null;


		File f = new File(filePath);
		Part [] parts = {new FilePart("file", f), new StringPart("mainToken", mainToken)};

		post.setRequestEntity(
		new MultipartRequestEntity(parts, post.getParams()));
		
		client.getHttpConnectionManager().getParams().setConnectionTimeout(5000);

		int status;
		status = client.executeMethod(post);
		if (status == HttpStatus.SC_OK) {
			byte [] responseBody = post.getResponseBody();
			responseURLString = new String(responseBody);
			success = true;
		}
		return success;
	}
}