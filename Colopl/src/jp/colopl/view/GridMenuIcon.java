package jp.colopl.view;

public class GridMenuIcon {

	private int iconId;  //icon画像のid
	private String title;
	private String targetUrl;
	
	public GridMenuIcon(int id, String title, String targetUrl) {  
        this.iconId = id;  
        this.title = title; 
        this.targetUrl = targetUrl;
    }
	
	public int getIconId() {
		return this.iconId;
	}
	
	public String getTitle() {
		return this.title;
	}
	
	public String getTargetUrl() {
		return this.targetUrl;
	}
}
