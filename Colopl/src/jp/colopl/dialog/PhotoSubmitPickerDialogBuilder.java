package jp.colopl.dialog;

import jp.colopl.ColoplApplication;
import jp.colopl.util.ImageUtil;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.webkit.WebView;

public class PhotoSubmitPickerDialogBuilder extends AbstractImagePickerDialogBuilder {

	public PhotoSubmitPickerDialogBuilder(Activity activity, WebView webView) {
		super(activity, webView);
	}

	@Override
	protected void startImageGallery(){
		Intent intent = new Intent(Intent.ACTION_PICK); // アクションとしてピックを指定する
		intent.setType("image/*"); // タイプとしてimageを指定、要するに画像をピックするインテントを作成
		startActivityForResult(intent, ColoplApplication.REQUEST_CHOICE_IMAGE_FOR_SUBMIT); // アクティビティのスタート　
	}
	
	@Override
	protected void startCamera(){
		Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
		intent.putExtra("return-data", true);
		intent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(ImageUtil.getTempFile(getApplicationContext())));
		startActivityForResult(intent, ColoplApplication.REQUEST_CAMERA_CAPTURE_FOR_SUBMIT);
	}
}
