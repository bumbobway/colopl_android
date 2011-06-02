package jp.colopl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.webkit.WebView;

public class ImagePickerDialogBuilder {
	
	public static final int CHOICE_CAPTURE = 0x01;	
	public static final int CHOICE_FOLDER = 0x02;
	public static final int CHOICE_CAMERA = 0x04;

		private ArrayList<String> itemStrings = new ArrayList<String>();
		private ArrayList<Integer> itemIds = new ArrayList<Integer>();
		
		private Context context;
		private WebView webView;

		public ImagePickerDialogBuilder(Context context, WebView webView){
			this.context = context;
			this.webView = webView;
		}
		
		public AlertDialog create(){
			return create( CHOICE_CAPTURE | CHOICE_FOLDER | CHOICE_CAMERA );
		}

		public AlertDialog create(int option){
			
			if( (option & CHOICE_CAPTURE) != 0x00 ){
				itemStrings.add( context.getString(R.string.image_picker_dialog_capture) );
				itemIds.add(CHOICE_CAPTURE);
			}
			if( (option & CHOICE_FOLDER) != 0x00 ){
				itemStrings.add( context.getString(R.string.image_picker_dialog_folder) );
				itemIds.add(CHOICE_FOLDER);
			}
			if( (option & CHOICE_CAMERA) != 0x00 ){
				itemStrings.add( context.getString(R.string.image_picker_dialog_camera) );
				itemIds.add(CHOICE_CAMERA);
			}
			
			return new AlertDialog.Builder(context)
				.setIcon(R.drawable.spacedog)
				.setTitle(R.string.image_picker_dialog_title)
				.setItems((String[])itemStrings.toArray(new String[itemStrings.size()]) , new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int which) {
						if( which < 0 ){
							// ダイアログのボタン が押された時はここに来ないはず
							return;
						}
						int itemId = itemIds.get(which);
						if( itemId == CHOICE_CAPTURE ){
							((ColoplApplication) context.getApplication()).screenShot = webView.capturePicture(); 
						    Intent intent = new Intent(this, ScreenshotActivity.class);	
						    
						    intent.putExtra(ScreenshotActivity.PictureWidth, webView.getWidth());
						    intent.putExtra(ScreenshotActivity.PictureHeight, webView.getHeight());
						    int scrollY = webView.getScrollY();
							intent.putExtra(ScreenshotActivity.PictureOffset, scrollY);
							startActivity(intent);
						}
						else if( itemId == CHOICE_FOLDER ){
							itemId = 1;
						}
						else {
							itemId = 1;
							// CHOICE_CAMERA
						}
					}
				})
				.create();
		}
	
}
