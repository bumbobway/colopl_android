package jp.colopl.dialog;

import jp.colopl.R;
import jp.colopl.StartActivity;
import jp.colopl.libs.ColoplAppInfo;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewStub;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public class ColoplDialog extends Dialog implements View.OnClickListener {

	private static final String TAG = "ColoplDialog";
	
	private TextView text1View;
	private TextView text2View;
	private Button positiveButton;
	private Button negativeButton;
	private boolean isConfirmed = false; // for Dialog of Javascript
	
	public static class Builder{
		
		private StartActivity activity;
		
		public Builder(StartActivity activity){
			this.activity = activity;
		}
	
		public ColoplDialog createInformChangeDialog(){
			final ColoplDialog coloplDialog = new ColoplDialog(activity);
			coloplDialog.setText1(R.string.inform_change_title);
			String messageIdStr = "inform_change_message_" + activity.getApplicationContext().getConfig().getVersionCode();
			int messageResId = activity.getResources().getIdentifier(messageIdStr, "string", "jp.colopl");
			if( messageResId == 0 ){
				return null;
			}
			coloplDialog.setText2(messageResId);
			coloplDialog.setText2Gravity(Gravity.LEFT);
			ViewStub stub = (ViewStub) coloplDialog.findViewById(R.id.stub);
			stub.setVisibility(View.GONE);
			coloplDialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					coloplDialog.dismiss();
				}
			});
			coloplDialog.setOnDismissListener(new DialogInterface.OnDismissListener(){
				@Override
				public void onDismiss(DialogInterface dialog) {
					Log.d(TAG, "click");
					activity.getApplicationContext().getConfig().updateVersionCodeOfLastLaunch();
				}
			});
			return coloplDialog;
		}
	
		public ColoplDialog createIconChangeDialog(){
			final ColoplDialog coloplDialog = new ColoplDialog(activity);
			coloplDialog.setText1(R.string.inform_icon_change_title);
			coloplDialog.setText2(R.string.inform_icon_change_message);
			ViewStub stub = (ViewStub) coloplDialog.findViewById(R.id.stub);
			stub.setLayoutResource(R.layout.colopl_dialog_icon_change);
			View inflated = stub.inflate();
			if( ColoplAppInfo.isFromAuOneMarket(activity) ){
				ImageView image2 = (ImageView) inflated.findViewById(R.id.image2);
				image2.setImageResource(R.drawable.icon_old_au);
				ImageView image3 = (ImageView) inflated.findViewById(R.id.image3);
				image3.setImageResource(R.drawable.icon_au);
			}
			coloplDialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					Log.d(TAG, "click");
					activity.getApplicationContext().getConfig().updateVersionCodeOfLastLaunch();
					coloplDialog.dismiss();
				}
			});
			return coloplDialog;
		}
		
		public ColoplDialog createJsAlertDialog(){
			final ColoplDialog coloplDialog = new ColoplDialog(activity);
			coloplDialog.setText2Gravity(Gravity.LEFT);
			ViewStub stub = (ViewStub) coloplDialog.findViewById(R.id.stub);
			stub.setVisibility(View.GONE);
			return coloplDialog;

		}
		

	}
	
	public ColoplDialog(Context context) {
		this(context, false);
	}
	
	public ColoplDialog(Context context, boolean isVerticalButton ){
		super(context, R.style.Theme_FelicaDialog);
		setContentView(isVerticalButton ? R.layout.colopl_dialog_vertical_button : R.layout.colopl_dialog);
		text1View = (TextView) findViewById(R.id.text1);
		text2View = (TextView) findViewById(R.id.text2);
		positiveButton = (Button) findViewById(R.id.button_ok);
		negativeButton = (Button) findViewById(R.id.button_cancel);
		((Button) findViewById(R.id.button_close)).setOnClickListener(this);
	}

	
	public void setText2Gravity(int gravity) {
		text2View.setGravity(gravity);
	}

	@Override
	public void onClick(View v) {
		if( v.getId() == R.id.button_close ){
			dismiss();
		}	
	}

	public void setText1(int rid){
		setText1(getContext().getString(rid));
	}
	
	public void setText1(String text){
		text1View.setText(text);
		text1View.setVisibility(View.VISIBLE);
	}

	public void setText2(int rid){
		setText2(getContext().getString(rid));
	}
	
	public void setText2(String text){
		text2View.setText(text);
		text2View.setVisibility(View.VISIBLE);
	}

	public void setPositiveButton(int rid, View.OnClickListener listener){
		setPositiveButton( getContext().getString(rid), listener);
	}

	public void setPositiveButton(String string, View.OnClickListener listener){
		positiveButton.setText(string);
		positiveButton.setOnClickListener(listener);
		positiveButton.setVisibility(View.VISIBLE);
	}

	public void setNegativeButton(int rid, View.OnClickListener listener){
		setNegativeButton( getContext().getString(rid), listener);
	}

	public void setNegativeButton(String string, View.OnClickListener listener){
		negativeButton.setText(string);
		negativeButton.setOnClickListener(listener);
		negativeButton.setVisibility(View.VISIBLE);
	}

	public void setConfirmed(boolean isConfirmed) {
		this.isConfirmed = isConfirmed;
	}

	public boolean isConfirmed(){
		return isConfirmed;
	}

}
