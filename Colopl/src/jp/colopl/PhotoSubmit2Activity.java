package jp.colopl;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import jp.colopl.config.Config;
import jp.colopl.dialog.ColoplDialog;
import jp.colopl.dialog.PhotoSubmitAfterDialog;
import jp.colopl.image.PhotoTempFileAsyncTask;
import jp.colopl.image.PhotoTempFileAsyncTaskListener;
import jp.colopl.image.PhotoTempOriginalAsyncTask;
import jp.colopl.image.PhotoTempOriginalAsyncTaskListener;
import jp.colopl.image.PhotoUploadAsyncTask;
import jp.colopl.image.PhotoUploadAsyncTaskDelegate;
import jp.colopl.image.PhotoUploadPreparationAsyncTask;
import jp.colopl.image.PhotoUploadPreparationAsyncTaskListener;
import jp.colopl.util.Crypto;
import jp.colopl.util.DialogUtil;
import jp.colopl.util.ImageUtil;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.ParseException;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

public class PhotoSubmit2Activity extends ColoplActivity implements OnClickListener, PhotoUploadPreparationAsyncTaskListener,
	PhotoUploadAsyncTaskDelegate, PhotoSubmitAfterDialog.OnClickListener,
	PhotoTempFileAsyncTaskListener, PhotoTempOriginalAsyncTaskListener {

	public static final String TAG = "PhotoSubmit2Activity";

	public static final String EXTRA_KEY_MAILADDRESS = "mail";
	public static final String EXTRA_KEY_POST_FROM = "postFrom";
	public static final String EXTRA_KEY_EFFECT_ID = "effectId";
	public static final String EXTRA_PHOTO_URL = "photoUrl";
	public static final String EXTRA_CANCEL_REASON = "reason";
	public static final String EXTRA_ORIG_REQ_CODE = "orgreqcode";

	static final int CANCEL_FOR_AGAIN = 0;
	static final int CANCEL_FOR_BACK = 1;

	private Spinner mSpinner;
	private String mAreaName;
	private String mPostFrom;
	private String mCommentBody;
	private jp.colopl.util.MailTo mMailToObj;
	private ArrayList<String> mPermList;
	private String imageFilePath;
	private String mailAddress;
	private int mOriginalRequestCode;
	private String mPhotoUrlBase;
	private String mShowDialog;
	private String mPhotoUrl;
	private Bitmap mBitmap;
	private PhotoUploadPreparationAsyncTask photoUploadPrepTask;
	private PhotoUploadAsyncTask photoUploadAsyncTask;
	private PhotoTempFileAsyncTask photoTempFileAsyncTask;
	private PhotoTempOriginalAsyncTask photoTempOriginalAsyncTask;
	private String mCaption;
	private String mComment;
	private String mPermission;
	private int mEffectId;
	private boolean mSuccessDialogDismissed;
	private final static int BASE_FILTER_ID = 0x0000C010;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.photo_submit2);

		setPhotoInfo();

		compressOriginalImage();

		mPermList = null;
		
		Button filterButton = (Button) findViewById(R.id.button_go_photo_filter);
		filterButton.setOnClickListener(this);

		Button backButton = (Button) findViewById(R.id.button_left);
		backButton.setOnClickListener(this);

		Button submitButton = (Button) findViewById(R.id.button_right);
		submitButton.setOnClickListener(this);

		((ViewGroup) findViewById(R.id.spot_name_group)).setVisibility(View.GONE);

		if( mAreaName == null ){
			((ViewGroup) findViewById(R.id.area_name_group)).setVisibility(View.GONE);
		}
		else{
			((TextView) findViewById(R.id.area_name)).setText(mAreaName);
		}
		
		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, getConfig().getPhotoSubmitPermsNames());
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		mSpinner = (Spinner)findViewById(R.id.photo_submit_setting);
		mSpinner.setAdapter(adapter);
		
		if( mCommentBody != null ){
			((EditText) findViewById(R.id.edit_text_comment)).setText(
					mCommentBody.length() > 140 ? mCommentBody.substring(0,139) + "…" : mCommentBody );
		}
		
		if( mPostFrom != null && mPostFrom.equals("colotwi") ){
			setupViewForColotwi();
		}
		else{
			setupViewAsCustom();
		}

		if( mPermList == null || mPermList.size() == 0 ){
			mPermList = getConfig().getPhotoSubmitPermsValues();
		}
	}

	private boolean parseMailAddress(String mailaddr) {
		mMailToObj = null;
		try {
			mMailToObj = jp.colopl.util.MailTo.parse(mailaddr);
		} catch (RuntimeException e){
			Log.e(TAG, e.toString());
			return false;
		}
		if( mMailToObj == null ){ // just to be safe
			return false;
		}
		mAreaName = mMailToObj.getHeaders().get("areaname"); // MailTo オブジェクトの内部でパラメターアは小文字化されます
		mPostFrom = mMailToObj.getHeaders().get("postfrom");
		mCommentBody = mMailToObj.getHeaders().get("body");
		mPhotoUrlBase = mMailToObj.getHeaders().get("returnurl");
		mShowDialog = mMailToObj.getHeaders().get("showdialog");
		return true;
	}
		
	private void setupViewForColotwi(){
		((TextView) findViewById(R.id.text_title)).setText(R.string.photo_submit_screen_title_coltwi);
		((EditText) findViewById(R.id.edit_text_caption)).setVisibility(View.GONE);
		((ViewGroup) findViewById(R.id.area_name_group)).setVisibility(View.GONE);
		((ViewGroup) findViewById(R.id.photo_submit_setting_viewgroup)).setVisibility(View.GONE);
		((TextView) findViewById(R.id.photo_submit_please_input_label)).setText(R.string.please_input_tweet);
		((TextView) findViewById(R.id.photo_submit_infomation_label)).setText(R.string.photo_infomation_label_colotwi);
	}
	
	private void setupViewAsCustom(){

		if (mMailToObj == null) {
			return;
		}

		Map<String, String> headers = mMailToObj.getHeaders();
		String value = null;

		if( (value = headers.get("strheader")) != null ){
			((TextView) findViewById(R.id.text_title)).setText(value);
		}

		if( (value = headers.get("strlabel")) != null ){
			((TextView) findViewById(R.id.photo_submit_please_input_label)).setText(value);
		}
		
		if( (value = headers.get("showcaption")) != null && value.equals("0") ){
			((EditText) findViewById(R.id.edit_text_caption)).setVisibility(View.GONE);
		}
		else if( (value = headers.get("phcaption")) != null ){
			((EditText) findViewById(R.id.edit_text_caption)).setHint(value);
		}

		if( (value = headers.get("showcomment")) != null && value.equals("0") ){
			((EditText) findViewById(R.id.edit_text_comment)).setVisibility(View.GONE);
		}
		else if( (value = headers.get("phcomment")) != null ){
			((EditText) findViewById(R.id.edit_text_comment)).setHint(value);
		}
		
		if( (value = headers.get("spotname")) != null ){
			((ViewGroup) findViewById(R.id.spot_name_group)).setVisibility(View.VISIBLE);
			((TextView) findViewById(R.id.spot_name)).setText(value);
		}
		
		// ユーザが設定できる公開範囲のリストをスピナーに設定する
		if( (value = headers.get("permlist")) != null ){
			ArrayList<String> permListMaster = getConfig().getPhotoSubmitPermsValues();
			ArrayList<String> permStrListMaster = getConfig().getPhotoSubmitPermsNames();
			ArrayList<String> permStrList = new ArrayList<String>();
			String[] permList = TextUtils.split(value, ",");

			mPermList = new ArrayList<String>();

			for(String perm : permList){
				int index = permListMaster.indexOf(perm);
				if( index != -1 ){
					if( index >= 0 && index < permStrListMaster.size() ){
						mPermList.add(perm);
						permStrList.add( permStrListMaster.get(index) );
					}
				}
			}
			if( mPermList.size() != 0 ){
				ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, permStrList);
				adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				mSpinner.setAdapter(adapter);
			}
		}
		
		if( (value = headers.get("permidx")) != null ){
			int idx = -1;
			try{
				idx = Integer.parseInt(value);
			} catch(NumberFormatException ex){
			}
			if( idx >= 0 && idx < mPermList.size() ){
				mSpinner.setSelection(idx);
			}
		}
		
		if( (value = headers.get("infolabel")) != null ){
			((TextView) findViewById(R.id.photo_submit_infomation_label)).setText(value);
		}
	}
	
	@Override
	public void onClick(View v) {
		int id = v.getId();
		if( id == R.id.button_left ){
			setCancelResultAndFinish(CANCEL_FOR_AGAIN);
		}
		else if( id == R.id.button_right ){
			startPhotoUploadPrepTask();
		}
		else if ( id == R.id.button_go_photo_filter ){
			Intent intent = new Intent(this, PhotoSubmit1Activity.class);
			intent.putExtra(EXTRA_KEY_POST_FROM, mPostFrom);
			intent.putExtra(EXTRA_KEY_EFFECT_ID, mEffectId);
			startActivityForResult(intent, ColoplApplication.REQUEST_PHOTO_FILTER);
		}
	}

	private void setPhotoInfo() {
		if (getIntent().getData() != null) {
			// 初代 Experia は getIntent().getData() は content:// が入っているので、convertToFilePath 内部の query で そこのファイルパスを取得する
			// Experia Arc は getIntent().getData() は file://mnt/sdcard/jp.colopl/image.jpeg が入っていて
			//   convertToFilePath 内部での query が失敗し、 Cursor が null になるので imageFilePath も null が帰る。
			imageFilePath = ImageUtil.convertToFilePath(this, getIntent().getData());
		}
		if( imageFilePath == null ) {
			imageFilePath = ImageUtil.getTempFile(this.getApplicationContext()).getAbsolutePath();
		}

		mOriginalRequestCode = getIntent().getExtras().getInt(EXTRA_ORIG_REQ_CODE, ColoplApplication.REQUEST_CAMERA_CAPTURE_FOR_SUBMIT);

		mPhotoUrl = null;
		mPhotoUrlBase = null;
		mAreaName = null;
		mPostFrom = null;
		mCommentBody = null;

		mailAddress = getIntent().getExtras().getString(EXTRA_KEY_MAILADDRESS);
		if( ! parseMailAddress(mailAddress) ){
			mailAddress = ""; // 空文字にして投稿時にエラーにさせる
			mPhotoUrl = null;
			mPhotoUrlBase = null;
			mAreaName = null;
			mPostFrom = null;
			mCommentBody = null;
		}

		mSuccessDialogDismissed = false;
		mCaption = null;
		mComment = null;
		mPermission = null;
		mEffectId = BASE_FILTER_ID;
	}

	private Bitmap getScaleImage() {
		BitmapFactory.Options opts = new BitmapFactory.Options();
		// ファイルを読み込まない
		opts.inJustDecodeBounds = true;
		BitmapFactory.decodeFile(imageFilePath, opts);

		WindowManager wm = (WindowManager)getSystemService(Context.WINDOW_SERVICE);
		Display disp = wm.getDefaultDisplay();
		int viewW = disp.getWidth();
		int viewH = disp.getHeight();

		int scaleW = opts.outWidth / viewW + 1;
		int scaleH = opts.outHeight / viewH + 1;
		int scale = Math.max(scaleW, scaleH);
		// ファイルを読み込む
		opts.inJustDecodeBounds = false;
		opts.inSampleSize = scale;
		Bitmap scaledBitmap = BitmapFactory.decodeFile(imageFilePath, opts);
		// 画像回転
		final int degrees = ImageUtil.getExifRotationDegrees(imageFilePath);
		Matrix mat = new Matrix();
	    mat.postRotate(degrees);
	    Bitmap rotatedImage = null;
	    if (degrees > 0) {
	    	rotatedImage = Bitmap.createBitmap(scaledBitmap, 0, 0, scaledBitmap.getWidth(), scaledBitmap.getHeight(), mat, true);
	    	scaledBitmap.recycle();
	    } else {
	    	rotatedImage = scaledBitmap;
	    }
		return rotatedImage;
	}

	private void startPhotoUploadPrepTask() {
		createUploadBitmap();
		mCaption = ((EditText) findViewById(R.id.edit_text_caption)).getText().toString();
		mComment = ((EditText) findViewById(R.id.edit_text_comment)).getText().toString();
		mPermission = mPermList.get(mSpinner.getSelectedItemPosition());
		photoUploadPrepTask = new PhotoUploadPreparationAsyncTask(this);
		photoUploadPrepTask.setListener(this);
		photoUploadPrepTask.execute(mBitmap);
	}

	private void createUploadBitmap() {
		if (mBitmap != null) {
			return;
		}
		mBitmap = getScaleImage();
	}

	@Override
	public void photoPrepSuccess(File f) {
		if( f != null ){
			showDeterminateProgressDialog("画像送信中です...");
			uploadImage(f, mCaption, mComment, mPermission);
		} else {
			photoPrepFailure();
		}
	}

	@Override
	public void photoPrepFailure() {
		DialogUtil.showImageReadErrorDialog(this);
	}

	private void uploadImage(File file, String caption, String comment, String permission) {
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("mainToken", getConfig().getSession().getSid()));
		postData.add(new BasicNameValuePair("mailAddress", mailAddress.replace("mailto:", "")));
		postData.add(new BasicNameValuePair("permission", permission));
		postData.add(new BasicNameValuePair("caption", caption));
		postData.add(new BasicNameValuePair("comment", comment));
		List<String> cookies = new ArrayList<String>();
		cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
		cookies.add(getConfig().getAppVersionCookieName() + "=" + getConfig().getVersionCode());
		if (Config.debuggable) {
			long currentTime = System.currentTimeMillis();
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
				cookies.add("_dyhsiuj" + "=" + value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			cookies.add("_yomr" + "=" + String.valueOf(currentTime));
		}

		startPhotoUploadAsyncTask(getConfig().getUrlOfPhotoPost(), postData, cookies, file, mEffectId - BASE_FILTER_ID);
	}

	private void startPhotoUploadAsyncTask(String postUrl, List<NameValuePair> postData,  List<String> cookies, File croppedImage, int filterType) {
		photoUploadAsyncTask = new PhotoUploadAsyncTask(this, postUrl, croppedImage, postData, cookies, filterType);
		photoUploadAsyncTask.setProgressBar( getDeterminateProgressBar() );
		photoUploadAsyncTask.setDelegate(this);
		photoUploadAsyncTask.execute((Void[])null);
	}

	@Override
	public void photoUploadSuccess(String activityId) {
		dismissProgressDialog();
		mSuccessDialogDismissed = false;
		
		mPhotoUrl = null;
		if( ! TextUtils.isEmpty(mPhotoUrlBase) && ! TextUtils.isEmpty(activityId) ){
			// 遷移先 URL がある場合
			mPhotoUrl = generatePhotoUrl(mPhotoUrlBase, activityId);
		}

		if( mPhotoUrl == null ){
			// 遷移先 URL がない場合は元の画面に戻る
			setCancelResultAndFinish(CANCEL_FOR_BACK);
		}
		else{
			if (mShowDialog != null && mShowDialog.equals("0")) {
				mSuccessDialogDismissed = true;
			} else {
				showSuccessDialog(mPhotoUrl);
			}
		}
	}

	@Override
	public void photoUploadFailure() {
		dismissProgressDialog();
		DialogUtil.showImageUploadErrorDialog(this);
	}

	private void showSuccessDialog(String photoUrl) {
		new PhotoSubmitAfterDialog.Builder(this, this, photoUrl).create().show();
	}

	private String generatePhotoUrl(String photoUrlBase, String activityId) {
		if( TextUtils.isEmpty(photoUrlBase) || activityId == null ){
			return null;
		}
		String encodedActivityId = null;
		try {
			encodedActivityId = URLEncoder.encode(activityId, "utf-8");
		} catch (UnsupportedEncodingException e) {
			Log.e(TAG, e.toString());
			return null;
		}
		StringBuilder sb = new StringBuilder(photoUrlBase);
		sb.append( (photoUrlBase.indexOf("?") == -1) ? "?" : "&" )
			.append("activityId=")
			.append(encodedActivityId);
		return sb.toString();
	}

	private void setCancelResultAndFinish(int reason) {
		Intent intent = new Intent();
		intent.putExtra(EXTRA_CANCEL_REASON, reason);
		intent.putExtra(EXTRA_ORIG_REQ_CODE, mOriginalRequestCode);
		setResult(RESULT_CANCELED, intent);
		finish();
	}

	@Override
	public void onOkButtonClick(ColoplDialog dialog, String photoUrl) {
		mSuccessDialogDismissed = true;
	}

	@Override
	public void onCancelButtonClick(ColoplDialog dialog) {
		mSuccessDialogDismissed = true;
		mPhotoUrl = null; // StartActivity に戻ったときに遷移させないために null にする
	}

	@Override
	public void onWindowFocusChanged (boolean hasFocus){
		super.onWindowFocusChanged(hasFocus);
		if( hasFocus ) {
			if( mSuccessDialogDismissed ){
				mSuccessDialogDismissed = false;
				setPhotoUrlResultAndFinish(mPhotoUrl);
			}
		}
	}

	public void setPhotoUrlResultAndFinish(String photoUrl) {
		Intent intent = new Intent();
		intent.putExtra(EXTRA_PHOTO_URL, photoUrl);
		setResult(RESULT_OK, intent);
		finish();
	}

	@Override
	protected void onStop() {
		super.onStop();
		if (photoUploadAsyncTask != null) {
			photoUploadAsyncTask.cancel(true);
			photoUploadAsyncTask = null;
		}
		if (photoUploadPrepTask != null) {
			photoUploadPrepTask.cancel(true);
			photoUploadPrepTask = null;
		}
		if (photoTempFileAsyncTask != null) {
			photoTempFileAsyncTask.cancel(true);
			photoTempFileAsyncTask = null;
		}
		if (photoTempOriginalAsyncTask != null) {
			photoTempOriginalAsyncTask.cancel(true);
			photoTempOriginalAsyncTask = null;
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (mBitmap != null ) mBitmap.recycle();
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) { // H/W 戻るボタンはキャンセル扱い
			setCancelResultAndFinish(CANCEL_FOR_AGAIN);
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data){
		if( resultCode != RESULT_OK ){
			return;
		}
		if( requestCode == ColoplApplication.REQUEST_PHOTO_FILTER ) {
			mEffectId = data.getIntExtra(EXTRA_KEY_EFFECT_ID, BASE_FILTER_ID);
			setImagePreview();
		}
	}

	private void setImagePreview() {
		ImageView imageView = (ImageView) findViewById(R.id.picture);
		File file = ImageUtil.getTempFile(this);
		mBitmap = BitmapFactory.decodeFile(file.getPath());
		imageView.setImageBitmap(mBitmap);
		imageView.setVisibility(View.VISIBLE);
	}

	private void compressOriginalImage() {
		createUploadBitmap();
		photoTempFileAsyncTask = new PhotoTempFileAsyncTask(this);
		photoTempFileAsyncTask.setListener(this);
		photoTempFileAsyncTask.execute(mBitmap);
	}

	private void errorFinishReadImage() {
		DialogUtil.showImageReadErrorDialog(this, new DialogInterface.OnClickListener(){
			@Override
			public void onClick(DialogInterface dialog, int which) {
				setCancelResultAndFinish(CANCEL_FOR_BACK);
			}
		});
	}

	@Override
	public void photoTempFileSuccess(File f) {
		setImagePreview();
		photoTempOriginalAsyncTask = new PhotoTempOriginalAsyncTask(this);
		photoTempOriginalAsyncTask.setListener(this);
		photoTempOriginalAsyncTask.execute(mBitmap);
	}

	@Override
	public void photoTempFileFailure() {
		errorFinishReadImage();
	}

	@Override
	public void photoTempOriginalSuccess(File f) {
		Button filterButton = (Button) findViewById(R.id.button_go_photo_filter);
		filterButton.setEnabled(true);
	}

	@Override
	public void photoTempOriginalFailure() {
		errorFinishReadImage();
	}

}
