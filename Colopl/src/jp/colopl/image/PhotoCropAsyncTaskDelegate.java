package jp.colopl.image;


public interface PhotoCropAsyncTaskDelegate {
	
	public void photoCropSuccess();
	public void photoCropFailure(PhotoUploadStatusCode.Error error);
}
