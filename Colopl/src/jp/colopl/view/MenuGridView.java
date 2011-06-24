package jp.colopl.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.AbsListView;
import android.widget.GridView;

public class MenuGridView extends GridView implements GridView.OnScrollListener{

    public MenuGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
        
        int scrollPosition = getLastVisiblePosition();
    }
    
	@Override
	public void onScrollStateChanged(AbsListView view, int scrollState) {
		// TODO Auto-generated method stub
	}

	@Override
	public void onScroll(AbsListView view, int firstItem, int visibleItem, int toatlItemCount) {
	}    
}
