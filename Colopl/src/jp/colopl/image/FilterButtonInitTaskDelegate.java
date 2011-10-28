package jp.colopl.image;

import jp.colopl.image.effect.ThumbnailData;

public interface FilterButtonInitTaskDelegate {
	void buttonGeneratedProgress(int mTaskType, ThumbnailData td);
	void buttonGenerateSucceeded(int mTaskType);
	void buttonGeneratedFailure(int mTaskType, Exception ex);
}
