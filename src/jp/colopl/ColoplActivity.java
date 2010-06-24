package jp.colopl;

import android.app.Activity;
import android.view.Window;

abstract class ColoplActivity extends Activity {

	/**
	 * 共通カスタム・タイトルと共に、引数のlayout resourceを
	 * activity contentにセット
	 * 
	 * @param layoutResID Resource ID to be inflated.
	 */
	@Override
	public void setContentView(int layoutResID) {
		requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
		getWindow().setContentView(layoutResID);
		getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE, R.layout.title);
	}
}
