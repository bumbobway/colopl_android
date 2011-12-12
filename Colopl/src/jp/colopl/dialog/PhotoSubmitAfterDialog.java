package jp.colopl.dialog;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewStub;
import jp.colopl.PhotoSubmit1Activity;
import jp.colopl.PhotoSubmit2Activity;
import jp.colopl.R;

public class PhotoSubmitAfterDialog extends ColoplDialog{

	private boolean mPressedOkButton;
	
	public PhotoSubmitAfterDialog(Context context, boolean isVerticalButton) {
		super(context, isVerticalButton);
	}

	public interface OnClickListener{
		public void onOkButtonClick(ColoplDialog dialog, String photoUrl);
		public void onCancelButtonClick(ColoplDialog dialog);
	}
	
	public static class Builder {
		private Context mActivity;
		private String mPhotoUrl;
		private OnClickListener mListener;
		
		public Builder(Context activity, OnClickListener listener, String photoUrl){
			mActivity = activity;
			mPhotoUrl = photoUrl;
			mListener = listener;
		}
		
		public ColoplDialog create(){
			final PhotoSubmitAfterDialog photoSubmitAfterDialog = new PhotoSubmitAfterDialog(mActivity, true);
			photoSubmitAfterDialog.setText1(R.string.photo_submit_success);
			ViewStub stub = (ViewStub) photoSubmitAfterDialog.findViewById(R.id.stub);
			stub.setLayoutResource(R.layout.colopl_dialog_photoupload_after);
			stub.inflate();
			if( !TextUtils.isEmpty(mPhotoUrl) ){
				photoSubmitAfterDialog.setPositiveButton(R.string.photo_submit_dialog_ok, new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						photoSubmitAfterDialog.mPressedOkButton = true;
						photoSubmitAfterDialog.dismiss();
					}
				});
			}
			photoSubmitAfterDialog.setNegativeButton(R.string.close, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					photoSubmitAfterDialog.mPressedOkButton = false;
					photoSubmitAfterDialog.dismiss();
				}
			});
			photoSubmitAfterDialog.setOnDismissListener(new DialogInterface.OnDismissListener(){
				@Override
				public void onDismiss(DialogInterface dialog) {
					if( mListener != null ){
						if( photoSubmitAfterDialog.mPressedOkButton ){
							mListener.onOkButtonClick(photoSubmitAfterDialog, mPhotoUrl);
						}
						else{
							mListener.onCancelButtonClick(photoSubmitAfterDialog);
						}
					}
				}
			});
			return photoSubmitAfterDialog;
		}
	}
}
