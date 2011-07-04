package jp.colopl.view;

import jp.colopl.R;
import jp.colopl.StartActivity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;

public class ObservableHorizontalScrollView extends HorizontalScrollView {

    private HorizontalScrollViewListener scrollViewListener = null;
    private Bitmap mBackApp = BitmapFactory.decodeResource(getResources(), R.drawable.back_app);
    private Bitmap mForwardApp = BitmapFactory.decodeResource(getResources(), R.drawable.forward_app);
    private ImageView mBackAppView;
    private ImageView mFowardAppView;
    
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
    	if( mBackAppView == null && context instanceof StartActivity ){
        	mBackAppView = (ImageView) ((StartActivity) context).findViewById(R.id.app_back);
    	}
    	return mBackAppView;
    }

    private ImageView getForwardArrowView(){
    	Context context = getContext();
    	if( mFowardAppView == null && context instanceof StartActivity ){
    		mFowardAppView = (ImageView) ((StartActivity)context).findViewById(R.id.app_fwd);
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
        	backArrowView.setVisibility( isLeftEnd() ? View.VISIBLE : View.INVISIBLE );
        }
        ImageView forwardArrowView = getForwardArrowView();
        if( forwardArrowView != null ){
/*
        	Log.d("----", "x = " + x);
        	Log.d("----", "getPaddingRight = " + getPaddingRight());
        	Log.d("----", "x - getPaddingRight = " + (x - getPaddingRight()) );
 */
        	forwardArrowView.setVisibility( isRightEnd(x - getPaddingRight()) ? View.VISIBLE : View.INVISIBLE );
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

}
