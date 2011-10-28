package jp.colopl.image.effect;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import android.content.res.Resources;
import android.graphics.Bitmap;

public class Filter {

	private String mDisplayName = "null";
	public FilterEffect mEffect;
	
	public static List<Filter> getFilterOps( Class<? extends BaseFilterEffect>[] effectClassList, Resources resources) {

		ArrayList<Filter> filterOps = new ArrayList<Filter>();

		Class<?>[] parameterTypes = { Resources.class };
		Object[] args = { resources };
		
		for( Class<? extends BaseFilterEffect> cls : effectClassList ){
			try {
				Constructor<? extends BaseFilterEffect> constructor = cls.getConstructor(parameterTypes);
				BaseFilterEffect effect = constructor.newInstance(args);
				filterOps.add(new Filter(effect));
			} catch (SecurityException e) {
				e.printStackTrace();
			} catch (NoSuchMethodException e) {
				e.printStackTrace();
			} catch (IllegalArgumentException e) {
				e.printStackTrace();
			} catch (InstantiationException e) {
				e.printStackTrace();
			} catch (IllegalAccessException e) {
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				e.printStackTrace();
			}
		}
		return filterOps;
	}
	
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
	
	public Bitmap drawFilter(Bitmap b, boolean forThumbnail) {
		if( forThumbnail ){
			return this.mEffect.drawForThumbnail(b);
		}
		else{
			return this.mEffect.draw(b);
		}
	}
	
}
