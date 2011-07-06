package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.util.AttributeSet;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

public class ObservableHorizontalScrollView extends HorizontalScrollView {

	private static final String TAG = "ObservableHorizontalScrollView";
	
	public static final int MAX_SHOW = 4;
    private HorizontalScrollViewListener scrollViewListener = null;
    private LinearLayout appPickerContainer;

    public ObservableHorizontalScrollView(Context context) {
        super(context);
    }

    public ObservableHorizontalScrollView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public ObservableHorizontalScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
    
	protected void onFinishInflate(){
		appPickerContainer = (LinearLayout) findViewById(R.id.app_picker_container);
	}
	
    public void setHorizontalScrollViewListener(HorizontalScrollViewListener scrollViewListener) {
        this.scrollViewListener = scrollViewListener;
    }

    @Override
    protected void onSizeChanged (int w, int h, int oldw, int oldh){
    	super.onSizeChanged(w, h, oldw, oldh);
    	if( scrollViewListener != null ){
    		scrollViewListener.onSizeChanged(this, w, h, oldw, oldh);
    	}
    }
    
    @Override
    protected void onScrollChanged(int x, int y, int oldx, int oldy) {
        super.onScrollChanged(x, y, oldx, oldy);
        if(scrollViewListener != null) {
            scrollViewListener.onScrollChanged(this, x, y, oldx, oldy, isRightEnd(x) );
        }
    }

    public boolean isLeftEnd(){
    	return computeHorizontalScrollOffset() == 0;
    }

    public boolean isRightEnd(int x){
    	int i = computeHorizontalScrollRange() - computeHorizontalScrollExtent();
		return x == i;
    }

	public void setScroll(int nowAppCount, int appSize) {
		int newPage = nowAppCount / MAX_SHOW;
		int indexAppLeft = newPage * MAX_SHOW;
		FooterButtonContainer button = getFooterButtonContainer(indexAppLeft);
		int newLeft = 0;
		if( button != null ){
			newLeft = button.getLeft();
		}
		scrollTo( newLeft , 0 );
	}

	public FooterButtonContainer getFooterButtonContainer(int index){
		return (FooterButtonContainer) appPickerContainer.getChildAt(index);
	}
	
	public LinearLayout getAppPickerContainer(){
		return appPickerContainer;
	}
}
