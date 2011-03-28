package jp.colopl.view;

import jp.colopl.view.ObservableHorizontalScrollView;

public interface HorizontalScrollViewListener {

    void onScrollChanged(ObservableHorizontalScrollView scrollView, int x, int y, int oldx, int oldy, boolean scrolledToEnd);

}