package jp.colopl.util;

import jp.colopl.R;
import android.app.AlertDialog;
import android.content.Context;

public class DialogUtil {
	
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
		new AlertDialog.Builder(context)
			.setTitle(titleId)
			.setIcon(R.drawable.spacedog)
			.setMessage(messageId)
			.setCancelable(false)
			.setPositiveButton(R.string.ok, null).show();
	}
}
