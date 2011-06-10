package jp.colopl.util;

import java.io.FileNotFoundException;
import java.io.OutputStream;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.MediaStore.Audio.Media;

public class ImageUtil {
	public static void saveDataToExternalContent(Context context, byte[] data, String name)
			throws Exception {
		Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);

		ContentValues values = new ContentValues();
		values.put(Media.DISPLAY_NAME, name); 
		values.put(Media.MIME_TYPE, "image/jpeg"); // MIME
		Uri uri = context.getContentResolver().insert(Media.EXTERNAL_CONTENT_URI, values);
		try {
			OutputStream stream = context.getContentResolver()
					.openOutputStream(uri);
			bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
		} catch (Exception e) {
			throw e;
		}
	}
	
	public static void saveFileToExternalContent(Context context, String file, String name) {
		Bitmap bitmap = BitmapFactory.decodeFile(file);

		ContentValues values = new ContentValues();
		values.put(Media.DISPLAY_NAME, name);
		//values.put (Media.DESCRIPTION, "taken with Android"); // machine-dependent
		values.put(Media.MIME_TYPE, "image/jpeg"); // MIME
		String uriStr = MediaStore.Images.Media.insertImage(context.getContentResolver(), bitmap, name, null); 
			

	}
	
	public static boolean isSdCardWriteable() {
		String status = Environment.getExternalStorageState();
		if (status.equals(Environment.MEDIA_MOUNTED)) {
			return true;
		}
		return false;
	}
}
