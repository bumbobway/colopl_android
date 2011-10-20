package jp.colopl.image.effect;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.Log;

public class SharpFilterEffect extends ConvolvFilterEffectBase {
	
	private int mLevel = 10;
	public SharpFilterEffect(Resources res) {
		super(res);
	}
	
	public void setLevel(int level){
		mLevel = level;
	}
	
	@Override
	public String getName() {
		return "Sharp";
	}

	@Override
	protected int[] getConvolvMatrix() {
		return new int[]{-1, -1, -1, -1, mLevel, -1, -1, -1, -1};
	}


}