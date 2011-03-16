package jp.colopl;

public class ColoplApp {
	private String id;
	private String name;
	private String url;
	private String iconUrl;
	public ColoplApp(String id, String name, String url, String iconUrl) {
		super();
		this.id = id;
		this.name = name;
		this.url = url;
		this.iconUrl = iconUrl;
	}
	public String getId() {
		return id;
	}
	public String getName() {
		return name;
	}
	public String getUrl() {
		return url;
	}
	public String getIconUrl() {
		return iconUrl;
	}
}
