package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.AnimationDrawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class LoadingPanel extends LinearLayout {

	private static final float RATIO = 0.5f; // カーブが始まる高さの比率

	private Paint paint;
	
	private ImageView dogProgressImageView;
	private TextView dogProgressMessage;
	private AnimationDrawable dogProgressAnimation;
	
	public LoadingPanel(Context context, AttributeSet attrs) {
		super(context, attrs);
		
		setWillNotDraw(false);
		
		paint = new Paint();
		paint.setARGB(0x88, 0x00, 0, 0);
		paint.setAntiAlias(true);
		paint.setStyle(Paint.Style.FILL);

	}
	
	@Override
	protected void onFinishInflate(){
		
		dogProgressImageView = (ImageView) findViewById(R.id.dogProgressImage);
		dogProgressMessage = (TextView) findViewById(R.id.progressMessage);
		
		dogProgressAnimation = (AnimationDrawable) getResources().getDrawable(R.anim.loading_panel_anim);
		dogProgressImageView.setBackgroundDrawable(dogProgressAnimation);
	}
	
	@Override
	protected void onDraw (Canvas canvas){
		super.onDraw(canvas);
		int height = getHeight();
		int width = getWidth();
		float mid = (float)(height * RATIO);
		Path path = new Path();
		path.moveTo(0, 0);
		path.lineTo(0, mid);
		path.quadTo(width/2, (float)(height * (2-RATIO)), width, mid); // 曲線の下端が View の下端となるようにベジェの制御点を設定
		path.lineTo(width, 0);
		path.lineTo(0, 0);
		path.setFillType(Path.FillType.WINDING);
		canvas.drawPath(path, paint);
	}
	
	public boolean isShown(){
		return getVisibility() == View.VISIBLE;
	}
	
	public boolean showLoadingPanel(int messageId) {
		if(getVisibility() == View.VISIBLE) {
			return false;
		}
		dogProgressMessage.setText(messageId);
		setVisibility(View.VISIBLE);
		setAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.fadein));
		//onCreate直後、postしないとアニメーションが動いてくれないため
		this.post( new Runnable() {
			@Override
			public void run() {
				dogProgressAnimation.start();
			}
		});
		return true;
	}
	
	public boolean dismissLoadingPanel() {
		if(getVisibility() == View.GONE) {
			return false;//dissmissの状態で、dissmissを呼ぶとfadeoutのとき一瞬ちらつくため
		}
		setAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.fadeout));
		dogProgressAnimation.stop();
		setVisibility(View.GONE);
		return true;
	}
}
