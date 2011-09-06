package jp.colopl.image.effect;

import android.content.res.Resources;

abstract public class BaseFilterEffect implements FilterEffect {
	
	Resources res;
	
	BaseFilterEffect(Resources res) {
		this.res = res;
	}
	
	Resources getResources() {
		return res;
	}
	
	public String getName() {
		return new String();
	}
}
