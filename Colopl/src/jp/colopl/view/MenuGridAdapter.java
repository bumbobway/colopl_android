package jp.colopl.view;

import java.io.File;
import java.io.IOException;

import java.util.Date;
import java.util.List;

import jp.colopl.R;
import jp.colopl.util.HTTP;
import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.text.format.DateFormat;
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
    private Bitmap gridMenuImageBitmap;
    
    //MenuIconの縦横の長さ
	private final int MENU_ICON_WIDTH = 100;
	private final int MENU_ICON_HEIGHT = 80;
	
	//各小アプリのメニューアイコンタイトルが入った配列
//	private List<String> menuIconTitleList;
	
	private Boolean isCache = false;
	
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
		
		        
		String imageFileName = getTimeStamp(System.currentTimeMillis());
		
		File externalDir = new File(getExternalStoragePathFromApplicationid(1));
        File internalDir = new File(getInternalStoragePathFromApplicationid(1));
                
        if(externalDir.exists()) {
        	String[] fileName = externalDir.list();
        	isCache = false;
        	for(int i = 0; i < fileName.length; i++) {
        		Log.e("SDカード内のファイル名ーーーー", fileName[i] + "   " + "20110630");
        		if( checkCacheFileImageExists(fileName, i))  {
        			isCache = true;
        			imageFileName = fileName[i];
        			Log.e("ファイルがあったぜー！", Boolean.toString(isCache) + "  " + fileName[i]);
        		}
        	}
        }
        
        File externalFile = new File(externalDir.getPath(), imageFileName);
        File internalFile = new File(internalDir.getPath(), imageFileName);
        
        //SDカードにキャッシュがある場合キャッシュを使用し、ない場合はサーバーから取ってくる
        if (isCache) {
        	gridMenuImageBitmap = ImageUtil.getBitmapFromExternalStorage(externalFile);
        	Log.e("Cache使ってるぜ||||||", Boolean.toString(isCache));
        } else {
        	String url = prefs.getString("menuIconImageUrl", null);
        	try {
        		gridMenuImageBitmap = HTTP.image(url);//サーバーからイメージを取得し、Bitmapを返す
            	ImageUtil.saveImageToExternelStoragy(gridMenuImageBitmap, externalDir, externalFile);//SDカードに保存
        	 } catch (IOException e) {
                e.getMessage();
        	 }
        }
//        		gridMenuImageBitmap = ImageUtil.getBitmapFromExternalStorage(externalFile);
//        		Log.e("大きな画像をSDカード内から","取得中！！！！！");
//        		gridMenuImageBitmap = ImageUtil.getBitmapFromInternalStorage(getContext(), internalFile);
//        		Log.e("大きな画像をInternal内から","取得中！！！！！");
//        	} else {
//        		gridMenuImageBitmap = HTTP.image(url);//サーバーからイメージを取得し、Bitmapを返す
//        		Log.e("大きな画像をサーバーから取得","Storageに保存！！！");
//        		ImageUtil.saveImageToExternelStoragy(gridMenuImageBitmap, externalDir, externalFile);//SDカードに保存
//        		ImageUtil.saveImageToInternalStoragy(getContext(), gridMenuImageBitmap, internalDir, internalFile);
//        	}
        
    }

	private boolean checkCacheFileImageExists(String[] fileName, int i) {
		
//		Date  date = DateFormat.getDateInstance().parse(fileName[i]);
//		Date currentDate = DateFormat.getDateInstance().parse(getTimeStamp(System.currentTimeMillis()));
//		if (fileName[i])
		return fileName[i].equals("2011-06-30_18.21.10");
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
        holder.textView.setText(getItem(position).getTitle());
        holder.imageView.setImageBitmap(createMenuIconBitmap(position));
        return convertView;
    }
	
    //timestampでファイル名作成
    public static String getTimeStamp(long dateTaken) {  
        return DateFormat.format("yyyy-MM-dd_kk.mm.ss", dateTaken).toString();  
    }
    
    //SDカードへのパスを取得
	private String getExternalStoragePathFromApplicationid(int applicationId) {
		return Environment.getExternalStorageDirectory().toString() + "/" + getContext().getPackageName() + "/files/menu/" + applicationId + "/";
	}
	
	//Internalメモリへのパスを取得
	private String getInternalStoragePathFromApplicationid(int applicationId) {
		return getContext().getFilesDir().getAbsolutePath() +  "/menu/" + applicationId + "/";
	}
	
	/*
	 * 各小アプリのメニュー画像（大きな1枚絵）から各アイコンを切り出し、Bitmapで返す
	 */
	private Bitmap createMenuIconBitmap(int menuIconNum) {
		Bitmap menuIconBitmap = null;
		int y = (menuIconNum)*MENU_ICON_HEIGHT + (menuIconNum)*50;
		menuIconBitmap = Bitmap.createBitmap(MENU_ICON_WIDTH, MENU_ICON_HEIGHT, Bitmap.Config.ARGB_8888);
		menuIconBitmap = Bitmap.createBitmap(gridMenuImageBitmap, 0, y, MENU_ICON_WIDTH, MENU_ICON_HEIGHT);
		return menuIconBitmap;
	}
}
