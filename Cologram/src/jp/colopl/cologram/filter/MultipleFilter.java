package jp.colopl.cologram.filter;

import android.graphics.Color;

public class MultipleFilter implements Filter {

	@Override
	public void filter(int[] targetPixels, int[] layeredPixels, int width, int height) {
		// Pixel 操作部分  
		for (int y = 0; y < height; y++) {  
			int offset = y * width;
			for (int x = 0; x < width; x++) {
				int idx = x + offset;
				int src = targetPixels[idx];
				int frm = layeredPixels[idx];
				targetPixels[idx] = Color.argb(
						Color.alpha(src),
						Color.red(src)   * Color.red(frm) / 255,
						Color.green(src) * Color.green(frm) / 255,
						Color.blue(src) * Color.blue(frm) / 255
				);  
			}  
		}  
	}

}
