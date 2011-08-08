package jp.colopl.cologram.filter;

public interface Filter {
	public void filter(int[] targetPixels, int[] layeredPixels, int width, int height);
}
