package jp.colopl.image;

import jp.colopl.image.effect.ThumbnailData;

public interface FilterButtonInitTaskDelegate {
	void buttonGeneratedProgress(ThumbnailData td);
	void buttonGenerateSucceeded();
	void buttonGeneratedFailure(Exception ex);
}
