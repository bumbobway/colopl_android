package jp.colopl.image;

import jp.colopl.image.effect.ThumbnailData;

public interface FilterButtonInitTaskDelegate {
	void buttonGeneratedSuccess(ThumbnailData td);
	void buttonGeneratedFailure();
}
