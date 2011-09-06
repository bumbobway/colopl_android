package jp.colopl.image;

public interface PhotoUploadAsyncTaskDelegate {
	
	public void photoUploadSuccess(String photoUrl);
	public void photoUploadFailure();

}
