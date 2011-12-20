package jp.colopl.image;

import java.io.File;

public interface PhotoTempFileAsyncTaskListener {
	public void photoTempFileSuccess(File f);
	public void photoTempFileFailure();
}
