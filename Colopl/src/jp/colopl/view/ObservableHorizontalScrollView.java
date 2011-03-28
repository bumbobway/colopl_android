package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.widget.HorizontalScrollView;

public class ObservableHorizontalScrollView extends HorizontalScrollView {

    private HorizontalScrollViewListener scrollViewListener = null;
    private Bitmap mBackApp = BitmapFactory.decodeResource(getResources(), R.drawable.back_app);
    private Bitmap mForwardApp = BitmapFactory.decodeResource(getResources(), R.drawable.forward_app);

    public ObservableHorizontalScrollView(Context context) {
        super(context);
    }

    public ObservableHorizontalScrollView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public ObservableHorizontalScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
    
    public void setHorizontalScrollViewListener(HorizontalScrollViewListener scrollViewListener) {
        this.scrollViewListener = scrollViewListener;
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

	@Override
	protected void onDraw(Canvas canvas) {

		super.onDraw(canvas);
		
		int scrollX = getScrollX();
		
		if (!isLeftEnd()) {
			canvas.drawBitmap(mBackApp, scrollX, this.getHeight()/2 - mBackApp.getHeight()/2, null);
		}
		
		
		if (!isRightEnd(scrollX - getPaddingRight())) {
			canvas.drawBitmap(mForwardApp, scrollX + getWidth() - mForwardApp.getWidth(), this.getHeight()/2 - mForwardApp.getHeight()/2, null);
		}

	}

}
