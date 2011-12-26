package jp.colopl.libs;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.lang.Thread.UncaughtExceptionHandler;

import jp.colopl.util.AnalyticsUtil;

import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.os.Environment;
import android.util.Log;

public class MyUncaughtExceptionHandler implements UncaughtExceptionHandler{

    @SuppressWarnings("unused")
	private static final String TAG = "MyUncaughtExceptionHandler";
    private UncaughtExceptionHandler mDefaultUEH;
    private AnalyticsUtil mAnalytics;

    public MyUncaughtExceptionHandler(AnalyticsUtil analytics){
        mDefaultUEH = Thread.getDefaultUncaughtExceptionHandler();
        mAnalytics = analytics;
    }

    private File getTempFile() {
        final File path = new File( Environment.getExternalStorageDirectory(), "jp.colopl" );
        if (!path.exists()){
            path.mkdir();
        }
        return new File(path, "exception.log");
    }

    @Override
    public void uncaughtException(Thread th, Throwable ex) {
        try {
        	addAnalytics(th, ex);
            saveState(th, ex);
        }  catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        mDefaultUEH.uncaughtException(th, ex);

    }
    
    private void addAnalytics(Thread th, Throwable ex) {
		String className = ex.getClass().getName();
		mAnalytics.setCustomVar(AnalyticsUtil.SLOT_NO1, "exceptionName", className, AnalyticsUtil.SCOPE_PAGE);
		String versionName = mAnalytics.getVersionName();
		mAnalytics.trackPageView("/error/abort/" + className + "/a/" + versionName);
    }

    private void saveState(Thread th, Throwable ex) throws FileNotFoundException {
        File file = getTempFile();
        PrintWriter pw = null;
        pw = new PrintWriter(new FileOutputStream(file));
        StringBuilder sb = new StringBuilder();
        sb.append("----Thread-----\n");
        sb.append("Thread: ").append(th.toString()).append("\n");
        sb.append("----Exception-----").append("\n");
        sb.append("Class: ").append(ex.getClass().getCanonicalName()).append("\n");
        sb.append("Message: ").append(ex.getMessage()).append("\n");
        pw.print(sb.toString());
        StackTraceElement[] stacks = ex.getStackTrace();
        if( stacks != null ){
            sb.setLength(0);
            for( StackTraceElement st : stacks ){
                sb.append("     at ").append(st.toString()).append("\n");
            }
            pw.print(sb.toString());
        }
        pw.println("----Cause-----");
        Throwable cause = ex.getCause();
        if( cause == null ){
            pw.println("cause is null");
        }
        else{
            sb.setLength(0);
            sb.append("Class: ").append(cause.getClass().getCanonicalName()).append("\n");
            sb.append("Message: ").append(cause.getMessage()).append("\n");
            pw.print(sb.toString());
            StackTraceElement[] causeStacks = cause.getStackTrace();
            if( causeStacks != null ){
                sb.setLength(0);
                for( StackTraceElement ca : causeStacks ){
                    sb.append("     at ").append(ca.toString()).append("\n");
                }
                pw.print(sb.toString());
            }
        }
        pw.println("-------------------------------");
        pw.close();
    }

}
