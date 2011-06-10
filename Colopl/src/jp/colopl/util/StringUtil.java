package jp.colopl.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;

import android.util.Log;

public class StringUtil {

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
}
