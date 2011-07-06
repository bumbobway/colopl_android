package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

public class AppPicker extends FrameLayout implements HorizontalScrollViewListener {

	private ImageView backArrow;
	private ImageView forwardArrow;
	private ObservableHorizontalScrollView scrollView;
	
	public AppPicker(Context context, AttributeSet attrs) {
		super(context, attrs);
	}
	
	protected void onFinishInflate(){
		backArrow = (ImageView) findViewById(R.id.app_back);
		forwardArrow = (ImageView) findViewById(R.id.app_fwd);
		scrollView = (ObservableHorizontalScrollView) findViewById(R.id.app_picker_hscroll);
		scrollView.setHorizontalScrollViewListener(this);
	}

	private void setArrowView(int x) {
        if( backArrow != null ){
        	backArrow.setVisibility( scrollView.isLeftEnd() ? View.INVISIBLE : View.VISIBLE );
        }
        if( forwardArrow != null ){
        	forwardArrow.setVisibility( scrollView.isRightEnd(x - getPaddingRight()) ? View.INVISIBLE : View.VISIBLE );
        }
	}

	@Override
	public void onScrollChanged(ObservableHorizontalScrollView scrollView, int x, int y, int oldx, int oldy, boolean scrolledToEnd) {
		setArrowView(x);
	}

	@Override
	public void onSizeChanged(ObservableHorizontalScrollView scrollView, int w, int h, int oldw, int oldh) {
    	setArrowView(scrollView.getScrollX());
	}
	
	public void setScroll(int nowAppCount, int appSize){
		scrollView.setScroll(nowAppCount, appSize);
	}

}
