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

import jp.colopl.image.exception.ImageResizeException;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.drawable.NinePatchDrawable;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.NinePatch;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.MediaStore.Audio.Media;
import android.provider.MediaStore.Images;
import android.text.format.DateFormat;
import android.util.Log;

public class ImageUtil {
	
	private static final String TEMPORARY_IMAGE_FILENAME = "image.jpeg";
	private static final String TEMPORARY_ORIGINAL_IMAGE_FILENAME = "original.jpeg";
	public static final int SCALE_DOWN_SIZE = 640;
	public static final int THUMBNAIL_MAX_SIZE = 480;
	public static final int CROP_MAX_SIZE = 320;
	public static final int OUTPUT_QUALITY = 90;

	public static NinePatchDrawable getNinePatchDrawable(Resources res, int resId) {
        Bitmap bitmap = getBitmapUnscaled(res, resId);
        NinePatch np = new NinePatch(bitmap, bitmap.getNinePatchChunk(), null);
        return new NinePatchDrawable(res, np);
    }
	
	public static Bitmap getBitmapUnscaled(Resources res, int resId) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inDensity = opts.inTargetDensity = res.getDisplayMetrics().densityDpi;
        Bitmap bitmap = BitmapFactory.decodeResource(res, resId, opts);
        return bitmap;
    }
    
	public static Bitmap getScaledBitmapFromResource(Resources res, int resId, int newWidth, int newHeight) {
		return getResizedBitmap(BitmapFactory.decodeResource(res, resId), newWidth, newHeight);
    }
    
	public static Bitmap getResizedBitmap(Bitmap bm, int newWidth, int newHeight) {

		int width = bm.getWidth();
		int height = bm.getHeight();

		float scaleWidth = ((float) newWidth) / width;
		float scaleHeight = ((float) newHeight) / height;

		// create a matrix for the manipulation
		Matrix matrix = new Matrix();
		
		// resize the bit map
		matrix.postScale(scaleWidth, scaleHeight);

		// recreate the new Bitmap
		Bitmap resizedBitmap = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, false);

		return resizedBitmap;
	}
	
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
	
	public static final String DATE_PATTERN = "yyyy-MM-dd_kk.mm.ss"; 
	
	public static String createName(long dateTaken) {  
        return DateFormat.format(DATE_PATTERN, dateTaken).toString();  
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
		return getTempFile(context, ImageUtil.TEMPORARY_IMAGE_FILENAME);
	}

	public static File getTempOriginalFile(Context context) {
		return getTempFile(context, ImageUtil.TEMPORARY_ORIGINAL_IMAGE_FILENAME);
	}

	public static File getTempFile(Context context, String fileName) {
		final File path = new File( Environment.getExternalStorageDirectory(), context.getPackageName() );
		if (!path.exists()){
			path.mkdir();
		}
		return new File(path, fileName);
	}
	
	public static Uri getTempFileUri(Context context) {
		File tempFile = ImageUtil.getTempFile(context);
		Uri uri = Uri.fromFile(tempFile);
		return uri;
	}
	
	public static Bitmap getSquareImage(Bitmap bm, int maxEdge) throws ImageResizeException {

		Bitmap resizedImage = null;

		if (bm.getWidth() > maxEdge && bm.getHeight() > maxEdge) { 
			resizedImage = ImageUtil.resizeBitmapByEdge(bm, maxEdge);
		} else {
			resizedImage = bm;
		}
		
		int newWidth = resizedImage.getWidth();
		int newHeight = resizedImage.getHeight();
		int cropAmount = Math.abs(newWidth - newHeight);
		int startX, startY;
		if (newWidth > newHeight) {
			startX = cropAmount / 2;
			startY = 0;
		} else {
			startX = 0;
			startY = cropAmount / 2;
		}
		
		// 端を確認するため
		int squareEdge = Math.min(Math.min(newWidth, newHeight), maxEdge);
		if (startX + squareEdge > resizedImage.getWidth()) {
			throw new ImageResizeException();
		} else if (startY + squareEdge > resizedImage.getHeight()) {
			throw new ImageResizeException();
		}
		
		// If both edges are the same size, then we're already done!
		if (newWidth == newHeight) {
			return resizedImage;
		}
		
		// cut off longer edges
		Bitmap squareImage = Bitmap.createBitmap(resizedImage, startX, startY, squareEdge, squareEdge);
//		resizedImage.recycle();
		return squareImage;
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
        if( c == null ){
        	return null;
        }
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
    public static Boolean saveImageToExternelStoragy(Bitmap bmp, File dir, String fileName) {
    	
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
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
    }
    
	/*
	 * SDカードからPNGを呼び出し、Bitmapを返す
	 */
    public static Bitmap getBitmapFromExternalStorage(File dir, String fileName) {
    	
    	Bitmap bmp = null;
    	
    	//SDカードで読み書き付加な場合nullを返す
    	if (!isSdCardWriteable()) return bmp;
    	
    	File file = new File(dir, fileName);
    	
    	//ファイルが存在しない場合はnullを返す
       	if (!file.exists()) {
    		return bmp;
    	}
       	
    	try {
        	FileInputStream ips = new FileInputStream(file);
        	bmp = BitmapFactory.decodeStream(ips);
        	return bmp;
        } catch (Exception e) {
        	e.printStackTrace();
        	return bmp;
        }
        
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
            return BitmapFactory.decodeByteArray(result,0,result.length);
        } catch (Exception e) {
        	e.printStackTrace();
        	return bmp;
        }
        
	}
	
    /*
     * Internal内に画像を保存する
     */
    public static Boolean saveImageToInternalStoragy(Context context, Bitmap bmp, String fileName) {
    	
		try {
			FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE);//コロプラアプリのみ編集可能に
			fos.write(getByteFromBitmap(bmp));
			fos.flush();
			fos.close();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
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
    
    /**
     * 画像ファイルの情報を登録する
     * @param context
     * @param file
     */
    public static void saveImageInfo(Context context, File file) {
		if (file.exists()) {
			ContentValues values = new ContentValues();
			values.put(MediaStore.Images.Media.TITLE, file.getName());
			values.put(MediaStore.Images.Media.DISPLAY_NAME, file.getName());
			values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
			values.put(MediaStore.Images.Media.DATA, file.getAbsolutePath());
			values.put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis());
			values.put(MediaStore.Images.Media.SIZE, file.length());
			ContentResolver contentResolver = context.getContentResolver();
			String[] projection = {MediaStore.Images.Media._ID,MediaStore.Images.Media.DATA};
			Cursor cursor = contentResolver.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, projection, MediaStore.Images.Media.DATA + " = ?", new String[] { file.getAbsolutePath() }, null);
			if (cursor.getCount() != 0) {
				cursor.moveToFirst();
				contentResolver.update(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values, MediaStore.Images.Media._ID + " = ?", new String[] { cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media._ID)) });
				cursor.close();
			} else {
				contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
			}
		}
    }

}
