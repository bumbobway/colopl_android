package jp.colopl.image.effect;

import android.graphics.Bitmap;

public interface FilterEffect {
	public Bitmap draw(Bitmap b);
	public Bitmap drawForThumbnail(Bitmap b);
	public String getName();
}
