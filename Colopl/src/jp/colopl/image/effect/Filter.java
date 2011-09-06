package jp.colopl.image.effect;

import android.graphics.Bitmap;

public class Filter {
	private String mDisplayName = "null";
	public FilterEffect mEffect;
	
	public Filter(FilterEffect effect) {
		this.mEffect = effect;
		this.mDisplayName = effect.getName();
	}
	
	public Filter(String name, FilterEffect effect) {
		this.mEffect = effect;
		this.mDisplayName = name;
	}
	
	public String getDisplayName() {
		return this.mDisplayName;
	}
	
	public Bitmap drawFilter(Bitmap b) {
		return this.mEffect.draw(b);
	}
}
