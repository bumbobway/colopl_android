package jp.colopl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jp.colopl.config.Config;
import jp.colopl.image.PhotoUploadAsyncTask;
import jp.colopl.image.PhotoUploadAsyncTaskDelegate;
import jp.colopl.image.effect.*;
import jp.colopl.image.exception.ImageResizeException;
import jp.colopl.util.Crypto;
import jp.colopl.util.DialogUtil;
import jp.colopl.util.ImageUtil;
import jp.colopl.view.EffectButton;
import jp.colopl.view.EffectButtonContainer;
import jp.colopl.view.DetectableKeyboardEventLayout;
import jp.colopl.view.DetectableKeyboardEventRelativeLayout;
import jp.colopl.view.DetectableKeyboardEventRelativeLayout.KeyboardListener;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager.LayoutParams;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;

public class PhotoSubmitActivity extends ColoplActivity implements View.OnClickListener, PhotoUploadAsyncTaskDelegate, KeyboardListener {

	static final String EXTRA_MAIL_ADDRESS = "mailAddress";
	private EditText caption;
	private EditText comment;
	private ImageView imageView;
	private Bitmap bitmap;
	private String imageFilePath;
	private Spinner spinner;
	private String mailAddress;
	private String[] permissions = { "EVERYONE", "FRIENDS_ONLY", "NO_ONE" };
	private PhotoUploadAsyncTask photoUploadAsyncTask;

	int selectedFilter = 0;

	private final int BASE_FILTER_ID = 0x0000C010; // 　コロ :)
	private final int PREVIEW_MAX_EDGE = 128;

	private List<Filter> filterOps = new ArrayList<Filter>();

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().setSoftInputMode(
				LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
		setContentView(R.layout.photo_submit);
		
		DetectableKeyboardEventRelativeLayout rootView = (DetectableKeyboardEventRelativeLayout)findViewById(R.id.panel_root);
		rootView.setKeyboardListener(this);
		
		if (getIntent().getData() != null) {
			// 初代 Experia は getIntent().getData() は content:// が入っているので、convertToFilePath 内部の query で そこのファイルパスを取得する
			// Experia Arc は getIntent().getData() は file://mnt/sdcard/jp.colopl/image.jpeg が入っていて
			//   convertToFilePath 内部での query が失敗し、 Cursor が null になるので imageFilePath も null が帰る。
			imageFilePath = ImageUtil.convertToFilePath(this, getIntent().getData());
		}
		if( imageFilePath == null ) {
			imageFilePath = ImageUtil.getTempFile(this.getApplicationContext()).getAbsolutePath();
		}
		mailAddress = getIntent().getExtras().getString(EXTRA_MAIL_ADDRESS);
		imageView = (ImageView) findViewById(R.id.picture);
		bitmap = getScaleImage();
		imageView.setImageBitmap(bitmap);
		imageView.setOnClickListener(this);
		caption = (EditText) findViewById(R.id.edit_text_caption);
		comment = (EditText) findViewById(R.id.edit_text_comment);
		spinner = (Spinner) findViewById(R.id.photo_submit_setting);

		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
				android.R.layout.simple_spinner_item, getConfig()
						.getPhotoSubmitPermsNames());
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spinner.setAdapter(adapter);

		Button uploadButton = (Button) findViewById(R.id.button_submit);
		uploadButton.setOnClickListener(this);
		Button cancelButton = (Button) findViewById(R.id.button_cancel);
		cancelButton.setOnClickListener(this);

		Resources res = getResources();

		filterOps.add(new Filter(new NoEffect(res)));
		filterOps.add(new Filter(new SepiaEffect(res)));
		filterOps.add(new Filter(new SepiaEffect2(res)));
		filterOps.add(new Filter(new ColdEffect(res)));
		filterOps.add(new Filter(new DarkEffect(res)));
		filterOps.add(new Filter(new DarkPinkEffect(res)));
		filterOps.add(new Filter(new GoldenEffect(res)));
		filterOps.add(new Filter(new GreenEffect(res)));
		filterOps.add(new Filter(new GreyScalerEffect(res)));
		filterOps.add(new Filter(new InvertedEffect(res)));
		filterOps.add(new Filter(new NeonEffect(res)));
		filterOps.add(new Filter(new WoodEffect(res)));
		filterOps.add(new Filter(new YellowizerEffect(res)));

		// TODO create asynctask here to create the button effects
		int filterId = BASE_FILTER_ID;
		LinearLayout layout = (LinearLayout) findViewById(R.id.effectsLayout);
		for (Filter f : filterOps) {
			Bitmap after = f.drawFilter(bitmap);
			Bitmap thumb;
			try {
				thumb = ImageUtil.getSquareBitmap(after, PREVIEW_MAX_EDGE);
				addEffectsButton(layout, thumb, f.getDisplayName(), filterId++);
			} catch (ImageResizeException e) {

			}
		}
	}

	@Override
	protected void onStop() {
		super.onStop();
		if (photoUploadAsyncTask != null)
			photoUploadAsyncTask.cancel(true);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		bitmap.recycle();
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) { // 戻るボタンはキャンセル扱い
			showConfirmDialogToBack();
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	public void onClick(View v) {
		if (v.getId() == R.id.button_cancel) {
			showConfirmDialogToBack();
			return;
		} else if (v.getClass().equals(EffectButton.class)) {
			selectedFilter = ((EffectButton) v).getEffectId() - BASE_FILTER_ID;
			Bitmap after = filterOps.get(selectedFilter).mEffect.draw(bitmap);
			imageView.setImageBitmap(after);
			return;
		}

		// フィルのコピー
		File file = ImageUtil.getTempFile(this);
		FileOutputStream out = null;
		try {
			out = new FileOutputStream(file.getAbsolutePath());
			boolean compressed = bitmap.compress(Bitmap.CompressFormat.JPEG,
					100, out);
			if (!compressed) {
				DialogUtil.showImageResizeErrorDialog(this);
				return;
			}
		} catch (IOException e) {
		} finally {
			if (out != null)
				try {
					out.close();
				} catch (IOException e) {
				}
		}

		if (out == null) {
			DialogUtil.showImageReadErrorDialog(this);
			return;
		}
		showProgressDialog("画像送信中です...");
		uploadImage(file);
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		if (requestCode == ColoplApplication.REQUEST_PHOTO_EFFECT) {
			imageFilePath = ImageUtil.getTempFile(this.getApplicationContext())
					.getAbsolutePath();
			bitmap = getScaleImage();
			imageView.setImageBitmap(bitmap);
		}
	}

	private Bitmap getScaleImage() {
		BitmapFactory.Options opts = new BitmapFactory.Options();
		// ファイルを読み込まない
		opts.inJustDecodeBounds = true;
		BitmapFactory.decodeFile(imageFilePath, opts);
		int scaleW = opts.outWidth / 320 + 1;
		int scaleH = opts.outHeight / 480 + 1;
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
			rotatedImage = Bitmap.createBitmap(scaledBitmap, 0, 0,
					scaledBitmap.getWidth(), scaledBitmap.getHeight(), mat,
					true);
			scaledBitmap.recycle();
		} else {
			rotatedImage = scaledBitmap;
		}

		return rotatedImage;
	}

	private void startPhotoUploadAsyncTask(String postUrl,
			List<NameValuePair> postData, List<String> cookies,
			File croppedImage) {
		photoUploadAsyncTask = new PhotoUploadAsyncTask(this, postUrl,
				croppedImage, postData, cookies);
		photoUploadAsyncTask.setDelegate(this);
		photoUploadAsyncTask.execute((Void[]) null);
	}

	private void uploadImage(File file) {
		List<NameValuePair> postData = new ArrayList<NameValuePair>(1);
		postData.add(new BasicNameValuePair("mainToken", getConfig()
				.getSession().getSid()));
		postData.add(new BasicNameValuePair("mailAddress", mailAddress));
		String permission = getConfig().getPhotoSubmitPermsValues().get(
				spinner.getSelectedItemPosition());
		postData.add(new BasicNameValuePair("permission", permission));
		postData.add(new BasicNameValuePair("caption", caption.getText()
				.toString()));
		postData.add(new BasicNameValuePair("comment", comment.getText()
				.toString()));
		List<String> cookies = new ArrayList<String>();
		cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
		cookies.add(getConfig().getAppVersionCookieName() + "=" + getConfig().getVersionCode());
		cookies.add(getConfig().getAppTypeCookieName() + "=" + getConfig().getAppTypeCookieValue());
		if (Config.debuggable) {
			long currentTime = System.currentTimeMillis();
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd,"
						+ String.valueOf(currentTime));
				cookies.add("_dyhsiuj" + "=" + value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			cookies.add("_yomr" + "=" + String.valueOf(currentTime));
		}

		startPhotoUploadAsyncTask(getConfig().getUrlOfPhotoPost(), postData,
				cookies, file);
	}

	private void showConfirmDialogToBack() {
		new AlertDialog.Builder(this)
				.setTitle(R.string.confirm)
				.setIcon(R.drawable.kuma)
				.setMessage(R.string.confirm_to_main_for_upload)
				.setCancelable(false)
				.setNegativeButton(R.string.button_to_stay,
						new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog,
									int whichButton) {
								dialog.dismiss();
							}
						})
				.setPositiveButton(R.string.button_to_goback_to_main,
						new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog,
									int whichButton) {
								finish();
							}
						}).show();
	}

	@Override
	public void photoUploadSuccess() {
		dismissProgressDialog();
		finish();
	}

	@Override
	public void photoUploadFailure() {
		dismissProgressDialog();
		DialogUtil.showImageUploadErrorDialog(this);
	}

	private void addEffectsButton(LinearLayout layout, Bitmap b, String name, int id) {
		EffectButtonContainer button = new EffectButtonContainer(
				PhotoSubmitActivity.this, name, b, id);
		int width = b.getWidth();
		button.setLayoutParams(new FrameLayout.LayoutParams(width, b
				.getHeight()));
		button.setPadding(2, 2, 2, 10);
		button.setOnClickListener(PhotoSubmitActivity.this);
		layout.addView(button);
	}

	@Override
	public void onKeyboardShown() {
		findViewById(R.id.button_container).setVisibility(View.GONE);
	}

	@Override
	public void onKeyboardHidden() {
		findViewById(R.id.button_container).setVisibility(View.VISIBLE);
	}
}
