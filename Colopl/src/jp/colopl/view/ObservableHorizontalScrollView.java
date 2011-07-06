package jp.colopl.view;

import jp.colopl.R;
import android.app.Activity;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class ObservableHorizontalScrollView extends HorizontalScrollView {

	private static final String TAG = "ObservableHorizontalScrollView";
	
	public static final int MAX_SHOW = 4;
    private HorizontalScrollViewListener scrollViewListener = null;
    private ImageView mBackAppView;
    private ImageView mFowardAppView;
    private LinearLayout appPicker;

    public ObservableHorizontalScrollView(Context context) {
        super(context);
    }

    public ObservableHorizontalScrollView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public ObservableHorizontalScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
    
    private ImageView getBackArrowView(){
    	Context context = getContext();
    	if( mBackAppView == null && context instanceof Activity ){
        	mBackAppView = (ImageView) ((Activity) context).findViewById(R.id.app_back);
    	}
    	return mBackAppView;
    }

    private ImageView getForwardArrowView(){
    	Context context = getContext();
    	if( mFowardAppView == null && context instanceof Activity ){
    		mFowardAppView = (ImageView) ((Activity)context).findViewById(R.id.app_fwd);
    	}
    	return mFowardAppView;
    }
    
    public void setHorizontalScrollViewListener(HorizontalScrollViewListener scrollViewListener) {
        this.scrollViewListener = scrollViewListener;
    }

    @Override
    protected void onSizeChanged (int w, int h, int oldw, int oldh){
    	super.onSizeChanged(w, h, oldw, oldh);
    	setArrowView(getScrollX());
    }
    
    @Override
    protected void onScrollChanged(int x, int y, int oldx, int oldy) {
        super.onScrollChanged(x, y, oldx, oldy);
        if(scrollViewListener != null) {
            scrollViewListener.onScrollChanged(this, x, y, oldx, oldy, isRightEnd(x) );
        }
        setArrowView(x);
    }

	private void setArrowView(int x) {
		ImageView backArrowView = getBackArrowView();
        if( backArrowView != null ){
        	backArrowView.setVisibility( isLeftEnd() ? View.INVISIBLE : View.VISIBLE );
        }
        ImageView forwardArrowView = getForwardArrowView();
        if( forwardArrowView != null ){
/*
        	Log.d("----", "x = " + x);
        	Log.d("----", "getPaddingRight = " + getPaddingRight());
        	Log.d("----", "x - getPaddingRight = " + (x - getPaddingRight()) );
 */
        	forwardArrowView.setVisibility( isRightEnd(x - getPaddingRight()) ? View.INVISIBLE : View.VISIBLE );
        }
	}

    public boolean isLeftEnd(){
    	return computeHorizontalScrollOffset() == 0;
    }

    public boolean isRightEnd(int x){
/*
    	Log.d("----", "computeHorizontalScrollRange = " + computeHorizontalScrollRange());
    	Log.d("----", "computeHorizontalScrollExtent = " + computeHorizontalScrollExtent());
    	Log.d("----", "computeHorizontalScrollRange - computeHorizontalScrollExtent = " + (computeHorizontalScrollRange() - computeHorizontalScrollExtent()));
 */
    	int i = computeHorizontalScrollRange() - computeHorizontalScrollExtent();
		return x == i;
    }

	public void setScroll(int nowAppCount, int appSize) {
		int newPage = nowAppCount / MAX_SHOW;
		int indexAppLeft = newPage * MAX_SHOW;
		FooterButtonContainer button = (FooterButtonContainer) getAppPicker().getChildAt(indexAppLeft);
		int newLeft = 0;
		if( button != null ){
			newLeft = button.getLeft();
		}
		scrollTo( newLeft , 0 );
	}

	private LinearLayout getAppPicker(){
		if( appPicker == null ){
			appPicker = (LinearLayout) findViewById(R.id.app_picker);		
		}
		return appPicker;
	}
	
}
