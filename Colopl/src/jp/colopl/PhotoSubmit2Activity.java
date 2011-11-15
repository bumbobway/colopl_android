package jp.colopl;

import java.util.ArrayList;
import java.util.Map;

import android.content.Intent;
import android.net.ParseException;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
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

	public static final String TAG = "PhotoSubmit2Activity";
	
	public static final String EXTRA_KEY_CAPTION = "caption";
	public static final String EXTRA_KEY_COMMENT = "comment";
	public static final String EXTRA_KEY_PERMISSION = "permission";
	public static final String EXTRA_KEY_MAILADDRESS = "mail";

	private Spinner mSpinner;
	private String mAreaName;
	private String mPostFrom;
	private String mCommentBody;
	private jp.colopl.util.MailTo mMailToObj;
	private ArrayList<String> mPermList;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.photo_submit2);

		mPermList = null;
		
		Button backButton = (Button) findViewById(R.id.button_left);
		backButton.setOnClickListener(this);

		Button submitButton = (Button) findViewById(R.id.button_right);
		submitButton.setOnClickListener(this);

		((ViewGroup) findViewById(R.id.spot_name_group)).setVisibility(View.GONE);
		
		mAreaName = null;
		mPostFrom = null;
		mCommentBody = null;
		
		String mailAddress = getIntent().getExtras().getString(EXTRA_KEY_MAILADDRESS);
		parseMailAddress(mailAddress);

		if( mAreaName == null ){
			((ViewGroup) findViewById(R.id.area_name_group)).setVisibility(View.GONE);
		}
		else{
			((TextView) findViewById(R.id.area_name)).setText(mAreaName);
		}
		
		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, getConfig().getPhotoSubmitPermsNames());
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		mSpinner = (Spinner)findViewById(R.id.photo_submit_setting);
		mSpinner.setAdapter(adapter);
		
		if( mCommentBody != null ){
			((EditText) findViewById(R.id.edit_text_comment)).setText(
					mCommentBody.length() > 140 ? mCommentBody.substring(0,139) + "…" : mCommentBody );
		}
		
		if( mPostFrom != null && mPostFrom.equals("colotwi") ){
			setupViewForColotwi();
		}
		else{
			setupViewAsCustom();
		}

		if( mPermList == null || mPermList.size() == 0 ){
			mPermList = getConfig().getPhotoSubmitPermsValues();
		}
	}

	private boolean parseMailAddress(String mailaddr) {
		mMailToObj = null;
		try {
			mMailToObj = jp.colopl.util.MailTo.parse(mailaddr);
		} catch (ParseException e){
			Log.e(TAG, e.toString());
			return false;
		}
		if( mMailToObj == null ){ // just to be safe
			return false;
		}
		mAreaName = mMailToObj.getHeaders().get("areaname"); // MailTo オブジェクトの内部でパラメターアは小文字化されます
		mPostFrom = mMailToObj.getHeaders().get("postfrom");
		mCommentBody = mMailToObj.getHeaders().get("body");
		return true;
	}
		
	private void setupViewForColotwi(){
		((TextView) findViewById(R.id.text_title)).setText(R.string.photo_submit_screen_title_coltwi);
		((EditText) findViewById(R.id.edit_text_caption)).setVisibility(View.GONE);
		((ViewGroup) findViewById(R.id.area_name_group)).setVisibility(View.GONE);
		((ViewGroup) findViewById(R.id.photo_submit_setting_viewgroup)).setVisibility(View.GONE);
		((TextView) findViewById(R.id.photo_submit_please_input_label)).setText(R.string.please_input_tweet);
		((TextView) findViewById(R.id.photo_submit_infomation_label)).setText(R.string.photo_infomation_label_colotwi);
	}
	
	private void setupViewAsCustom(){
		Map<String, String> headers = mMailToObj.getHeaders();
		String value = null;

		if( (value = headers.get("strheader")) != null ){
			((TextView) findViewById(R.id.text_title)).setText(value);
		}

		if( (value = headers.get("strlabel")) != null ){
			((TextView) findViewById(R.id.photo_submit_please_input_label)).setText(value);
		}
		
		if( (value = headers.get("showcaption")) != null && value.equals("0") ){
			((EditText) findViewById(R.id.edit_text_caption)).setVisibility(View.GONE);
		}
		else if( (value = headers.get("phcaption")) != null ){
			((EditText) findViewById(R.id.edit_text_caption)).setHint(value);
		}

		if( (value = headers.get("showcomment")) != null && value.equals("0") ){
			((EditText) findViewById(R.id.edit_text_comment)).setVisibility(View.GONE);
		}
		else if( (value = headers.get("phcomment")) != null ){
			((EditText) findViewById(R.id.edit_text_comment)).setHint(value);
		}
		
		if( (value = headers.get("spotname")) != null ){
			((ViewGroup) findViewById(R.id.spot_name_group)).setVisibility(View.VISIBLE);
			((TextView) findViewById(R.id.spot_name)).setText(value);
		}
		
		// ユーザが設定できる公開範囲のリストをスピナーに設定する
		if( (value = headers.get("permlist")) != null ){
			ArrayList<String> permListMaster = getConfig().getPhotoSubmitPermsValues();
			ArrayList<String> permStrListMaster = getConfig().getPhotoSubmitPermsNames();
			ArrayList<String> permStrList = new ArrayList<String>();
			String[] permList = TextUtils.split(value, ",");

			mPermList = new ArrayList<String>();

			for(String perm : permList){
				int index = permListMaster.indexOf(perm);
				if( index != -1 ){
					if( index >= 0 && index < permStrListMaster.size() ){
						mPermList.add(perm);
						permStrList.add( permStrListMaster.get(index) );
					}
				}
			}
			if( mPermList.size() != 0 ){
				ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, permStrList);
				adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				mSpinner.setAdapter(adapter);
			}
		}
		
		if( (value = headers.get("permidx")) != null ){
			int idx = -1;
			try{
				idx = Integer.parseInt(value);
			} catch(NumberFormatException ex){
			}
			if( idx >= 0 && idx < mPermList.size() ){
				mSpinner.setSelection(idx);
			}
		}
		
		if( (value = headers.get("infolabel")) != null ){
			((TextView) findViewById(R.id.photo_submit_infomation_label)).setText(value);
		}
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
		data.putExtra(EXTRA_KEY_CAPTION, caption);
		data.putExtra(EXTRA_KEY_COMMENT, comment);
		String permission = mPermList.get(mSpinner.getSelectedItemPosition());
		data.putExtra(EXTRA_KEY_PERMISSION, permission);
		
		setResult(RESULT_OK, data);
	}
}
