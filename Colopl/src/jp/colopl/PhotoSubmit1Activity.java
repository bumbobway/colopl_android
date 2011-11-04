package jp.colopl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;


import jp.colopl.config.Config;
import jp.colopl.dialog.ColoplDialog;
import jp.colopl.dialog.PhotoSubmitAfterDialog;
import jp.colopl.image.FilterButtonInitTask;
import jp.colopl.image.FilterButtonInitTaskDelegate;
import jp.colopl.image.PhotoUploadAsyncTask;
import jp.colopl.image.PhotoUploadAsyncTaskDelegate;
import jp.colopl.image.PhotoUploadPreparationAsyncTask;
import jp.colopl.image.PhotoUploadPreparationAsyncTaskListener;
import jp.colopl.image.effect.BaseFilterEffect;
import jp.colopl.image.effect.Filter;
import jp.colopl.image.effect.ThumbnailData;
import jp.colopl.image.exception.ImageResizeException;
import jp.colopl.util.Crypto;
import jp.colopl.util.DialogUtil;
import jp.colopl.util.ImageUtil;
import jp.colopl.view.EffectButton;
import jp.colopl.view.EffectButtonContainer;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.ParseException;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class PhotoSubmit1Activity extends ColoplActivity implements OnClickListener, PhotoUploadAsyncTaskDelegate, 
	PhotoSubmitAfterDialog.OnClickListener, FilterButtonInitTaskDelegate, PhotoUploadPreparationAsyncTaskListener {

	public static final String TAG = "PhotoSubmit1Activity";
	public static final String EXTRA_MAIL_ADDRESS = "mailAddress";
	public static final String EXTRA_PHOTO_URL = "photoUrl";
	public static final String EXTRA_CANCEL_REASON = "reason";
	public static final String EXTRA_ORIG_REQ_CODE = "orgreqcode";
	
	static final int CANCEL_FOR_AGAIN = 0;
	static final int CANCEL_FOR_BACK = 1;

	private String imageFilePath;
	private String mailAddress;
	private Bitmap orgBitmap;
	private Bitmap filteredBitmap;
	private Bitmap thumb;
	private ImageView imageView;
	
	private boolean mFlagToSubmit;
	private String mCaption;
	private String mComment;
	private String mPermission;
	private String mPhotoUrlBase;
	private String mPhotoUrl;
	private String mPostFrom;
	private boolean mSuccessDialogDismissed;
	private PhotoUploadAsyncTask photoUploadAsyncTask;
	private int mOriginalRequestCode;
	private boolean mDoScaleFlag;
	private FilterButtonInitTask filterButtonInitTask;
	private FilterButtonInitTask filterImageTask;
	private PhotoUploadPreparationAsyncTask photoUploadPrepTask;
	private boolean mInFilterTask;
	private ViewGroup mEditProgressView;
	
	int selectedFilter = 0;
	private int generatedFilterId = BASE_FILTER_ID;

	private final static int BASE_FILTER_ID = 0x0000C010; // 　コロ :)
	private final int PREVIEW_MAX_EDGE = 180;

	private List<Filter> mFilterOps;
	
	private int mEffectId;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.photo_submit1);
		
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

		mailAddress = getIntent().getExtras().getString(EXTRA_MAIL_ADDRESS);
		if( ! parseMailAddress(mailAddress) ){
			mailAddress = ""; // 空文字にして投稿時にエラーにさせる
			mPhotoUrl = null;
			mPhotoUrlBase = null;
			mPostFrom = null;
		}
		
		imageView = (ImageView)findViewById(R.id.picture);
		Button backButton = (Button) findViewById(R.id.button_left);
		backButton.setOnClickListener(this);

		Button nextButton = (Button) findViewById(R.id.button_right);
		nextButton.setOnClickListener(this);
		
		mEditProgressView = (ViewGroup) findViewById(R.id.edit_progress);
		
		mFlagToSubmit = false;
		mSuccessDialogDismissed = false;
		mCaption = null;
		mComment = null;
		mPermission = null;
		
		mDoScaleFlag = true;

		if( mPostFrom != null && mPostFrom.equals("colotwi") ){
			((TextView) findViewById(R.id.text_title)).setText(R.string.photo_submit_screen_title_coltwi);
		}

		mInFilterTask = false;
		mEffectId = BASE_FILTER_ID;
		
		initFilterOps();
		
	}

	private void initFilterOps(){
		Class<? extends BaseFilterEffect>[] effectClassList = BaseFilterEffect.getFilterClassList();
		mFilterOps = Filter.getFilterOps( effectClassList, getResources() );
	}

	private boolean parseMailAddress(String mailaddr) {
		jp.colopl.util.MailTo mailToObj = null;
		try {
			mailToObj = jp.colopl.util.MailTo.parse(mailaddr);
		} catch (ParseException e){
			Log.e(TAG, e.toString());
			return false;
		}
		if( mailToObj == null ){ // just to be safe
			return false;
		}
		mPhotoUrlBase = mailToObj.getHeaders().get("returnurl");
		mPostFrom = mailToObj.getHeaders().get("postfrom");
		return true;
	}

	@Override
	protected void onStart (){
		super.onStart();
		if( mFlagToSubmit == true ){
			mFlagToSubmit = false;
			startPhotoUploadPrepTask();
		}
	}

	@Override
	public void onWindowFocusChanged (boolean hasFocus){
		super.onWindowFocusChanged(hasFocus);
		if( hasFocus ) {
			if( mSuccessDialogDismissed ){
				mSuccessDialogDismissed = false;
				setPhotoUrlResultAndFinish(mPhotoUrl);
			}
			if( mDoScaleFlag ){
				mDoScaleFlag = false;
				orgBitmap = getScaleImage();
				if( orgBitmap == null ){
					DialogUtil.showImageReadErrorDialog(this, new DialogInterface.OnClickListener(){
						@Override
						public void onClick(DialogInterface dialog, int which) {
							PhotoSubmit1Activity.this.setCancelResultAndFinish(CANCEL_FOR_BACK);
						}
					});
					return;
				}
				filteredBitmap = orgBitmap;
				imageView.setImageBitmap(filteredBitmap);
				createFilterButtons();
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	private void createFilterButtons() {
		try {
			thumb = ImageUtil.getSquareImage(orgBitmap, PREVIEW_MAX_EDGE);
		} catch (ImageResizeException e) {
			Log.e(TAG, e.toString() );
		}
		if( thumb == null ){
			return;
		}	
		
		filterButtonInitTask = new FilterButtonInitTask(this, FilterButtonInitTask.TASK_TYPE_FILTER_BUTTON_THUMBNAIL, thumb);
		filterButtonInitTask.setDelegate(this);
		filterButtonInitTask.execute(mFilterOps.toArray(new Filter[mFilterOps.size()]));
	}

	@Override
	protected void onStop() {
		super.onStop();
		if (photoUploadAsyncTask != null) photoUploadAsyncTask.cancel(true);
		if (photoUploadPrepTask != null) photoUploadPrepTask.cancel(true);
		if (filterButtonInitTask != null) filterButtonInitTask.cancel(true);
		if (filterImageTask != null) filterImageTask.cancel(true);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (orgBitmap != null ) orgBitmap.recycle();
	}
	
	@Override
	public void onClick(View v) {
		int id = v.getId();
		if( id == R.id.button_left ){
			setCancelResultAndFinish(CANCEL_FOR_AGAIN);
		}
		else if ( id == R.id.button_right ){
			Intent intent = new Intent(this, PhotoSubmit2Activity.class );
			intent.putExtra(PhotoSubmit2Activity.EXTRA_KEY_MAILADDRESS, mailAddress);
			startActivityForResult(intent, ColoplApplication.REQUEST_EDIT_PHOTO_ATTRIBUTE_FOR_SUBMIT);
		} else if (v.getClass().equals(EffectButton.class)) {
			if( mInFilterTask ){
				return;
			}
			mInFilterTask = true;
			showEditProgressView(true);
			selectedFilter = ((EffectButton) v).getEffectId() - BASE_FILTER_ID;
			
			filterImageTask = new FilterButtonInitTask(this, FilterButtonInitTask.TASK_TYPE_FILTER_IMAGE, orgBitmap);
			filterImageTask.setDelegate(this);
			filterImageTask.setEffectId(((EffectButton) v).getEffectId());
			filterImageTask.execute(mFilterOps.get(selectedFilter));
			
		}

	}

	private void showEditProgressView(boolean visible) {
		mEditProgressView.setVisibility( visible ? View.VISIBLE : View.GONE );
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
		if( requestCode == ColoplApplication.REQUEST_EDIT_PHOTO_ATTRIBUTE_FOR_SUBMIT ) {
			onActivityResultForSubmit(data);
		}
	}
	
	private void onActivityResultForSubmit(Intent data){
		mCaption = data.getStringExtra(PhotoSubmit2Activity.EXTRA_KEY_CAPTION);
		mComment = data.getStringExtra(PhotoSubmit2Activity.EXTRA_KEY_COMMENT);
		mPermission = data.getStringExtra(PhotoSubmit2Activity.EXTRA_KEY_PERMISSION);
		if( mCaption == null ){
			mCaption = "";
		}
		if( mComment == null ){
			mComment = "";
		}
		if( mPermission == null ){
			mPermission = "";
		}
		mFlagToSubmit = true;
	}
		
	private Bitmap getScaleImage() {
		BitmapFactory.Options opts = new BitmapFactory.Options();
		// ファイルを読み込まない
		opts.inJustDecodeBounds = true;
		BitmapFactory.decodeFile(imageFilePath, opts);
		FrameLayout centerView = (FrameLayout) findViewById(R.id.center_view);
		int viewW = centerView.getWidth();
		int viewH = centerView.getHeight();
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
		photoUploadPrepTask = new PhotoUploadPreparationAsyncTask(this);
		photoUploadPrepTask.setListener(this);
		photoUploadPrepTask.execute(filteredBitmap);
	}
	
	private void startPhotoUploadAsyncTask(String postUrl, List<NameValuePair> postData,  List<String> cookies, File croppedImage, int filterType) {
		photoUploadAsyncTask = new PhotoUploadAsyncTask(this, postUrl, croppedImage, postData, cookies, filterType);
		photoUploadAsyncTask.setProgressBar( getDeterminateProgressBar() );
		photoUploadAsyncTask.setDelegate(this);
		photoUploadAsyncTask.execute((Void[])null);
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
			showSuccessDialog(mPhotoUrl);
		}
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

	@Override
	public void photoUploadFailure() {
		dismissProgressDialog();
		DialogUtil.showImageUploadErrorDialog(this);
	}
	
	private void showSuccessDialog(String photoUrl) {
		new PhotoSubmitAfterDialog.Builder(this, this, photoUrl).create().show();
	}

	private void addEffectsButton(Bitmap b, String name) {
		EffectButtonContainer button = new EffectButtonContainer(PhotoSubmit1Activity.this, name, b, generatedFilterId);
		ViewGroup rootView = (ViewGroup) findViewById(R.id.root_view);
		int buttonHeight = rootView.getHeight() / 6;
//		Log.d(TAG, "buttonHeight = " + buttonHeight);
		button.setLayoutParams(new FrameLayout.LayoutParams(buttonHeight, buttonHeight));
		button.setOnClickListener(PhotoSubmit1Activity.this);
		button.setPadding(8, 10, 8, 13);
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.effectsLayout);
		layout.addView(button);
		++generatedFilterId;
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

	public void setPhotoUrlResultAndFinish(String photoUrl) {
		Intent intent = new Intent();
		intent.putExtra(EXTRA_PHOTO_URL, photoUrl);
		setResult(RESULT_OK, intent);
		finish();
	}
	
	private void setCancelResultAndFinish(int reason) {
		Intent intent = new Intent();
		intent.putExtra(EXTRA_CANCEL_REASON, reason);
		intent.putExtra(EXTRA_ORIG_REQ_CODE, mOriginalRequestCode);
		setResult(RESULT_CANCELED, intent);
		finish();
	}

	@Override
	public void buttonGeneratedProgress(int taskType, ThumbnailData td, int effectId) {
		if( taskType == FilterButtonInitTask.TASK_TYPE_FILTER_BUTTON_THUMBNAIL ){
			addEffectsButton(td.thumb, td.name);
		} else if( taskType == FilterButtonInitTask.TASK_TYPE_FILTER_IMAGE ){
			showEditProgressView(false);
			imageView.setImageBitmap(td.thumb);
			filteredBitmap = td.thumb;
			mInFilterTask = false;
			mEffectId = effectId;
		}
	}

	@Override
	public void buttonGeneratedFailure(int taskType, Exception ex) {
		ex.printStackTrace();
	}

	@Override
	public void buttonGenerateSucceeded(int taskType) {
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
}
