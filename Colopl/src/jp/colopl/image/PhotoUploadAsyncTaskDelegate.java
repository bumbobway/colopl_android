package jp.colopl.image;

public interface PhotoUploadAsyncTaskDelegate {
	
	public void photoUploadSuccess();
	public void photoUploadFailure(PhotoUploadStatusCode.Error error);

}
