package jp.colopl.view;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.AdapterView.OnItemClickListener;

public class MenuGridView extends GridView {

    public MenuGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
		setOnItemClickListener(new OnItemClickListener() {
	        public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
	        	Log.e("やったーーーーー", Long.toString(id) + "+" + Integer.toString(position));
	        }
	    });
    }
}
