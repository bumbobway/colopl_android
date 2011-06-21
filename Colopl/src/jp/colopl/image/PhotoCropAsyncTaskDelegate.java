package jp.colopl.image;


public interface PhotoCropAsyncTaskDelegate {
	
	public enum AsyncCropReturnValue {
		NONE, UNKNOWN_ERROR, READ_ERROR, RESIZE_ERROR 
	}
	
	public void photoCropSuccess();
	public void photoCropFailure(AsyncCropReturnValue error);
}
