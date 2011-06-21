package jp.colopl.util;

import java.io.IOException;
import java.util.List;

public class HTTPMultiPart {

	public static boolean uploadFile(String postURL, String filePath, String mainToken, List<String> cookies) throws IOException{
		/*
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

		int status = client.executeMethod(post);
		if (status == HttpStatus.SC_OK) {
			byte [] responseBody = post.getResponseBody();
			responseURLString = new String(responseBody);
			success = true;
		}
		return success;*/
		return false;
	}
}