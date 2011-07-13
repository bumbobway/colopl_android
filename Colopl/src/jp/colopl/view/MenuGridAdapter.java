package jp.colopl.view;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.colopl.R;
import jp.colopl.config.Config;
import jp.colopl.util.HTTP;
import jp.colopl.util.ImageUtil;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class MenuGridAdapter extends ArrayAdapter<MenuItem> {
	
    private LayoutInflater inflater;  
    private int layoutId;
    
    //MenuItemのImaegViewの縦横の長さ
	private int MENU_ITEM_IMAGE_WIDTH = 100;
	private int MENU_ITEM_IMAGE_HEIGHT = 80;
	
	public void setMenuImageSize(float devicePixcelRatio) {
		MENU_ITEM_IMAGE_WIDTH *= devicePixcelRatio;
		MENU_ITEM_IMAGE_HEIGHT *=devicePixcelRatio;
		Log.e("メニューサイズ！！", Integer.toString(MENU_ITEM_IMAGE_WIDTH));
		Log.e("メニューサイズ！！", Integer.toString(MENU_ITEM_IMAGE_HEIGHT));
	}
	
	//現在表示しているページのメニュー画像のBitmapを保存
	private Bitmap menuImageBitmap;
	
	public Bitmap getMenuImageBitmap() {
		return this.menuImageBitmap;
	}
	
    //各小アプリのメニューイメージ、メニュータイトル、文字列Listが格納されるMap
    private Map<Integer,Bitmap> cacheMenuImageBitmapMap = new HashMap<Integer,Bitmap>();
	private Map<Integer, String> cacheMenuImageUrlMap = new HashMap<Integer, String>();
    private Map<Integer, List<String>> cacheMenuItemCaptionMap = new HashMap<Integer, List<String>>();
    private Map<Integer, List<String>> cacheMenuItemTargetUrlMap = new HashMap<Integer, List<String>>();
        
    public void putCacheMenuImageUrlMap(int key, String url) {
    	this.cacheMenuImageUrlMap.put(key, url);
    }
    
    public Map<Integer, Bitmap> getCacheMenuImageBitmapMap() {
    	return cacheMenuImageBitmapMap;
    }
    
    public void putCaptionToCacheMenuItemCaptionMap(int key, List<String> value) {
    	this.cacheMenuItemCaptionMap.put(key, value);
    }
    
    public Map<Integer, List<String>> getCacheMenuItemCaptionMap() {
    	return this.cacheMenuItemCaptionMap;
    }
    
    public void putMenuItemTargetUrlToMap(int key, List<String> value) {
    	this.cacheMenuItemTargetUrlMap.put(key, value);
    }
    
    public Map<Integer, List<String>> getCacheMenuItemTargetUrlMap() {
    	return this.cacheMenuItemTargetUrlMap;
    }
    
    private Config config;
    
    public MenuGridAdapter(Context context, int layoutId, Config config) {
    	super(context, layoutId);
    	this.config = config;
    	this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    	this.layoutId = layoutId;
    	
    }
    
    /*
     * メニューアイコンをリストに追加する（handler postしないと落ちる）
     */
    public void addMenuItem(String title, String targetUrl, View view) {
    	view.post(new RunnableAddMenuIcon(title, targetUrl) );
    }
    
	private class RunnableAddMenuIcon implements Runnable{
		private String title;
		private String targetUrl;
		
		public RunnableAddMenuIcon(String title, String targetUrl){
			this.title = title;
			this.targetUrl = targetUrl;
		}

		@Override
		public void run() {
			add(new MenuItem(title, targetUrl));
		}
	}
	
	/*
	 * 小アプリが変更されたときにメニューアイコンをすべて削除する。
	 */
    public void clearMenuItems(View view) {
    	view.post(new Runnable(){
			@Override
			public void run() {
				clear();
			}
    	});
    }
	
    /*
     * サーバー、または、SDカードからイメージを取得し、キャッシュする
     */
	public void getMenuImage(int applicationId) {
		String imageFileName = ImageUtil.createName(System.currentTimeMillis());
		File externalDir = new File(getExternalStoragePathFromApplicationid(applicationId));
		
        //保存する先のディレクトリがない場合は作成する
        if(!externalDir.exists()){
        	externalDir.mkdir();
        }
        
        //保存先ディレクトリ内のファイル名を格納する配列
		String[] fileNameArray = externalDir.list();
		
		//SDカードがない場合、nullなのでサーバーからイメージを取得する
		if (fileNameArray == null) {
			getImageServerAndCachingImaage(applicationId, externalDir, imageFileName);
			return;		
		}
		
		//保存先のディレクトリの中身が空の場合、サーバーからイメージを取得
		if (fileNameArray.length == 0) {
			getImageServerAndCachingImaage(applicationId, externalDir, imageFileName);
			return;
		}
		
		//保存先のディレクトリに1つ以上ファイルがキャッシュされている場合、すべて削除
		if (fileNameArray.length > 1) {
			for(int i = 0; i < fileNameArray.length; i++) {
        		//SDカード内の古いファイルを削除
        		File deleteFile = new File(externalDir, fileNameArray[i]);
        		deleteFile.delete();
			}
		}
		
		//キャッシュファイルが古いか判断し、古い場合はサーバーから再取得＆キャッシュし直し
		if (fileNameArray.length == 1) {
			if (checkWhetherToUseCacheFile(fileNameArray[0])) {
//				Bitmap cachedBitmap = ImageUtil.getBitmapFromExternalStorage(externalDir, fileNameArray[0]);
				
//        		if ( cachedBitmap == null) {
//        			deleteCacheFileAndgetImageServer(applicationId, imageFileName, externalDir, fileNameArray);
//        			return;
//        		}
//        		
//        		//SDカードから取得したイメージをHashMapに保存
//        		if (cacheMenuImageBitmapMap.get(applicationId) == null) {
//        			cacheMenuImageBitmapMap.put(applicationId, cachedBitmap);
//        		}
        		deleteCacheFileAndgetImageServer(applicationId, imageFileName, externalDir, fileNameArray);
        	} else {
        		deleteCacheFileAndgetImageServer(applicationId, imageFileName, externalDir, fileNameArray);
        	}
		}
	}

	/*
	 * SDカード内の期限切れcacheファイルを削除し、サーバーから再度取得→SDカードに再キャッシュする
	 */
	private void deleteCacheFileAndgetImageServer(int applicationId,
		String imageFileName, File externalDir, String[] fileNameArray) {
		File deleteFile = new File(externalDir, fileNameArray[0]);
		deleteFile.delete();
		getImageServerAndCachingImaage(applicationId, externalDir, imageFileName);
	}
	
	/*
	 * サーバーからMenuのイメージを取得し、bitmapをSDカードに保存
	 */
	private void getImageServerAndCachingImaage(int applicationId, File dir, String fileName) {

		//サーバーから現在表示しているapplicationIdを取得
		String imageUrl = cacheMenuImageUrlMap.get(applicationId);
		cacheMenuImageBitmapMap.put(applicationId, getImageFromServer(imageUrl));
		
		if(ImageUtil.isSdCardWriteable()) {
//			ImageUtil.saveImageToExternelStoragy(cacheMenuImageBitmapMap.get(imageUrl), dir, fileName);//SDカードに保存
		}
	}
    
	/*
	 * サーバーからイメージを取得しBitmapを返す
	 */
    private Bitmap getImageFromServer(String url) {
    	Bitmap bmp = null;
       	try {
    		bmp = HTTP.image(url);//サーバーからイメージを取得し、Bitmapを返す
    	 } catch (IOException e) {
            e.getMessage();
    	 }
    	return bmp;
    }
    
    /*
     * 7日以上経過しているかどうかチェック
     * 7日未満ならキャッシュを使用（true）
     * 7日以上だと、キャッシュを使用しない(false）
     */
	private boolean checkWhetherToUseCacheFile(String fileName) {
		
		if (fileName == null) return false;
		
        //String文字列型をDate日付型へ変換  
        Date date = getDateFromString(fileName);//ファイル名からDateを取得
        if(date == null) return false; //ファイル名がdate文字列でない場合はfalseを返す
        
        Date currentDate = new Date();
        
        final long DAY = 24 * 60 * 60 * 1000;
        final long diff = currentDate.getTime() - date.getTime();
        
        return diff/DAY < 7;
	}
	
    //String文字列型をDate日付型へ変換  
    private static Date getDateFromString(String value) {  
        SimpleDateFormat sdf = new SimpleDateFormat(ImageUtil.DATE_PATTERN);  
        try {  
            return sdf.parse(value);  
        } catch (ParseException e) {  
            return null;  
        }  
    }
    
    //SDカードへのパスを取得
	private String getExternalStoragePathFromApplicationid(int applicationId) {
		return Environment.getExternalStorageDirectory().toString() + "/" + getContext().getPackageName() + "/files/menu/" + applicationId + "/";
	}
	    
    @Override  
    public View getView(int position, View convertView, ViewGroup parent) {  
        MenuItemContainer menuIconContainer;
        if (convertView == null) {  
            convertView = inflater.inflate(layoutId, parent, false);  
            menuIconContainer = new MenuItemContainer();  
            menuIconContainer.setImageView((ImageView) convertView.findViewById(R.id.imageview));
            menuIconContainer.setTextView((TextView) convertView.findViewById(R.id.textview));
            convertView.setTag(menuIconContainer);  
        } else {  
        	menuIconContainer = (MenuItemContainer) convertView.getTag();  
        }
        menuIconContainer.getTextView().setText(getItem(position).getTitle());
//        menuIconContainer.getImageView().setImageBitmap(createMenuIconBitmap(position));
        menuIconContainer.getImageView().setImageDrawable(createMenuIconDrawable(position));
        return convertView;
    }
	
	/*
	 * MenuIconがタッチされたとき、拡大する
	 */
	public void scaleupTouchedIcon(int position, View view) {
		MenuItemContainer mi = (MenuItemContainer) view.getTag();
		mi.getImageView().startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.menuicon_scaleup_anim));
	}
    	
	/*
	 * 各小アプリのメニュー画像（大きな1枚絵）から各アイコンを切り出し、Bitmapで返す
	 */
	private Bitmap createMenuIconBitmap(int menuIconNum) {
		
		int bitmapHeight = menuImageBitmap.getHeight();
		int y = (menuIconNum)*MENU_ITEM_IMAGE_HEIGHT;
		
		Bitmap menuIconBitmap = null;
		//小アプリによって、メニューアイコンの数が異なるため
		if (y > bitmapHeight) return menuIconBitmap;
		
		menuIconBitmap = Bitmap.createBitmap(menuImageBitmap, 0, y, MENU_ITEM_IMAGE_WIDTH, MENU_ITEM_IMAGE_HEIGHT);
		
		return menuIconBitmap;
	}
	
	private BitmapDrawable createMenuIconDrawable(int menuIconNum) {
		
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
	
	/*
	 * applicationIdが変更されたときに、menuImageBitmapの中身を変更する
	 */
	public void setMenuImageBitmap(int applicationId, float devicePixcelRatio) {
		menuImageBitmap = null;
		if (cacheMenuImageBitmapMap.get(applicationId) == null) {
			getMenuImage(applicationId);
		}
		
		menuImageBitmap = cacheMenuImageBitmapMap.get(applicationId);
		
	}
	
}
