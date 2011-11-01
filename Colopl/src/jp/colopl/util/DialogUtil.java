package jp.colopl.util;

import jp.colopl.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;

public class DialogUtil {
	
	public static void showImageReadErrorDialog(Context context, DialogInterface.OnClickListener clickListener) {
		showErrorDialog(context, R.string.image_read_error_title, R.string.image_read_error_message, clickListener);
	}

	public static void showImageReadErrorDialog(Context context) {
		showErrorDialog(context, R.string.image_read_error_title, R.string.image_read_error_message);
	}
	
	public static void showImageResizeErrorDialog(Context context) {
		showErrorDialog(context, R.string.image_resize_error_title, R.string.image_resize_error_message);
	}
	
	public static void showImageUploadErrorDialog(Context context) {
		showErrorDialog(context, R.string.image_upload_error_title, R.string.image_upload_error_message);
	}
	
		
	private static void showErrorDialog(Context context, int titleId, int messageId) {
		showErrorDialog(context, titleId, messageId, null);
	}
	
	private static void showErrorDialog(Context context, int titleId, int messageId, DialogInterface.OnClickListener clickListener) {
		new AlertDialog.Builder(context)
			.setTitle(titleId)
			.setIcon(R.drawable.kuma)
			.setMessage(messageId)
			.setCancelable(false)
			.setPositiveButton(R.string.ok, clickListener).show();
	}
}
