package jp.colopl;

import android.os.Parcel;
import android.os.Parcelable;

public class ColoplApp implements Parcelable{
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

	public ColoplApp(Parcel in) {
		id = in.readString();
		name = in.readString();
		url = in.readString();
		iconUrl = in.readString();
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
	
	
	public static final Parcelable.Creator<ColoplApp> CREATOR = new Parcelable.Creator<ColoplApp>() {  
		public ColoplApp createFromParcel(Parcel in) {  
			return new ColoplApp(in);  
		}  

		public ColoplApp[] newArray(int size) {  
			return new ColoplApp[size];  
		}  
	};  
	
	@Override
	public int describeContents() {
		return 0;
	}

	@Override
	public void writeToParcel(Parcel dest, int flags) {
		dest.writeString(id);
		dest.writeString(name);
		dest.writeString(url);
		dest.writeString(iconUrl);		
	}
}
