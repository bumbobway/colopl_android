package jp.colopl;

import java.util.ArrayList;

import jp.colopl.view.ImageButton;
import android.app.AlertDialog;
import android.app.ListActivity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Toast;

public class SortingAppActivity extends ListActivity implements OnClickListener, OnItemClickListener {

	public static final String KEY_APP_LIST = "app";

	ArrayList<Parcelable> coloplApps; // list of ColoplApp
	ArrayList<Integer> history = new ArrayList<Integer>();
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		getWindow().requestFeature(Window.FEATURE_NO_TITLE);
		getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
		setContentView(R.layout.sorting_app_list);
		
		Intent intent = getIntent();
		Bundle extras = intent.getExtras();

		coloplApps = (ArrayList<Parcelable>) extras.getParcelableArrayList(KEY_APP_LIST);
		
		SortingAppAdapter adapter = new SortingAppAdapter(this, R.layout.sorting_app_list_row, coloplApps);
		setListAdapter(adapter);
		getListView().setOnItemClickListener(this);

		ImageButton closeButton = (ImageButton)findViewById(R.id.button_close);
		closeButton.setOnClickListener(this);

		
		Toast.makeText(this, getString(R.string.please_sort_apps), Toast.LENGTH_LONG);
		
	}

	@Override
	public void onClick(View v) {
		int id = v.getId();
		if( id == R.id.button_close ){
			confirmToFinish();
		}
	}
	
	private void confirmToFinish(){
		SortingAppAdapter adapter = (SortingAppAdapter) getListAdapter();
		if ( adapter.getHistorySize() == 0 ) {
			finish();
			return;
		}
		
		new AlertDialog.Builder(this)
		.setIcon(R.drawable.kuma)
		.setTitle(R.string.confirm)
		.setMessage(R.string.sorting_app_confirm_to_finish)
		.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener(){
			@Override
			public void onClick(DialogInterface dialog, int which) {
				finish();
			}
		})
		.setNegativeButton(R.string.cancel, null)
		.show();

	}

	private void updateAndFinish() {
		Intent data = new Intent();
		data.putParcelableArrayListExtra(KEY_APP_LIST, coloplApps);
		setResult(RESULT_OK, data);
		finish();
	}

	// キー押下時
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			// 戻るボタン押下時
			SortingAppAdapter adapter = (SortingAppAdapter) getListAdapter();
			if ( adapter.getHistorySize() != 0 ) {
				((SortingAppAdapter) getListAdapter()).undoAppSelection();
			} else {
				this.finish();
			}
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		SortingAppAdapter adapter = (SortingAppAdapter) getListAdapter();
		adapter.selectToSwapItem(position);
		if( adapter.getHistorySize() == adapter.getCount() ){
			showDialogToConfirm();
		}
	}
	
	private void showDialogToConfirm(){
		new AlertDialog.Builder(this)
			.setIcon(R.drawable.kuma)
			.setTitle(R.string.confirm)
			.setMessage(R.string.sorting_app_confirm_to_update_message)
			.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener(){
				@Override
				public void onClick(DialogInterface dialog, int which) {
					updateAndFinish();
				}
			})
			.setNegativeButton(R.string.no, null)
			.show();
	}
}
