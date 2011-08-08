package jp.colopl.cologram.filter;

import android.graphics.Color;
import android.util.Log;

// 覆い焼き
public class ColorDodgeFilter implements Filter {

	@Override
	public void filter(int[] targetPixels, int[] layeredPixels, int width, int height) {
		// Pixel 操作部分  
		// Dst = bg+fg>1.0 ? 1.0 : (bg>0.0 ? bg/(1.0-fg) : 0.0)
		for (int y = 0; y < height; y++) {  
			int offset = y * width;
			for (int x = 0; x < width; x++) {
				int idx = x + offset;
				int src = targetPixels[idx];
				int frm = layeredPixels[idx];
				
				int srcRed = Color.red(src);
				int frmRed = Color.red(frm);
				int red = frmRed >= 255 ? 255 : (srcRed * 255)/(255-frmRed) ;
				red = red >= 255 ? 255 : red;

				int srcGreen = Color.green(src);
				int frmGreen = Color.green(frm);
				int green = frmGreen >= 255 ? 255 : (srcGreen * 255)/(255-frmGreen) ;
				green = green >= 255 ? 255 : green;

				int srcBlue = Color.blue(src);
				int frmBlue = Color.blue(frm);
				int blue = frmBlue >= 255 ? 255 : (srcBlue * 255)/(255-frmBlue) ;
				blue = blue >= 255 ? 255 : blue;

				targetPixels[idx] = Color.argb(
						Color.alpha(src),
						red, green, blue
				);
			}  
		}  
	}
	
	
}
