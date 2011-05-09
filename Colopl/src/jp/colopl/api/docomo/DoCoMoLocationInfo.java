package jp.colopl.api.docomo;

import java.util.ArrayList;

public class DoCoMoLocationInfo {

	private ResultInfo resultInfo;
	private ArrayList<Feature> featureList;
	
	public DoCoMoLocationInfo(ResultInfo resultInfo){
		this(resultInfo, new ArrayList<Feature>());
	}

	public DoCoMoLocationInfo(ResultInfo resultInfo, ArrayList<Feature> featureList){
		this.resultInfo = resultInfo;
		this.featureList = featureList;
	}
	
	public DoCoMoLocationInfo() {
		this(new ResultInfo(), new ArrayList<Feature>());
	}

	public void setResultInfo( ResultInfo resultInfo ){
		this.resultInfo = resultInfo;
	}
	
	public ResultInfo getResultInfo(){
		return resultInfo;
	}
	
	public ArrayList<Feature> getFeatureList(){
		return featureList;
	}
	
	public Feature getFeature(){
		return getFeature(0);
	}
	
	public Feature getFeature(int i){
		if( featureList != null && i <= featureList.size() - 1){
			return featureList.get(i);
		}
		return null;
	}
	
	public String toString(){
		StringBuffer buf = new StringBuffer();
		buf.append("[");
		buf.append("ResultInfo: " + (resultInfo == null ? "null" : resultInfo.toString()) + ", ");
		buf.append("FeatureList: " + (featureList == null ? "null" : featureList.toString()) );
		buf.append("]");
		return buf.toString();
	}
}
