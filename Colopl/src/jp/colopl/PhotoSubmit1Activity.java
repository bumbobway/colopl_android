package jp.colopl;

import java.util.List;

import jp.colopl.image.FilterButtonInitTask;
import jp.colopl.image.FilterButtonInitTaskDelegate;
import jp.colopl.image.effect.BaseFilterEffect;
import jp.colopl.image.effect.Filter;
import jp.colopl.image.effect.ThumbnailData;
import jp.colopl.image.exception.ImageResizeException;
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

public class PhotoSubmit1Activity extends ColoplActivity implements OnClickListener, FilterButtonInitTaskDelegate {

	public static final String TAG = "PhotoSubmit1Activity";
	public static final String EXTRA_PHOTO_URL = "photoUrl";
	public static final String EXTRA_CANCEL_REASON = "reason";
	public static final String EXTRA_ORIG_REQ_CODE = "orgreqcode";

	private String imageFilePath;
	private String mailAddress;
	private Bitmap orgBitmap;
	private Bitmap filteredBitmap;
	private Bitmap thumb;
	private ImageView imageView;
	
	private String mPostFrom;
	private boolean mDoScaleFlag;
	private FilterButtonInitTask filterButtonInitTask;
	private FilterButtonInitTask filterImageTask;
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

		imageFilePath = getIntent().getExtras().getString(PhotoSubmit2Activity.EXTRA_KEY_IMAGE_PATH);

		mailAddress = getIntent().getExtras().getString(PhotoSubmit2Activity.EXTRA_KEY_MAILADDRESS);
		if( ! parseMailAddress(mailAddress) ){
			mailAddress = ""; // 空文字にして投稿時にエラーにさせる
			mPostFrom = null;
		}
		
		imageView = (ImageView)findViewById(R.id.picture);
		Button backButton = (Button) findViewById(R.id.button_left);
		backButton.setOnClickListener(this);

		Button nextButton = (Button) findViewById(R.id.button_right);
		nextButton.setOnClickListener(this);
		
		mEditProgressView = (ViewGroup) findViewById(R.id.edit_progress);
		
		mDoScaleFlag = true;

		if( mPostFrom != null && mPostFrom.equals("colotwi") ){
			((TextView) findViewById(R.id.text_title)).setText(R.string.photo_submit_screen_title_coltwi);
		}

		mInFilterTask = false;
		mEffectId = getIntent().getExtras().getInt(PhotoSubmit2Activity.EXTRA_KEY_EFFECT_ID, BASE_FILTER_ID);
		filteredBitmap = (Bitmap) getIntent().getExtras().getParcelable(PhotoSubmit2Activity.EXTRA_KEY_BITMAP);
		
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
		mPostFrom = mailToObj.getHeaders().get("postfrom");
		return true;
	}

	@Override
	public void onWindowFocusChanged (boolean hasFocus){
		super.onWindowFocusChanged(hasFocus);
		if( hasFocus ) {
			if( mDoScaleFlag ){
				mDoScaleFlag = false;
				orgBitmap = getScaleImage();
				if( orgBitmap == null ){
					DialogUtil.showImageReadErrorDialog(this, new DialogInterface.OnClickListener(){
						@Override
						public void onClick(DialogInterface dialog, int which) {
							setCancelResult(PhotoSubmit2Activity.CANCEL_FOR_BACK);
						}
					});
					return;
				}
				if (filteredBitmap == null) {
					filteredBitmap = orgBitmap;
				}
				imageView.setImageBitmap(filteredBitmap);
				createFilterButtons();
			}
		}
	}
	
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
		if (filterButtonInitTask != null) filterButtonInitTask.cancel(true);
		if (filterImageTask != null) filterImageTask.cancel(true);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (orgBitmap != null ) orgBitmap.recycle();
		if (filteredBitmap != null) filteredBitmap.recycle();
	}
	
	@Override
	public void onClick(View v) {
		int id = v.getId();
		if( id == R.id.button_left ){
			setCancelResult(PhotoSubmit2Activity.CANCEL_FOR_BACK);
		}
		else if ( id == R.id.button_right ){
			setFilterBitmapResult();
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
			setCancelResult(PhotoSubmit2Activity.CANCEL_FOR_BACK);
			return true;
		}
		return super.onKeyDown(keyCode, event);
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

	private void addEffectsButton(Bitmap b, String name) {
		EffectButtonContainer button = new EffectButtonContainer(PhotoSubmit1Activity.this, name, b, generatedFilterId);
		ViewGroup rootView = (ViewGroup) findViewById(R.id.root_view);
		int buttonHeight = rootView.getHeight() / 6;
		button.setLayoutParams(new FrameLayout.LayoutParams(buttonHeight, buttonHeight));
		button.setOnClickListener(PhotoSubmit1Activity.this);
		button.setPadding(8, 10, 8, 13);
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.effectsLayout);
		layout.addView(button);
		++generatedFilterId;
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

	private void setCancelResult(int reason) {
		Intent intent = new Intent();
		intent.putExtra(EXTRA_CANCEL_REASON, reason);
		setResult(RESULT_CANCELED, intent);
		finish();
	}

	private void setFilterBitmapResult() {
		Intent data = new Intent();
		data.putExtra(PhotoSubmit2Activity.EXTRA_KEY_BITMAP, filteredBitmap);
		data.putExtra(PhotoSubmit2Activity.EXTRA_KEY_EFFECT_ID, mEffectId);
		setResult(RESULT_OK, data);
		finish();
	}
}
