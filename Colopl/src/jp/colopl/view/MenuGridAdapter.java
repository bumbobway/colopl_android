package jp.colopl.view;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;

import jp.colopl.R;
import jp.colopl.util.HTTP;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class MenuGridAdapter extends ArrayAdapter<MenuIcon> {

    private LayoutInflater inflater;  
    private int layoutId;
    private Bitmap gridMenuImage;
    
    //MenuIconの縦横の長さ
	private final int MENU_ICON_WIDTH = 100;
	private final int MENU_ICON_HEIGHT = 80;
	
	//各小アプリのメニューアイコンタイトルが入った配列
//	private List<String> menuIconTitleList;
	
    public class ViewHolder {  
        TextView textView;  
        ImageView imageView;
    }   
    
    public MenuGridAdapter(Context context, int layoutId, List<MenuIcon> objects) {  
        super(context, 0, objects);
        this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);  
        this.layoutId = layoutId;
        
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		
        //menuIconTitleをjsonから取得
//		String data = prefs.getString("menuIconTitleList", null);
//		try {
//			menuIconTitleList = new ArrayList<String>();
//			JSONArray jsonArray = new JSONArray(data);
//			for (int i = 0; i < jsonArray.length(); i++) {
//				String menuIconTitle = (String) jsonArray.get(i);
//				menuIconTitleList.add(menuIconTitle);
//			}
//		} catch (JSONException e) { 
//        	e.printStackTrace();
//		}
		
		//menuIconImage読み込み
		String url = prefs.getString("menuIconImageUrl", null);
        try {
            gridMenuImage = HTTP.image(url);
        } catch(MalformedURLException e) {
        	
        } catch (IOException e) {
        	
        }
    }  

    @Override  
    public View getView(int position, View convertView, ViewGroup parent) {  
        ViewHolder holder;  

        if (convertView == null) {  
            convertView = inflater.inflate(layoutId, parent, false);  
            holder = new ViewHolder();  
            holder.textView = (TextView) convertView.findViewById(R.id.textview);  
            holder.imageView = (ImageView) convertView.findViewById(R.id.imageview);
            convertView.setTag(holder);  
        } else {  
            holder = (ViewHolder) convertView.getTag();  
        }
//        MenuIcon menuIcon = getItem(position);
//        holder.textView.setText(menuIcon.getTitle());
        holder.imageView.setImageBitmap(getMenuIconBitmap(position));
        return convertView;
    }

	private Bitmap getMenuIconBitmap(int menuIconNum) {
		int y = (menuIconNum)*MENU_ICON_HEIGHT + (menuIconNum)*50;
		Log.e("menuIcon!", Integer.toString(menuIconNum));
		Bitmap gridMenuIcon = Bitmap.createBitmap(MENU_ICON_WIDTH, MENU_ICON_HEIGHT, Bitmap.Config.ARGB_8888);
        gridMenuIcon = Bitmap.createBitmap(gridMenuImage, 0, y, MENU_ICON_WIDTH, MENU_ICON_HEIGHT);
        createCacheImageFile(gridMenuIcon, Integer.toString(menuIconNum));
		return gridMenuIcon;
	}
	
	public void createCacheImageFile(Bitmap bmp, String fileName) {
		try {
			FileOutputStream out = getContext().openFileOutput(fileName, Context.MODE_PRIVATE);//コロプラアプリのみ編集可能に
			bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}
