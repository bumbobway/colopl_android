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
				NoEffect.class, SepiaEffect.class, SepiaEffect2.class, ColdEffect.class, DarkEffect.class,
				DarkPinkEffect.class, GoldenEffect.class, GreenEffect.class, GreyScalerEffect.class,
				InvertedEffect.class, NeonEffect.class, WoodEffect.class, YellowizerEffect.class
		};
	}
}

