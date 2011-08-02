package jp.colopl.dialog;

import jp.colopl.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;

public class ErrorDialogBuilder{

	public static AlertDialog create(Context context, int titleRid, int messageRid){
		return create(context, context.getString(titleRid), context.getString(messageRid));
	}

	public static AlertDialog create(Context context, String title, String message) {
		return 	new AlertDialog.Builder(context)
			.setTitle(title)
			.setIcon(R.drawable.error_kuma)
			.setMessage(message)
			.setNeutralButton(R.string.ok, null)
			.create();
	}
	
	public static Runnable generateRunnable(Activity activity, int titleRid, int messageRid){
		return generateRunnable(activity, activity.getString(titleRid), activity.getString(messageRid));
	}
	
	public static Runnable generateRunnable(final Activity activity, final String title, final String message){
		return new Runnable(){
			@Override
			public void run() {
				ErrorDialogBuilder.create(activity, title, message).show();
			}
		};
	}

}