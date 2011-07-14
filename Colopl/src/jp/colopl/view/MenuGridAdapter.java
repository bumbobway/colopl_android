package jp.colopl.view;

import java.util.ArrayList;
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
	
	public class MenuItemHolder{
		private ImageView imageView;
		private TextView titleView;
		private String targetUrl;
		public String getTargetUrl(){
			return targetUrl;
		}
	}
	
    private LayoutInflater inflater;  
	private String imageUrl;
    private Bitmap menuImageBitmap;
    private ArrayList<BitmapDrawable> iconList = new ArrayList<BitmapDrawable>();
    
    public MenuGridAdapter(Context context, String imageUrl, List<JSONObject> items) {
    	super(context, R.layout.app_menu_grid_row, items);
    	this.imageUrl = imageUrl;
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
    	MenuItemHolder holder;
    	if (convertView == null) {  
            convertView = inflater.inflate(R.layout.app_menu_grid_row, parent, false);
            ImageView imageView = (ImageView)convertView.findViewById(R.id.imageView);
            TextView titleView = (TextView)convertView.findViewById(R.id.titleView);
            holder = new MenuItemHolder();
            holder.imageView = imageView;
            holder.titleView = titleView;
            convertView.setTag(holder);
        }
        else{
        	holder = (MenuItemHolder) convertView.getTag();
        }

    	BitmapDrawable d = position < iconList.size() ? iconList.get(position) : null;
    	if( d == null ){
    		 d = createMenuIconDrawable(position);
    		 iconList.add(position, d);
    	}

//    	BitmapDrawable d = createMenuIconDrawable(position);
        holder.imageView.setImageDrawable(d);
        
		try {
			JSONObject json = getItem(position);
			holder.titleView.setText(json.getString("caption"));
			holder.targetUrl = json.getString("linkUrl");
		} catch (JSONException e) {
			e.printStackTrace();
		}
        
        return convertView;
    }
	
    public void clear(){
    	super.clear();
    	iconList.clear();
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
		if (y + height > bitmapHeight){ // 画像の高さが足らないときは、切り取れる高さだけ切り取る。
			height = bitmapHeight - y;
		}
		
		menuIconBitmap = Bitmap.createBitmap(menuImageBitmap, 0, y, width, height);
		return new BitmapDrawable(menuIconBitmap);
	}
}
