package jp.colopl.view;

import java.util.ArrayList;

import jp.colopl.R;
import jp.colopl.util.HTTP;

import org.json.JSONException;
import org.json.JSONObject;

import com.github.droidfu.imageloader.ImageLoader;
import com.github.droidfu.imageloader.ImageLoaderHandler;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Message;
import android.util.Log;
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
    private ArrayList<BitmapDrawable> iconList = new ArrayList<BitmapDrawable>();

    public MenuGridAdapter(Context context) {
    	super(context, R.layout.app_menu_grid_row);
    	this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }
	
    public void setImageUrl(String imageUrl, MenuImageLoaderCallback callback) {
		this.imageUrl = imageUrl;
		getMenuImageBitmap(callback);
	}

    public interface MenuImageLoaderCallback{
    	public void loadedMenuImage();
    }
    
    private class MenuImageLoaderHandler extends ImageLoaderHandler{
    	MenuImageLoaderCallback callback;
    	public MenuImageLoaderHandler(String imageUrl, MenuImageLoaderCallback callback){
    		super(null, imageUrl);
    		this.callback = callback;
    	}
        protected boolean handleImageLoaded(final Bitmap bitmap, Message msg) {
        	new Thread(new Runnable(){
				@Override
				public void run() {
					boolean isSuccess = true;
		        	for(int i = 0; i < MenuGridAdapter.this.getCount(); i++ ){
		        		if( i > 0 && iconList.size() == 0 ){
		        			continue;
		        		}
		        		BitmapDrawable d = createMenuIconDrawable(bitmap, i);
		        		if( d != null) {
		        			try{
		        				iconList.add(i, d);
		        			} catch ( IndexOutOfBoundsException ex ){
		        				isSuccess = false;
		        				break;
		        			}
		        		}
		        	}
		        	if( isSuccess && callback != null ){
		        		callback.loadedMenuImage();
		        	}
				}        		
        	}).start();
        	return true;
        }
    }
    
	private void getMenuImageBitmap(MenuImageLoaderCallback callback) {
		MenuImageLoaderHandler handler = new MenuImageLoaderHandler(imageUrl, callback);
		ImageLoader.start(imageUrl, handler);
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
        } else{
        	holder = (MenuItemHolder) convertView.getTag();
        }

    	BitmapDrawable d = position < iconList.size() ? iconList.get(position) : null;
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

	private BitmapDrawable createMenuIconDrawable(Bitmap bitmap, int menuIconNum) {
		
		if (bitmap == null) {
			return null;
		}
		int width = bitmap.getWidth();
		int height = (int) (width * 0.8);
		int bitmapHeight = bitmap.getHeight();
		int y = height*menuIconNum;
		
		Bitmap menuIconBitmap = null;
		//小アプリによって、メニューアイコンの数が異なるため
		if (y + height > bitmapHeight){ // 画像の高さが足らないときは、切り取れる高さだけ切り取る。
			height = bitmapHeight - y;
		}
		if( height <= 0 ){
			return null;
		}
		
		menuIconBitmap = Bitmap.createBitmap(bitmap, 0, y, width, height);
		return new BitmapDrawable(menuIconBitmap);
	}
}
