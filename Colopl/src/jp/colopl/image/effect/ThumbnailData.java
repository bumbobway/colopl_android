package jp.colopl.image.effect;

import android.graphics.Bitmap;

public class ThumbnailData {
	
	public Bitmap thumb;
	public String name;
	
	public ThumbnailData(Bitmap thumb, String name) {
		super();
		this.thumb = thumb;
		this.name = name;
	}

}
