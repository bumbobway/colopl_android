package jp.colopl.view;

import jp.colopl.view.ObservableHorizontalScrollView;

public interface HorizontalScrollViewListener {

	void onSizeChanged(ObservableHorizontalScrollView scrollView, int w, int h, int oldw, int oldh);
    void onScrollChanged(ObservableHorizontalScrollView scrollView, int x, int y, int oldx, int oldy, boolean scrolledToEnd);

}