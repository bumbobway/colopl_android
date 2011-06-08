package jp.colopl.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.widget.LinearLayout;

public class LoadingPanel extends LinearLayout {

	private static final float ratio = 0.4f; // カーブが始まる高さの比率

	private Paint paint;
	
	public LoadingPanel(Context context, AttributeSet attrs) {
		super(context, attrs);
		setWillNotDraw(false);

		paint = new Paint();
		paint.setARGB(0x88, 0x00, 0, 0);
		paint.setAntiAlias(true);
		paint.setStyle(Paint.Style.FILL);

	}

	protected void onDraw (Canvas canvas){
		super.onDraw(canvas);
		int height = getHeight();
		int width = getWidth();
		float mid = (float)(height * ratio);
		Path path = new Path();
		path.moveTo(0, 0);
		path.lineTo(0, mid);
		path.quadTo(width/2, (float)(height * (2-ratio)), width, mid); // 曲線の下端が View の下端となるようにベジェの制御点を設定
		path.lineTo(width, 0);
		path.lineTo(0, 0);
		path.setFillType(Path.FillType.WINDING);
		canvas.drawPath(path, paint);
	}
}
