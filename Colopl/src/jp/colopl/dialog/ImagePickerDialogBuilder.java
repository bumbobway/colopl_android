package jp.colopl.dialog;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import jp.colopl.ColoplApplication;
import jp.colopl.R;
import jp.colopl.ScreenshotActivity;
import jp.colopl.R.drawable;
import jp.colopl.R.string;
import jp.colopl.util.ImageUtil;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Picture;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.WebView;

public class ImagePickerDialogBuilder {
	
	public static final int CHOICE_CAPTURE = 0x01;	
	public static final int CHOICE_FOLDER = 0x02;
	public static final int CHOICE_CAMERA = 0x04;
	protected static final String TAG = "ImagePickerDialogBuilder";

		private ArrayList<String> itemStrings = new ArrayList<String>();
		private ArrayList<Integer> itemIds = new ArrayList<Integer>();
		
		private Activity activity;
		private WebView webView;

		public ImagePickerDialogBuilder(Activity activity, WebView webView){
			this.activity = activity;
			this.webView = webView;
		}
		
		public AlertDialog create(ImagePickerDialogCallback callback){
			return create( CHOICE_FOLDER | CHOICE_CAMERA, callback );
		}

		public AlertDialog create(int option, final ImagePickerDialogCallback callback){
			
			if( (option & CHOICE_FOLDER) != 0x00 ){
				itemStrings.add( activity.getString(R.string.image_picker_dialog_folder) );
				itemIds.add(CHOICE_FOLDER);
			}
			if( (option & CHOICE_CAMERA) != 0x00 ){
				itemStrings.add( activity.getString(R.string.image_picker_dialog_camera) );
				itemIds.add(CHOICE_CAMERA);
			}
			
			return new AlertDialog.Builder(activity)
				.setIcon(R.drawable.spacedog)
				.setTitle(R.string.image_picker_dialog_title)
				.setNeutralButton(android.R.string.cancel, null)
				.setItems((String[])itemStrings.toArray(new String[itemStrings.size()]) , new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int which) {
						if( which < 0 ){
							// ダイアログのボタン が押された時はここに来ないはず
							return;
						}
						int itemId = itemIds.get(which);
						if( itemId == CHOICE_CAPTURE ){
							if( callback != null ){
								Picture picture = webView.capturePicture();
								callback.onWebViewCaptured(picture);
							}
							else {
								Log.d(TAG, "[CHOICE_CAPTURE] callback is null. skip");
							}
						}
						else if( itemId == CHOICE_FOLDER ){
							startImageGallery(activity);
						}
						else {
							startCamera();
						}
					}
				})
				.create();
		}
	
		public static void startImageGallery(Activity a){
			Intent intent = new Intent(Intent.ACTION_GET_CONTENT); // アクションとしてピックを指定する
			intent.setType("image/*"); // タイプとしてimageを指定、要するに画像をピックするインテントを作成
			intent.putExtra("crop", "true");
			intent.putExtra("outputX", ImageUtil.CropMaxEdge); // CropMaxEdge x CropMaxEdge pixels
			intent.putExtra("outputY", ImageUtil.CropMaxEdge);
			intent.putExtra("aspectX", 1); // 1:1 aspect ratio
	        intent.putExtra("aspectY", 1);
			intent.putExtra("scale", true); // scale down to 160x160
			intent.putExtra("noFaceDetection", true); // don't need this
			intent.putExtra("return-data", true); // return data as Bitmap (only do for small images)
			a.startActivityForResult(intent, ColoplApplication.REQUEST_CHOICE_IMAGE); // アクティビティのスタート　
		}
		
		
		private void startCamera(){
			Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
			intent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(ImageUtil.getTempFile(activity.getApplicationContext())));
			activity.startActivityForResult(intent, ColoplApplication.REQUEST_CAMERA_CAPTURE);
		}
}
