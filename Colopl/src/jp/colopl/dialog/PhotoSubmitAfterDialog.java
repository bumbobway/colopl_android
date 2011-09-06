package jp.colopl.dialog;

import android.text.TextUtils;
import android.view.View;
import android.view.ViewStub;
import jp.colopl.PhotoSubmit1Activity;
import jp.colopl.R;

public class PhotoSubmitAfterDialog{
	
	public interface OnClickListener{
		public void onOkButtonClick(ColoplDialog dialog, String photoUrl);
		public void onCancelButtonClick(ColoplDialog dialog);
	}
	
	public static class Builder {
		private PhotoSubmit1Activity mActivity;
		private String mPhotoUrl;
		private OnClickListener mListener;
		
		public Builder(PhotoSubmit1Activity activity, OnClickListener listener, String photoUrl){
			mActivity = activity;
			mPhotoUrl = photoUrl;
			mListener = listener;
		}
		
		public ColoplDialog create(){
			final ColoplDialog coloplDialog = new ColoplDialog(mActivity, true);
			coloplDialog.setText1(R.string.photo_submit_success);
			ViewStub stub = (ViewStub) coloplDialog.findViewById(R.id.stub);
			stub.setLayoutResource(R.layout.colopl_dialog_photoupload_after);
			stub.inflate();
			if( !TextUtils.isEmpty(mPhotoUrl) ){
				coloplDialog.setPositiveButton(R.string.photo_submit_dialog_ok, new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						coloplDialog.dismiss();
						if( mListener != null ){
							mListener.onOkButtonClick(coloplDialog, mPhotoUrl);
						}
					}
				});
			}
			coloplDialog.setNegativeButton(R.string.close, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					coloplDialog.dismiss();
					if( mListener != null ){
						mListener.onCancelButtonClick(coloplDialog);
					}
				}
			});
			return coloplDialog;
		}
	}
}
