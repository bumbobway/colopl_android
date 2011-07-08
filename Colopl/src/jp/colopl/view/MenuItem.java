package jp.colopl.view;

public class MenuItem {
		
	private String title;
	private String targetUrl;
	
	public MenuItem(String title, String targetUrl) {  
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
