package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

public class EffectButtonContainer extends FrameLayout {
	private EffectButton mButton;
	
	public EffectButtonContainer(Context context) {
		super(context);
	}
	
	public EffectButtonContainer(Context context, String title, Bitmap bm, int effectId) {
		this(context);
		LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View childView = inflater.inflate(R.layout.effect_button, this);
		TextView tv = (TextView)childView.findViewById(R.id.effect_button_title);
		tv.setText(title);
		mButton = (EffectButton)childView.findViewById(R.id.effect_button);
		
		Bitmap newImage = createRoundRectBitmap(bm);

		mButton.setBackgroundDrawable(new BitmapDrawable(newImage));
		mButton.setEffectId(effectId);
		setPadding(8, 10, 8, 13);
	}

	
	private Bitmap createRoundRectBitmap(Bitmap bm) {
		// 画像サイズ取得
		int width  = bm.getWidth();
		int height = bm.getHeight();

		// 切り取り領域となるbitmap生成
		Bitmap clipArea = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

		// 角丸矩形を描写
		Canvas c = new Canvas(clipArea);
		c.drawRoundRect(new RectF(0, 0, width, height), 12, 12, new Paint(Paint.ANTI_ALIAS_FLAG));

		// 角丸画像となるbitmap生成
		Bitmap newImage = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

		// 切り取り領域を描写
		Canvas canvas = new Canvas(newImage);
		Paint paint = new Paint();
		canvas.drawBitmap(clipArea, 0, 0, paint);

		// 切り取り領域内にオリジナルの画像を描写
		paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
		canvas.drawBitmap(bm, new Rect(0, 0, width, height), new Rect(0, 0, width, height), paint);
		
		return newImage;
	}

	@Override
	public void setOnClickListener(OnClickListener l) {
		mButton.setOnClickListener(l);
	}
	
	
}
