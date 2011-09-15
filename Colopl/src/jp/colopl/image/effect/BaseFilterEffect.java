package jp.colopl.image.effect;

import android.content.res.Resources;

abstract public class BaseFilterEffect implements FilterEffect {
	
	Resources mRes;
	
	BaseFilterEffect(Resources res) {
		this.mRes = res;
	}
	
	Resources getResources() {
		return mRes;
	}
	
	public String getName() {
		return new String();
	}

	// 新しいフィルタを追加する時の effectClassList に追加すれば OK
	@SuppressWarnings("unchecked")
	public static Class<? extends BaseFilterEffect>[] getFilterClassList() {
		return new Class[]{
				OriginalEffect.class, SepiaEffect.class, OldEffect.class, ColdEffect.class, DarkEffect.class,
				GreyEffect.class, WoodEffect.class, DarkPinkEffect.class, DarkGreenEffect.class, 
				NeonEffect.class, YelloEffect.class, GoldenEffect.class, NegafilterEffect.class 
		};
	}
}

