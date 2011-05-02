package jp.colopl.api.docomo;

import java.util.ArrayList;

public class LocationInfo {

	private ResultInfo resultInfo;
	private ArrayList<Feature> featureList;
	
	public LocationInfo(ResultInfo resultInfo){
		this(resultInfo, new ArrayList<Feature>());
	}

	public LocationInfo(ResultInfo resultInfo, ArrayList<Feature> featureList){
		this.resultInfo = resultInfo;
		this.featureList = featureList;
	}
	
	public LocationInfo() {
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
	
	public String toString(){
		StringBuffer buf = new StringBuffer();
		buf.append("[");
		buf.append("ResultInfo: " + (resultInfo == null ? "null" : resultInfo.toString()) + ", ");
		buf.append("FeatureList: " + (featureList == null ? "null" : featureList.toString()) );
		buf.append("]");
		return buf.toString();
	}
}
