package jp.colopl.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import android.os.Environment;

public class CacheUtil {
	
	public static void save(String key, String value) {
		final File path = new File(Environment.getExternalStorageDirectory() + "/jp.colopl/cache");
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
		final File file = new File(Environment.getExternalStorageDirectory() + "/jp.colopl/cache", key);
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
		if (builder == null) {
			return null;
		}
		return builder.toString();
	}
}
