package jp.colopl.dialog;

import java.util.ArrayList;

import jp.colopl.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Picture;
import android.util.Log;
import android.webkit.WebView;

public abstract class AbstractImagePickerDialogBuilder {
	
	public static final int CHOICE_CAPTURE = 0x01;	
	public static final int CHOICE_FOLDER = 0x02;
	public static final int CHOICE_CAMERA = 0x04;
	protected static final String TAG = "ImagePickerDialogBuilder";

	private ArrayList<String> itemStrings = new ArrayList<String>();
	private ArrayList<Integer> itemIds = new ArrayList<Integer>();
	
	private Activity activity;
	private WebView webView;

	public AbstractImagePickerDialogBuilder(Activity activity, WebView webView){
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
			.setIcon(R.drawable.kuma)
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
						startImageGallery();
					}
					else {
						startCamera();
					}
				}
			})
			.create();
	}

	abstract protected void startImageGallery();
	
	abstract protected void startCamera();
	
	protected void startActivityForResult(Intent intent, int requestCode) {
		activity.startActivityForResult(intent, requestCode);
	}
	
	protected Context getApplicationContext() {
		return activity.getApplicationContext();
	}
	
	protected Activity getActivity() {
		return activity;
	}
}
