package jp.colopl.view;

import java.util.List;

import jp.colopl.R;
import jp.colopl.util.HTTP;

import org.json.JSONException;
import org.json.JSONObject;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class MenuGridAdapter extends ArrayAdapter<JSONObject> {
	
    private LayoutInflater inflater;  
	private String imageUrl;
	private List<JSONObject> items;
    private Bitmap menuImageBitmap;
    
    public MenuGridAdapter(Context context, String imageUrl, List<JSONObject> items) {
    	super(context, R.layout.app_menu_grid_row, items);
    	this.imageUrl = imageUrl;
    	this.items = items;
    	this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    	getMenuImageBitmap();
    }
	
    private void getMenuImageBitmap() {
    	try {
    		menuImageBitmap = HTTP.image(imageUrl);
    	} catch (Exception e) {
    	}
    }
    
    @Override  
    public View getView(int position, View convertView, ViewGroup parent) {  
        if (convertView == null) {  
            convertView = inflater.inflate(R.layout.app_menu_grid_row, parent, false);
        }
        
        ImageView imageView = (ImageView)convertView.findViewWithTag(R.id.imageView);
        BitmapDrawable d = createMenuIconDrawable(position);
        if (d != null) {
        	imageView.setImageDrawable(d);
        }
        
        TextView titleView = (TextView)convertView.findViewById(R.id.titleView);
        TextView targetUrlView = (TextView) convertView.findViewById(R.id.targetUrlView);
        
		try {
			JSONObject json = items.get(position);
			titleView.setText(json.getString("caption"));
			targetUrlView.setText(json.getString("linkUrl"));
		} catch (JSONException e) {
			e.printStackTrace();
		}
        
        return convertView;
    }
	
	private BitmapDrawable createMenuIconDrawable(int menuIconNum) {
		
		if (menuImageBitmap == null) {
			return null;
		}
		int width = menuImageBitmap.getWidth();
		int height = (int) (width * 0.8);
		int bitmapHeight = menuImageBitmap.getHeight();
		int y = height*menuIconNum;
		
		Bitmap menuIconBitmap = null;
		//小アプリによって、メニューアイコンの数が異なるため
		if (y > bitmapHeight) return null;
		
		menuIconBitmap = Bitmap.createBitmap(menuImageBitmap, 0, y, width, height);
		return new BitmapDrawable(menuIconBitmap);
	}
}
