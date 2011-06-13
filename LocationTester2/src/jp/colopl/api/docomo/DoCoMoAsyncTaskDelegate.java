package jp.colopl.api.docomo;

public interface DoCoMoAsyncTaskDelegate {
	public void receiveSuccessDoCoMoLocationInfo(DoCoMoLocationInfo docomoLocationInfo);
	public void receiveErrorDoCoMoLocationInfo(DoCoMoLocationInfo docomoLocationInfo);
}
