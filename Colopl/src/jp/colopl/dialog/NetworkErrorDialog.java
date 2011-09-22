package jp.colopl.dialog;

import jp.colopl.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface.OnClickListener;

public class NetworkErrorDialog {
			
	public static AlertDialog create(Activity activity, OnClickListener positiveButtonClickListener, OnClickListener neutralButtonClickListener) {

		return new AlertDialog.Builder(activity)
				.setTitle(activity.getString(R.string.network_error))
				.setMessage(activity.getString(R.string.network_error_occurred))
				.setIcon(R.drawable.error_kuma)
				.setCancelable(true)
				.setPositiveButton(R.string.retry, positiveButtonClickListener)
				.setNeutralButton(R.string.ok, neutralButtonClickListener).show();
	}
}
