package jp.colopl.util;

import java.io.FileNotFoundException;
import java.io.IOException;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

public class ContentResolverUtil {

	
	private static final String TAG = "ContentResolverUtil";

	public static Bitmap getBitmapFromMedia(Context context, Uri contentUri){
		Bitmap bitmap = null;
		try {
			bitmap = MediaStore.Images.Media.getBitmap(context.getContentResolver(), contentUri);
		} catch (FileNotFoundException e) {
			Log.d(TAG, e.toString());
		} catch (IOException e) {
			Log.d(TAG, e.toString());
		}
		return bitmap;
	}
}
