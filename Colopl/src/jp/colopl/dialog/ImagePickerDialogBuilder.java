package jp.colopl.dialog;

import jp.colopl.ColoplApplication;
import jp.colopl.util.ImageUtil;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.webkit.WebView;

public class ImagePickerDialogBuilder extends AbstractImagePickerDialogBuilder {

	public ImagePickerDialogBuilder(Activity activity, WebView webView) {
		super(activity, webView);
	}

	@Override
	protected void startImageGallery(){
		Intent intent = new Intent(Intent.ACTION_GET_CONTENT); // アクションとしてピックを指定する
		intent.setType("image/*"); // タイプとしてimageを指定、要するに画像をピックするインテントを作成
		intent.putExtra("crop", "true");
		intent.putExtra("outputX", ImageUtil.CROP_MAX_SIZE); // CropMaxEdge x CropMaxEdge pixels
		intent.putExtra("outputY", ImageUtil.CROP_MAX_SIZE);
		intent.putExtra("aspectX", 1); // 1:1 aspect ratio
        intent.putExtra("aspectY", 1);
		intent.putExtra("scale", true); // scale down to 160x160
		intent.putExtra("noFaceDetection", true); // don't need this
		intent.putExtra("return-data", true); // return data as Bitmap (only do for small images)
		startActivityForResult(intent, ColoplApplication.REQUEST_CHOICE_IMAGE); // アクティビティのスタート　
	}
	
	@Override
	protected void startCamera(){
		Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
		intent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(ImageUtil.getTempFile(getApplicationContext())));
		intent.putExtra("return-data", true);
		startActivityForResult(intent, ColoplApplication.REQUEST_CAMERA_CAPTURE);
	}
}
