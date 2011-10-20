package jp.colopl;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

public class PhotoSubmit2Activity extends ColoplActivity implements OnClickListener {

	public static final String EXTRA_KEY_CAPTION = "caption";
	public static final String EXTRA_KEY_COMMENT = "comment";
	public static final String EXTRA_KEY_PERMISSION = "permission";
	public static final String EXTRA_KEY_AREANAME = "areaname";
	public static final String EXTRA_KEY_POSTFROM = "postfrom";

	private Spinner spinner;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.photo_submit2);

		Button backButton = (Button) findViewById(R.id.button_left);
		backButton.setOnClickListener(this);

		Button submitButton = (Button) findViewById(R.id.button_right);
		submitButton.setOnClickListener(this);
		
		String areaName = getIntent().getExtras().getString(EXTRA_KEY_AREANAME);
		if( areaName == null ){
			((ViewGroup) findViewById(R.id.area_name_group)).setVisibility(View.GONE);
		}
		else{
			((TextView) findViewById(R.id.area_name)).setText(areaName);
		}
		
		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, getConfig().getPhotoSubmitPermsNames());
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spinner = (Spinner)findViewById(R.id.photo_submit_setting);
		spinner.setAdapter(adapter);
		
		String commentPreset = getIntent().getExtras().getString(EXTRA_KEY_COMMENT);
		if( commentPreset != null ){
			((EditText) findViewById(R.id.edit_text_comment)).setText(
					commentPreset.length() > 140 ? commentPreset.substring(0,139) + "…" : commentPreset );
		}
		
		String postFrom = getIntent().getExtras().getString(EXTRA_KEY_POSTFROM);
		if( postFrom != null && postFrom.equals("colotwi") ){
			setupViewForColotwi();
		}

	}

	private void setupViewForColotwi(){
		((TextView) findViewById(R.id.text_title)).setText(R.string.photo_submit_screen_title_coltwi);
		((EditText) findViewById(R.id.edit_text_caption)).setVisibility(View.GONE);
		((ViewGroup) findViewById(R.id.area_name_group)).setVisibility(View.GONE);
		((ViewGroup) findViewById(R.id.photo_submit_setting_viewgroup)).setVisibility(View.GONE);
		((TextView) findViewById(R.id.photo_submit_please_input_label)).setText(R.string.please_input_tweet);
		((TextView) findViewById(R.id.photo_submit_infomation_label)).setText(R.string.photo_infomation_label_colotwi);
	}
	
	@Override
	public void onClick(View v) {
		int id = v.getId();
		if( id == R.id.button_left ){
			setResult(RESULT_CANCELED);
			finish();
		}
		else if( id == R.id.button_right ){
			setResultForSubmit();
			finish();
		}
	}

	private void setResultForSubmit(){
		Intent data = new Intent();
		
		String caption = ((EditText) findViewById(R.id.edit_text_caption)).getText().toString();
		String comment = ((EditText) findViewById(R.id.edit_text_comment)).getText().toString();
		String permission = getConfig().getPhotoSubmitPermsValues().get(spinner.getSelectedItemPosition());
		data.putExtra(EXTRA_KEY_CAPTION, caption);
		data.putExtra(EXTRA_KEY_COMMENT, comment);
		data.putExtra(EXTRA_KEY_PERMISSION, permission);
		
		setResult(RESULT_OK, data);
	}
}
