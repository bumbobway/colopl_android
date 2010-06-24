package jp.colopl;

import android.app.Activity;
import android.view.Window;

abstract class ColoplActivity extends Activity {

    @Override
    public void setContentView(int layoutResID) {
		requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
		getWindow().setContentView(layoutResID);
		getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE, R.layout.title);
    }
}
