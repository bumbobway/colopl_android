package jp.colopl.image;

import java.io.File;

public interface PhotoUploadPreparationAsyncTaskListener {
	public void photoPrepSuccess(File f);
	public void photoPrepFailure(Exception e);
}
