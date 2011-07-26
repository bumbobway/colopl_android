package jp.colopl.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import android.os.Environment;

public class CacheUtil {
	
	private static final String DIR_NAME = "/Android/data/jp.colopl/cache/menu";
	
	public static void save(String key, String value) {
		final File path = new File(Environment.getExternalStorageDirectory() + DIR_NAME);
		if (!path.exists()){
			path.mkdir();
		}
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter(new File(path, key)));
			bw.write(value);
			bw.close();
		} catch (IOException e) {
		}
		
	}
	
	public static String get(String key) {
		final File file = new File(Environment.getExternalStorageDirectory() + DIR_NAME, key);
		if (!file.exists()){
			return null;
		}
		long timegoesby = System.currentTimeMillis() - file.lastModified();
		// 1時間以上経過したキャッシュは削除する
		if (timegoesby > 60 * 60 * 1000) {
			file.delete();
			return null;
		}
		StringBuilder builder = null;
		try {
			BufferedReader br = new BufferedReader(new FileReader(file));
			builder = new StringBuilder();
			for (String line = null; (line = br.readLine()) != null;) {
				builder.append(line);
			}
			br.close();
		} catch (IOException e) {
		}
		if (builder == null || builder.length() == 0) {
			return null;
		}
		return builder.toString();
	}

	public static void removeAllMenuCache() {
		final File path = new File(Environment.getExternalStorageDirectory() + DIR_NAME);
		try{
			if( !path.exists() ){
				return;
			}
			File[] files = path.listFiles();
			for( File file: files){
				file.delete();
			}
		} catch (SecurityException ex){
		}
	}

}
