package jp.colopl.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.Set;

import com.github.droidfu.cachefu.AbstractCache;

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


	// Copy from latest CacheHelper.java
	//   see: https://github.com/kaeppler/droid-fu/blob/master/src/main/java/com/github/droidfu/cachefu/CacheHelper.java
    public static void removeAllWithStringPrefix(AbstractCache<String, ?> cache, String urlPrefix) {
        Set<String> keys = cache.keySet();

        for (String key : keys) {
            if (key.startsWith(urlPrefix)) {
                cache.remove(key);
            }
        }

        if (cache.isDiskCacheEnabled()) {
            removeExpiredCache(cache, urlPrefix);
        }
    }

	// Copy from latest CacheHelper.java
	//   see: https://github.com/kaeppler/droid-fu/blob/master/src/main/java/com/github/droidfu/cachefu/CacheHelper.java
	public static void removeExpiredCache(final AbstractCache<String, ?> cache, final String urlPrefix) {
        final File cacheDir = new File(cache.getDiskCacheDirectory());

        if (!cacheDir.exists()) {
            return;
        }

        File[] list = cacheDir.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String filename) {
                return dir.equals(cacheDir)
                        && filename.startsWith(cache.getFileNameForKey(urlPrefix));
            }
        });

        if (list == null || list.length == 0) {
            return;
        }

        for (File file : list) {
            file.delete();
        }
    }
}
