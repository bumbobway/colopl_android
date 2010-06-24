package jp.colopl;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.Window;

abstract class ColoplActivity extends Activity {

	/**
	 * 共通カスタム・タイトルと共に、引数のlayout resourceをactivity contentにセット
	 * 
	 * @param layoutResID Resource ID to be inflated.
	 */
	@Override
	public void setContentView(int layoutResID) {
		requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
		getWindow().setContentView(layoutResID);
		getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE, R.layout.title);
	}

	/**
	 * Alert dialogの表示
	 * 
	 * @param title	  アラートのタイトル
	 * @param message アラートのメッセージ
	 */
	public void alert(String title, String message) {
		new AlertDialog.Builder(this)
			.setTitle(title)
			.setMessage(message)
			.setCancelable(true)
			.setNeutralButton(android.R.string.ok,
			  new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface dialog, int whichButton){}
		}).show();
	}
}
