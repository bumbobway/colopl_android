package jp.colopl.locationtester2;

import java.util.ArrayList;

import jp.colopl.locationtester2.util.LocationUtil;

import android.content.Context;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

public class LocationArrayAdapter extends ArrayAdapter<Location> {
	
	static class ViewHolder {  
	    TextView text;
	}  
	
	private ArrayList<Location> items;
	private LayoutInflater inflater;
	private int PINK = Color.rgb(255, 118, 164);

	public LocationArrayAdapter(Context context, int textViewResourceId, ArrayList<Location> items) {  
		super(context, textViewResourceId, items);  
		this.items = items;  
		this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	}
	
	public View getView(int position, View convertView, ViewGroup parent) {  
	    ViewHolder holder;  
	      
	    // ビューを受け取る  
	    View view = convertView;  
	    if (view == null) {  
	        // 受け取ったビューがnullなら新しくビューを生成  
	        view = inflater.inflate(R.layout.list_item, null);  
	          
	        TextView textView = (TextView)view.findViewById(R.id.text);  
	        holder = new ViewHolder();  
	        holder.text = textView;  
	          
	        view.setTag(holder);  
	    } else {  
	        holder = (ViewHolder)view.getTag();  
	    }  
	    
	    // 表示すべきデータの取得
	    Location item = (Location)items.get(position);
	    TextView text = holder.text;
	    text.setText(LocationUtil.toString(item));
	    String provider = item.getProvider();
	    text.setTextColor( provider.equals( LocationManager.GPS_PROVIDER) ? Color.GREEN
	    					: provider.equals( LocationTester2Application.PROVIDER_PE ) ? Color.CYAN 
	    					: provider.equals(LocationTester2Application.PROVIDER_CDMACELL ) ? Color.YELLOW
	    					: PINK
	    					);  
	    
	    
	    return view;  
	}  
}
