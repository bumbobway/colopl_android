package jp.colopl.view;

public class AppMenuItem {
		
	private String title;
	private String targetUrl;
	
	public AppMenuItem(String title, String targetUrl) {  
        this.title = title; 
        this.targetUrl = targetUrl;
    }
	
	public String getTitle() {
		return this.title;
	}
	
	public String getTargetUrl() {
		return this.targetUrl;
	}
}
