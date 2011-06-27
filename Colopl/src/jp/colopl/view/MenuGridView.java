package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.AbsListView;
import android.widget.GridView;

public class MenuGridView extends GridView implements GridView.OnScrollListener{

    public MenuGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
        
//        int scrollPosition = getLastVisiblePosition();
    }
    
    public Boolean getIsShow() {
    	if(getVisibility() == View.GONE) {
    		return false;
    	} else {
    		return true;
    	}
    }
    
    public void show() {
    	setVisibility(View.VISIBLE);
    	setAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.scaleup));
    }
    
    public void hide() {
    	setAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.fadeout));
    	setVisibility(View.GONE);
    }
    
	@Override
	public void onScrollStateChanged(AbsListView view, int scrollState) {
	}

	@Override
	public void onScroll(AbsListView view, int firstItem, int visibleItem, int toatlItemCount) {
		scrollTo(0, 0);
	}    
}
