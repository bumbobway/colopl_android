package jp.colopl.cologram;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.widget.ImageView;

public class ImageEffectView extends View {
	
	private ImageView mImageView;
	private ImageEffectFilter mFilter;

	public ImageEffectView(Context context) {
		super(context);
	}
	
	public void setFilter(ImageEffectFilter filter) {
		mFilter = filter;
	}

	public void setBitmap(Bitmap bm) {
		Bitmap fxBm = mFilter.transform(bm);
		mImageView.setImageBitmap(fxBm);
		mImageView.setScaleType(ImageView.ScaleType.FIT_XY);
	}
}
