package jp.colopl.image;

import java.io.File;

public interface PhotoTempOriginalAsyncTaskListener {
	public void photoTempOriginalSuccess(File f);
	public void photoTempOriginalFailure();
}
