package jp.colopl.api.docomo;

public class ResultInfo{
	private int totalCount = 0;
	private int resultCode = 0;
	private String errorMessage = null;
	
	ResultInfo(int totalCount, int resultCode, String errorMessage){
		this.totalCount = totalCount;
		this.resultCode = resultCode;
		this.errorMessage = errorMessage;
	}
	public ResultInfo() {
		
	}
	public void setTotalCount( int totalCount ){
		this.totalCount = totalCount;
	}
	public void setResultCode( int resultCode ){
		this.resultCode = resultCode;
	}
	public void setErrorMessage( String errorMessage ){
		this.errorMessage = errorMessage;
	}
	public int getTotalCount(){ return totalCount; };
	public int getResultCode(){ return resultCode; };
	public String getErrorMessage(){ return errorMessage; }
	
	public int getStatus(){ // 正常終了かどうか
		if( resultCode >= 2000 && resultCode <= 2999 ){
			return DoCoMoAPI.RESULT_SUCCEEDED;
		}
		if( resultCode >= 3000 && resultCode <= 3999 ){
			return DoCoMoAPI.RESULT_SERVICE_ERROR;
		}
		if( resultCode >= 4000 && resultCode <= 4999 ){
			return DoCoMoAPI.RESULT_AUTHORIZE_ERROR;
		}
		if( resultCode >= 5000 && resultCode <= 5999 ){
			return DoCoMoAPI.RESULT_SERVICE_ERROR;
		}
		return DoCoMoAPI.RESULT_UNKNOWN_ERROR;
	}
	
	public boolean isResultCodeOK(){
		return resultCode == 2000;
	}
	
	public boolean isNeedToAuthroize(){ // sp モードのサイトで「位置情報を利用する」のアプリ個別の同意が取れているか
		return resultCode == 4002;
	}

	
	public boolean isNeedToAuthroizeAll(){ // sp モードのサイトで「位置情報を利用する」の全体の同意が取れているか
		return resultCode == 4100;
	}

	public String getUrlForAuthorize(){
		if( isNeedToAuthroize() ){
			return errorMessage;
		}
		if( isNeedToAuthroizeAll() ){
			return DoCoMoAPI.SETTING_SITE_URL;
		}
		return null;
	}
	
	public String toString(){
		StringBuffer buf = new StringBuffer();
		buf.append("[totalCount: " + totalCount);
		buf.append(", resultCode: " + resultCode);
		buf.append(", errorMessage: " + (errorMessage == null ? "null" : errorMessage));
		buf.append("]");
		return buf.toString();
	}
}