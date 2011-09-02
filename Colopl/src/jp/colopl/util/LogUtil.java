package jp.colopl.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import android.content.Context;
import android.os.Environment;
import android.text.format.DateFormat;
import android.util.Log;
import android.widget.Toast;

import jp.colopl.config.Config;

// デバッグ用ファイルへログを吐くクラス
public class LogUtil {

	private static final String TEMPORARY_LOG_FILENAME_FORMAT = "log.%s.txt";
	private static int logLevel = Log.VERBOSE;
	private static File file = null;
	private static BufferedWriter writer = null;
	
	private static boolean forceOutput = false;
	
	public static void setup(Context context){
		if( !forceOutput && !Config.debuggable ){
			return;
		}
		file = getLogFile(context);
	}

	private static File getLogFile(Context context) {
		final File path = new File( Environment.getExternalStorageDirectory(), context.getPackageName() );
		if (!path.exists()){
			path.mkdir();
		}
		String filename = String.format( LogUtil.TEMPORARY_LOG_FILENAME_FORMAT, DateFormat.format("yyyyMMdd", System.currentTimeMillis()));
		return new File(path, filename);
	}
	
	public static void setLevel(int _logLevel){
		logLevel = _logLevel;
	}

	public static void v(String tag, String text){
		logToFile(Log.VERBOSE, tag, text);
	}
	
	public static void d(String tag, String text){
		logToFile(Log.DEBUG, tag, text);
	}
	
	public static void i(String tag, String text){
		logToFile(Log.INFO, tag, text);
	}
	
	public static void w(String tag, String text){
		logToFile(Log.WARN, tag, text);
	}
	
	public static void e(String tag, String text){
		logToFile(Log.ERROR, tag, text);
	}
	
	public static void logToFile(int _logLevel, String tag, String text){
		if( !forceOutput && !Config.debuggable ){
			return;
		}
		if( _logLevel < logLevel ){
			return;
		}
		Log.println(_logLevel, tag, text);
		try{
			BufferedWriter buf = getWriter();
			if( buf == null){
				return;
			}
			String logText = formatLogText(_logLevel, tag, text);
			buf.write(logText);
			buf.newLine();
			buf.flush();
		} catch ( Exception ex){
			ex.printStackTrace();
		} 
	}
	
	public static void flush(){
		if( !forceOutput && !Config.debuggable ){
			return;
		}
		BufferedWriter buf = getWriter();
		if( buf != null ){
			try {
				buf.flush();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	private static BufferedWriter getWriter(){
		if( writer == null ){
			try{
				writer = new BufferedWriter(new FileWriter(file, true));
			} catch ( Exception ex){
				ex.printStackTrace();
			} 
		}
		return writer;
	}
	
	private static String formatLogText(int _logLevel, String tag, String text){
		String level = null;
		if( _logLevel == Log.ASSERT ){
			level = "ASSERT";
		}
		else if( _logLevel == Log.ERROR ){
			level = "ERROR";
		}
		else if( _logLevel == Log.WARN ){
			level = "WARN";
		}
		else if( _logLevel == Log.INFO ){
			level = "INFO";
		}
		else if( _logLevel == Log.DEBUG ){
			level = "DEBUG";
		}
		else {
			level = "VERBOSE";
		}
		StringBuilder builder = new StringBuilder();
		builder.append("[").append(level).append("][").append(tag).append("][").append(DateFormat.format("yyyy/MM/dd kk:mm:ss", System.currentTimeMillis())).append("] ")
				.append(text);
		return builder.toString();
	}
	
	public static void showToast(Context context, String text, int duration){
		if( !forceOutput && !Config.debuggable ){
			return;
		}
		Toast.makeText(context, text, duration).show();
	}
	
}
