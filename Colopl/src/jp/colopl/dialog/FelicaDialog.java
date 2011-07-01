package jp.colopl.dialog;

import jp.colopl.R;
import jp.colopl.StartActivity;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public class FelicaDialog extends Dialog implements View.OnClickListener {

	private TextView text1View;
	private TextView text2View;
	private Button positiveButton;
	private Button negativeButton;
	private Button closeButton;
	private ImageView image1View;
	private ImageView image2View;
	
	public static class Builder{
		
		private static final String MARKET_URL = "market://details?id=jp.colopl";
		private StartActivity activity;
		private String pushUrl;
		private String textWhenPush;
		private String nowPushUrl;
		
		public Builder(StartActivity activity, String pushUrl){
			this.activity = activity;
			this.pushUrl = pushUrl;
			this.nowPushUrl = pushUrl;
		}
		
		public FelicaDialog createConfirmFelicaMarkDialog(){
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(R.string.felica_dialog_exists_felica_mark);
			felicaAlertDialog.setImage1Resource(R.drawable.icon_felica);
			felicaAlertDialog.setImage2Resource(R.drawable.felica_arrow);
			felicaAlertDialog.setPositiveButton(R.string.yes, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					FelicaDialog dialog = createConfirmAppInstalledkDialog();
					felicaAlertDialog.dismiss();
					dialog.show();
				}
			});
			felicaAlertDialog.setNegativeButton(R.string.no, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					FelicaDialog dialog = createSorryOnlyFelicaDialog();
					felicaAlertDialog.dismiss();
					dialog.show();
				}
			});
			return felicaAlertDialog;
		}

		public FelicaDialog createConfirmAppInstalledkDialog(){
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(R.string.felica_dialog_app_installed);
			felicaAlertDialog.setImage1Resource(R.drawable.icon_inu);
			felicaAlertDialog.setImage2Resource(R.drawable.felica_arrow);
			felicaAlertDialog.setPositiveButton(R.string.yes, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					textWhenPush = activity.getString(R.string.felica_dialog_push_invite);
					nowPushUrl = pushUrl;
					FelicaDialog dialog = createPushDialog();
					felicaAlertDialog.dismiss();
					dialog.show();
				}
			});
			felicaAlertDialog.setNegativeButton(R.string.no, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					textWhenPush = activity.getString(R.string.felica_dialog_push_market);
					nowPushUrl = MARKET_URL;
					FelicaDialog dialog = createPushDialog();
					felicaAlertDialog.dismiss();
					dialog.show();
				}
			});
			return felicaAlertDialog;
		}

		public FelicaDialog createSorryOnlyFelicaDialog(){
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(R.string.felica_dialog_sorry_only_felica);
			felicaAlertDialog.setText2(R.string.felica_dialog_sorry_only_felica2);
			felicaAlertDialog.setText2Gravity(Gravity.LEFT);
			felicaAlertDialog.setImage1Resource(R.drawable.error_dog);
			felicaAlertDialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					felicaAlertDialog.dismiss();
				}
			});
			return felicaAlertDialog;
		}
		
		public FelicaDialog createPushDialog(){
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(textWhenPush);
			felicaAlertDialog.setText2(activity.getString(R.string.felica_dialog_put_and_push));
			felicaAlertDialog.setText2Gravity(Gravity.LEFT);
			felicaAlertDialog.setImage1Resource(R.drawable.icon_phone);
			felicaAlertDialog.setPositiveButton(R.string.felica_dialog_push_send, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					// TODO: push
					activity.pushFelica(nowPushUrl);
					felicaAlertDialog.dismiss();
				}
			});
			return felicaAlertDialog;
		}

		public FelicaDialog createConfirmSentDialog(){
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(R.string.felica_dialog_push_confirm_send);
			felicaAlertDialog.setImage1Resource(R.drawable.spacedog);
			felicaAlertDialog.setPositiveButton(R.string.felica_dialog_push_send_complete, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					FelicaDialog dialog = null;
					if( nowPushUrl.equals(MARKET_URL) ){
						dialog = createPleaseNextInviteDialog();
					}
					else{
						dialog = createPleaseAccessDialog();
					}
					felicaAlertDialog.dismiss();
					if( dialog != null ){
						dialog.show();
					}
				}
			});
			felicaAlertDialog.setNegativeButton(R.string.retry, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					FelicaDialog dialog = createPushDialog();
					felicaAlertDialog.dismiss();
					dialog.show();
				}
			});
			return felicaAlertDialog;
		}

		public FelicaDialog createPleaseNextInviteDialog(){
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(R.string.felica_dialog_install_done_text1);
			felicaAlertDialog.setText2(R.string.felica_dialog_install_done_text2);
			felicaAlertDialog.setText2Gravity(Gravity.LEFT);
			felicaAlertDialog.setImage1Resource(R.drawable.spacedog);
			felicaAlertDialog.setPositiveButton(R.string.felica_dialog_install_done_button, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					textWhenPush = activity.getString(R.string.felica_dialog_push_invite);
					nowPushUrl = pushUrl;
					FelicaDialog dialog = createPushDialog();
					felicaAlertDialog.dismiss();
					dialog.show();
				}
			});
			return felicaAlertDialog;
		}

		public FelicaDialog createPleaseAccessDialog(){
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(R.string.felica_dialog_please_access_text1);
			felicaAlertDialog.setText2(R.string.felica_dialog_please_access_text2);
			felicaAlertDialog.setText2Gravity(Gravity.LEFT);
			felicaAlertDialog.setImage1Resource(R.drawable.spacedog);
			felicaAlertDialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					felicaAlertDialog.dismiss();
				}
			});
			felicaAlertDialog.setNegativeButton(R.string.retry, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					FelicaDialog dialog = createPushDialog();
					felicaAlertDialog.dismiss();
					dialog.show();
				}
			});
			return felicaAlertDialog;
		}

		public FelicaDialog createOpenErrorDialog() {
			final FelicaDialog felicaAlertDialog = new FelicaDialog(activity);
			felicaAlertDialog.setText1(R.string.felica_dialog_open_error1);
			felicaAlertDialog.setText2(R.string.felica_dialog_open_error2);
			felicaAlertDialog.setText2Gravity(Gravity.LEFT);
			felicaAlertDialog.setImage1Resource(R.drawable.error_dog);
			felicaAlertDialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					felicaAlertDialog.dismiss();
				}
			});
			return felicaAlertDialog;
		}		
	}
	
	public FelicaDialog(Context context) {
		super(context, R.style.Theme_FelicaDialog);
		setContentView(R.layout.felica_dialog);
		text1View = (TextView) findViewById(R.id.text1);
		text2View = (TextView) findViewById(R.id.text2);
		positiveButton = (Button) findViewById(R.id.button_ok);
		negativeButton = (Button) findViewById(R.id.button_cancel);
		closeButton = (Button) findViewById(R.id.button_close);
		image1View = (ImageView) findViewById(R.id.image1);
		image2View = (ImageView) findViewById(R.id.image2);
		
		text1View.setVisibility(View.GONE);
		text2View.setVisibility(View.GONE);
		positiveButton.setVisibility(View.GONE);
		negativeButton.setVisibility(View.GONE);
		image1View.setVisibility(View.GONE);
		image2View.setVisibility(View.GONE);
		closeButton.setOnClickListener(this);
	}

	public void setText2Gravity(int gravity) {
		text2View.setGravity(gravity);
	}

	@Override
	public void onClick(View v) {
		if( v == closeButton ){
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

	public void setImage1Resource(int drawable){
		image1View.setImageResource(drawable);
		image1View.setVisibility(View.VISIBLE);
	}

	public void setImage2Resource(int drawable){
		image2View.setImageResource(drawable);
		image2View.setVisibility(View.VISIBLE);
	}

}
