package jp.colopl.view;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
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
        
        File externalFile = new File(externalDir.getPath(), imageFileName);
        File internalFile = new File(internalDir.getPath(), imageFileName);
        
        if(externalDir.exists()) {
        	String[] fileName = externalDir.list();
        	isCache = false;
        	Log.e("SDカード内にディレクトリはあったぜ", externalDir.getPath());
        	for(int i = 0; i < fileName.length; i++) {
        		Log.e("SDカード内のファイル名", fileName[i]);
        		//サーバーからイメージを取得し、キャッシュしておく
        		if (fileName[i] == null) {
        			getImageServerAndCachingImaage(prefs, externalDir, externalFile);
        			return;
        		} else {
        			//キャッシュファイルを作り直すかどうかチェック
        			if (checkWhetherToCreateCacheFile(fileName[i])) {
        	        	gridMenuImageBitmap = ImageUtil.getBitmapFromExternalStorage(externalDir, fileName[i]);
        	        	Log.e("Cache使ってるぜ||||||", "SDカードから取得");
        			} else {
        				//SDカード内のファイルを削除する処理を追加！！
        				//
        				File deleteFile = new File(externalDir, fileName[i]);
        				deleteFile.delete();
        				Log.e("古いCacheファイルを削除するぜ！！||||||", "削除");
        				//サーバーから画像を取得し再度キャッシュ！！
        				getImageServerAndCachingImaage(prefs, externalDir, externalFile);
        				Log.e("Cacheしなおすぜ！！||||||", "サーバーから再取得");
        			}
        		}
        	}
        }
    }

	private void getImageServerAndCachingImaage(SharedPreferences prefs,
			File externalDir, File externalFile) {
		String url = prefs.getString("menuIconImageUrl", null);
		gridMenuImageBitmap = getImageFromServer(url);
		ImageUtil.saveImageToExternelStoragy(gridMenuImageBitmap, externalDir, externalFile);//SDカードに保存
	}
    
    public Bitmap getImageFromServer(String url) {
    	Bitmap bmp = null;
       	try {
    		bmp = HTTP.image(url);//サーバーからイメージを取得し、Bitmapを返す
    		Log.e("サーバーからイメージ取得したぜ！！！！", "getImgeFromServer(Sring url)メソッド");        	
    	 } catch (IOException e) {
            e.getMessage();
    	 }
    	 
    	return bmp;
    }
    
    /*
     * 7日以上経過している場合作成しなおす
     */
	private boolean checkWhetherToCreateCacheFile(String fileName) {
        //String文字列型をDate日付型へ変換  
        Date date = getDateFromString(fileName);//ファイル名からDateを取得        
        Date currentDate = new Date();
        
        final long DAY = 24 * 60 * 60 * 1000;
        final long diff = currentDate.getTime() - date.getTime();
        
        Boolean b = diff/DAY > 7;
        Log.e("比較した結果ーーーー", Boolean.toString(b));
		return b;
	}
		
	private static final String DATE_PATTERN = "yyyy-MM-dd_kk.mm.ss"; 
	
    //timestampでファイル名作成
    public static String getTimeStamp(long dateTaken) {  
        return DateFormat.format(DATE_PATTERN, dateTaken).toString();  
    }
       
    //String文字列型をDate日付型へ変換  
    private static Date getDateFromString(String value) {  
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);  
        try {  
            return sdf.parse(value);  
        } catch (ParseException e) {  
            return null;  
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
        holder.textView.setText(getItem(position).getTitle());
        holder.imageView.setImageBitmap(createMenuIconBitmap(position));
        return convertView;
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
