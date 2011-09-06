package jp.colopl.cologram;

import android.graphics.Bitmap;

public interface ImageEffectFilter {
	Bitmap transform(Bitmap b);
}
