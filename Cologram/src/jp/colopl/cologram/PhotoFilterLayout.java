package jp.colopl.cologram;

import android.content.Context;
import android.graphics.Canvas;
import android.widget.LinearLayout;

public class PhotoFilterLayout extends LinearLayout {
	public PhotoFilterLayout(Context context) {
		super(context);
	}

	protected void onDraw (Canvas canvas){
		super.onDraw(canvas);
		int height = getHeight();
		int width = getWidth();
	}
}
