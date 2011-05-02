package jp.colopl.api.docomo;

public class Feature {
	private double latitude;
	private double longitude;
	private long time;
	private String timeStr;
	private String areaCode;
	private String areaName;
	private String address;
	private String adrCode;
	private String postCode;
	
	public void setLatitude(double latitude){
		this.latitude = latitude;
	}
	public void setLongitude(double longitude){
		this.longitude = longitude;
	}
	public void setTime(long time){
		this.time = time;
	}
	public void setTimeStr(String timeStr){
		this.timeStr = timeStr;
	}
	public void setAreaCode(String areaCode){
		this.areaCode = areaCode;
	}
	public void setAreaName(String areaName){
		this.areaName = areaName;
	}
	public void setAddress(String address){
		this.address = address;
	}
	public void setAdrCode(String adrCode){
		this.adrCode = adrCode;
	}
	public void setPostCode(String postCode){
		this.postCode = postCode;
	}
	
	public double getLatitude(){
		return latitude;
	}
	public double getLongitude(){
		return longitude;
	}
	public long getTime(){
		return time;
	}
	public String getTimeStr(){
		return timeStr;
	}
	public String getAreaCode(){
		return areaCode;
	}
	public String getAreaName(){
		return areaName;
	}
	public String getAddress(){
		return address;
	}
	public String getAdrCode(){
		return adrCode;
	}
	public String getPostCode(){
		return postCode;
	}
	
	public boolean hasAreaCode(){
		return areaCode != null;
	}
	public boolean hasAreaName(){
		return areaName != null;
	}
	public boolean hasAddress(){
		return address != null;
	}
	public boolean hasAdrCode(){
		return adrCode != null;
	}
	public boolean hasPostCode(){
		return postCode != null;
	}

	public String toString(){
		StringBuffer buf = new StringBuffer();
		buf.append("[lat: " + latitude);
		buf.append(", lon: " + longitude);
		buf.append(", time: " + time);
		buf.append(", timeStr: " + timeStr);
		buf.append(", areaCode: " + (areaCode == null ? "null" : areaCode));
		buf.append(", areaName: " + (areaName == null ? "null" : areaName));
		buf.append(", address: " + (address == null ? "null" : address));
		buf.append(", adrCode: " + (adrCode == null ? "null" : adrCode));
		buf.append(", postCode: " + (postCode == null ? "null" : postCode));
		buf.append("]");
		return buf.toString();
	}
}
