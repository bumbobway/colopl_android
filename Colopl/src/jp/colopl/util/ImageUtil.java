package jp.colopl.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.MediaStore.Audio.Media;
import android.provider.MediaStore.Images;
import android.text.format.DateFormat;
import android.util.Log;

public class ImageUtil {
	
	private static final String TEMPORARY_IMAGE_FILENAME = "image.jpeg";
	public static final int SCALE_DOWN_SIZE = 640;
	public static final int THUMBNAIL_MAX_SIZE = 480;
	public static final int CROP_MAX_SIZE = 320;
	public static final int OUTPUT_QUALITY = 90;
	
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
			bitmap.compress(Bitmap.CompressFormat.JPEG, ImageUtil.OUTPUT_QUALITY, stream);
		} catch (Exception e) {
			throw e;
		}
	}
	
	public static void saveFileToExternalContent(Context context, String file, String name) {
		Bitmap bitmap = BitmapFactory.decodeFile(file);

		ContentValues values = new ContentValues();
		values.put(Media.DISPLAY_NAME, name);
		values.put(Media.MIME_TYPE, "image/jpeg"); // MIME
		MediaStore.Images.Media.insertImage(context.getContentResolver(), bitmap, name, null);
	}

	public static boolean isSdCardWriteable() {
		String status = Environment.getExternalStorageState();
		if (status.equals(Environment.MEDIA_MOUNTED)) {
			return true;
		}
		return false;
	}
	
	public static boolean isSdCardReadable() {
		String status = Environment.getExternalStorageState();
		if (status.equals(Environment.MEDIA_MOUNTED_READ_ONLY)) {
			return true;
		}
		return false;
	}
	public static String createName(long dateTaken) {  
        return DateFormat.format("yyyy-MM-dd_kk.mm.ss", dateTaken).toString();  
    } 
	
	public static String createNameFromDate() {  
        return createName(System.currentTimeMillis());  
    } 
	
	public static Uri addImageAsApplication(ContentResolver cr, Bitmap bitmap, String savePath) {  
	    long dateTaken = System.currentTimeMillis();  
	    String name = createName(dateTaken) + ".jpeg";  
	    return addImageAsApplication(cr, name, dateTaken, savePath, name, bitmap, null);  
	}  
	  
	public static Uri addImageAsApplication(ContentResolver cr, String name,  
	        long dateTaken, String directory,  
	        String filename, Bitmap source, byte[] jpegData) {  
	  
	    OutputStream outputStream = null;  
	    String filePath = directory + "/" + filename;  
	    try {  
	        File dir = new File(directory);  
	        if (!dir.exists()) {  
	            dir.mkdirs();  
	        }  
	        File file = new File(directory, filename);  
	        if (file.createNewFile()) {  
	            outputStream = new FileOutputStream(file);  
	            if (source != null) {  
	                source.compress(CompressFormat.JPEG, 90, outputStream);  
	            } else {  
	                outputStream.write(jpegData);  
	            }  
	        }  
	  
	    } catch (FileNotFoundException ex) {  
	        return null;  
	    } catch (IOException ex) {  
	        return null;  
	    } finally {  
	        if (outputStream != null) {  
	            try {  
	                outputStream.close();  
	            } catch (Throwable t) {  
	            }  
	        }  
	    }  
	      
	    ContentValues values = new ContentValues(7);  
	    values.put(Images.Media.TITLE, name);  
	    values.put(Images.Media.DISPLAY_NAME, filename);  
	    values.put(Images.Media.DATE_TAKEN, dateTaken);  
	    values.put(Images.Media.MIME_TYPE, "image/jpeg");  
	    values.put(Images.Media.DATA, filePath);  
	    return cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);  
	}
	
	public static File getTempFile(Context context) {
		final File path = new File( Environment.getExternalStorageDirectory(), context.getPackageName() );
		if (!path.exists()){
			path.mkdir();
		}
		return new File(path, ImageUtil.TEMPORARY_IMAGE_FILENAME);
	}
	
	public static Uri getTempFileUri(Context context) {
		File tempFile = ImageUtil.getTempFile(context);
		Uri uri = Uri.fromFile(tempFile);
		return uri;
	}
	

	public static Bitmap resizeBitmapByEdge(Bitmap bm, int maxEdge) {
		
		int width = bm.getWidth();
		int height = bm.getHeight();
		
		// 端を確認するため
		if (width == 0 || height == 0) {
			return bm;
		}
		
		if (width <= maxEdge && height <= maxEdge) {
			return bm;
		}
		
		if (maxEdge > bm.getWidth() || maxEdge > bm.getHeight()) {
			return null;
		}
		
		int newWidth = 0;
		int newHeight = 0;
		
		if (width > height) {
			newWidth = maxEdge;
			newHeight = (int)((float)maxEdge * (float)height/width);
		} else {
			newHeight = maxEdge;
			newWidth = (int)((float)maxEdge * (float)width/height);
		}
		
		float scaleWidth = ((float) newWidth) / width;
		float scaleHeight = ((float) newHeight) / height;

		Matrix matrix = new Matrix();
		matrix.postScale(scaleWidth, scaleHeight);
		
		return Bitmap.createBitmap(bm, 0, 0, width, height, matrix, false);
	}
	
	public static String convertToFilePath(Context context, Uri uri) {
		String[] columns = { MediaStore.Images.Media.DATA };  
        Cursor c = context.getContentResolver().query(uri, columns, null, null, null);  
        c.moveToFirst();
        return c.getString(0);
	}
	
	public static File convertImageUriToFile(Context context, Uri imageUri) {
		Cursor cursor = null;
		try {
			String[] proj = { MediaStore.Images.Media.DATA,
					MediaStore.Images.Media._ID,
					MediaStore.Images.ImageColumns.ORIENTATION };
			cursor = context.getContentResolver().query(
					imageUri, 
					proj, // Which columns to return
					null, // WHERE clause; which rows to return (all rows)
					null, // WHERE clause selection arguments (none)
					null); // Order-by clause (ascending by name)
			int file_ColumnIndex = cursor
					.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
			int orientation_ColumnIndex = cursor
					.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.ORIENTATION);
			if (cursor.moveToFirst()) {
				String orientation = cursor.getString(orientation_ColumnIndex);
				return new File(cursor.getString(file_ColumnIndex));
			}
			return null;
		} finally {
			if (cursor != null) {
				cursor.close();
			}
		}
	}
	
	public static int getExifRotationDegrees(String filePath) {
		
		int degrees = 0;
		try {
			Class<?> clazz = (Class<?>) Class.forName("android.media.ExifInterface");
			Constructor<?> exifIFConstructor = clazz.getConstructor(new Class[]{ String.class } );
			Object exifIFInstance = exifIFConstructor.newInstance(filePath);
			Method getAttributeIntMethod = clazz.getMethod("getAttributeInt", new Class[]{ String.class, int.class});
			
			final String TAG_ORIENTATION = (String) clazz.getDeclaredField("TAG_ORIENTATION").get(String.class);
			final int ORIENTATION_ROTATE_90 = (Integer) clazz.getDeclaredField("ORIENTATION_ROTATE_90").get(int.class);
			final int ORIENTATION_ROTATE_180 = (Integer) clazz.getDeclaredField("ORIENTATION_ROTATE_180").get(int.class);
			final int ORIENTATION_ROTATE_270 = (Integer) clazz.getDeclaredField("ORIENTATION_ROTATE_270").get(int.class);
			final int ORIENTATION_UNDEFINED = (Integer) clazz.getDeclaredField("ORIENTATION_UNDEFINED").get(int.class);

				int orientation = (Integer) getAttributeIntMethod.invoke( exifIFInstance, new Object[]{ TAG_ORIENTATION, new Integer(ORIENTATION_UNDEFINED) } );

				if (orientation == ORIENTATION_ROTATE_90)
					degrees = 90;
				else if (orientation == ORIENTATION_ROTATE_180)
					degrees = 180;
				else if (orientation == ORIENTATION_ROTATE_270)
					degrees = 270;
		} catch (Exception e) {

		}

		return degrees;
	}
	
    /*
     * BitmapをPNGに変換し、SDカードに保存する
     */
    public static void saveImageToExternelStoragy(Bitmap bmp, File dir, String fileName) {
    	
    	File file = new File(dir, fileName);
    	//ディレクトリがない場合は作成する。
    	if (!dir.exists()) {
    		dir.mkdirs();
    	}
    	
		try {
			OutputStream outStream = new FileOutputStream(file.getPath());
			bmp.compress(Bitmap.CompressFormat.PNG, 100, outStream);
			outStream.flush();
			outStream.close();
		} catch (Exception e) {
			e.printStackTrace();
			Log.e("SDカードに画像保存中にエラーーー", e.getMessage());
		}
    }
    
	/*
	 * SDカードからPNGを呼び出し、Bitmapを返す
	 */
    public static Bitmap getBitmapFromExternalStorage(File dir, String fileName) {
    	
    	Bitmap bmp = null;
    	
    	File file = new File(dir, fileName);
    	Log.e("getBitmapFromExternalStorage", file.getPath());
    	
    	//ファイルが存在しない場合はnullを返す
       	if (!file.exists()) {
       		Log.e("指定したファイルがSDカードに存在しません！！", file.getPath());
    		return bmp;
    	}
       	
    	try {
        	FileInputStream ips = new FileInputStream(file);
        	bmp = BitmapFactory.decodeStream(ips);
        } catch (Exception e) {
        	Log.e("SDカードからビットマップ作成エラー！！！！", e.getMessage());
        }
        
        return bmp;
    }
    
	/*
	 * Internalメモリーから画像のbyte配列をBitmapに変換し返す
	 */
	public static Bitmap getBitmapFromInternalStorage(Context context, String fileName) {
		Bitmap bmp = null;
		
    	try {
    		FileInputStream ips = context.openFileInput(fileName);
    		byte[] w = new byte[102400];
            int size=ips.read(w);
            ips.close();
            byte[] result = new byte[size];
            System.arraycopy(w,0,result,0,size);
//             Log.e("Internal内からビットマップ読み取り成功ー！！！！", file.getPath());
            return BitmapFactory.decodeByteArray(result,0,result.length);
        } catch (Exception e) {
        	e.printStackTrace();
        	Log.e("Internal内からビットマップ作成エラー！！！！", e.getMessage());
        }
        
        return bmp;
	}
	
    /*
     * Internal内に画像を保存する
     */
    public static void saveImageToInternalStoragy(Context context, Bitmap bmp, String fileName) {
    	
		try {
			FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE);//コロプラアプリのみ編集可能に
			fos.write(getByteFromBitmap(bmp));
			fos.flush();
			fos.close();
			Log.e("Internal画像保存成功！！！！！", fileName);
		} catch (Exception e) {
			Log.e("Internal画像保存失敗！！！！！", e.getMessage());
		}
    }
    
    /*
     * Bitmapからbyte配列へ変換する
     */
    public static byte[] getByteFromBitmap(Bitmap bmp) {
    	ByteArrayOutputStream bos = new ByteArrayOutputStream();
    	bmp.compress(CompressFormat.PNG, 100, bos);
    	return bos.toByteArray();
    }
    
}
