package jp.colopl.image.effect;

public interface FilterButtonInitTaskDelegate {
	void buttonGeneratedSuccess(ThumbnailData td);
	void buttonGeneratedFailure();
}
