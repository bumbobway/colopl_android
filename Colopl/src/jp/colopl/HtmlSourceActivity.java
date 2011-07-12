package jp.colopl;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import jp.colopl.util.Crypto;
import jp.colopl.util.ImageUtil;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

public class HtmlSourceActivity extends ColoplActivity implements Runnable {

	private TextView sourceView;
	
	private String externalStoragePath = Environment.getExternalStorageDirectory() + "/jp.colopl/";
	//zip用のパス
	private String zipDirectoryPath = externalStoragePath + "/zip/";
	private String zipFileName = ImageUtil.createName(System.currentTimeMillis()) + ".zip";
	//source.html用のパス
	private String sourcePath = externalStoragePath + "/source/";
	private String sourceFileName = "source.html";
	
	private File sourceFile = new File(sourcePath + sourceFileName);
	
	//送信先のメールアドレス
	private String emailAddress = "itabashi@colopl.co.jp";
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.html_source);
		sourceView = (TextView)findViewById(R.id.source_view);
		showProgressDialog("ソースコード取得中...");
		new Thread(this).start();
	}

	private String source;
	private String url;
	
	@Override
	public void run() {
		url = getIntent().getExtras().getString("url");
		long currentTime = System.currentTimeMillis();
		String value = "";
		try {
			value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
		} catch (Exception e) {
			e.printStackTrace();
		}
		String cookie = getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken() + "; "
				+ getConfig().getSession().getName() + "=" + getConfig().getSession().getSid() + "; "
				+ "_dyhsiuj=" + value + "; "
				+ "_yomr" + String.valueOf(currentTime);
		
		//HTTP通信
		try {
			URLConnection http = new URL(url).openConnection();
			http.setRequestProperty("User-Agent", "Android");
			((HttpURLConnection)http).setRequestMethod("GET");
			http.setUseCaches(false);
			if (cookie != null) {
				http.setRequestProperty("Cookie", cookie);
			}
			http.connect();
	        InputStreamReader streamReader = new InputStreamReader(http.getInputStream(), "UTF-8");
	        BufferedReader bufferReader = new BufferedReader(streamReader);
	        StringBuilder builder = new StringBuilder();
	        int i = 1;
            for (String line = null; (line = bufferReader.readLine()) != null;) {
            	builder.append(i + ": ").append(line).append("\n");
            	i ++;
            }
            source = builder.toString();
	        ((HttpURLConnection)http).disconnect();
            dismissProgressDialog();
		} catch (Exception e)	{
			e.printStackTrace();
		}
		
		/*ページソースをSDカードに保存*/
		HtmlSourceActivity.saveStringToExternelStoragy(new File(sourcePath), sourceFileName, source);
		
		/*zip圧縮*/
//		HtmlSourceActivity.compressStringToZip(new File(zipDirectoryPath), zipFileName, source);
		
		handler.post(new Runnable() {
			@Override
			public void run() {
				sourceView.setText(source);
				dismissProgressDialog();
			}
		});
	}

	/*
	 * zipに圧縮する
	 */
	public static void compressStringToZip(File dir, String zipFileName, String source) {
		// 入力ストリーム
		InputStream is = null;
		 
		// ZIP形式の出力ストリーム
		ZipOutputStream zos = null;
		
		//Stringをbyte配列に変換
		byte[] buf = source.getBytes();
		
		// ZipOutputStreamオブジェクトの作成
		try {
			if (!dir.exists()) {
				dir.mkdir();
			}
			
			String[] files = dir.list();
			//古いファイルは削除。削除しないと前のファイルの最下行から書きだされるため
			if (files.length != 0) {
				for (int i = 0; i < files.length; i++) {
					File deleteFile = new File(dir, files[i]);
					deleteFile.delete();
				}
			}
			
			File zipFile = new File(dir, zipFileName);
		    zos = new ZipOutputStream(new FileOutputStream(zipFile));
		} catch (FileNotFoundException e2) {
		    e2.printStackTrace();
		}
		
		try {
			// 入力ストリームのオブジェクトを作成
			is = new FileInputStream(zipFileName);
		 
			// ZIPエントリを作成。名前は入力ファイルのファイル名
			ZipEntry ze = new ZipEntry(zipFileName);
		 
			// 作成したZIPエントリを登録
			zos.putNextEntry(ze);
		 
			// 入力ストリームからZIP形式の出力ストリームへ書き出す
			int len=0;
			while ((len = is.read(buf)) != -1) {
				zos.write(buf, 0, len);
			}
				
			// 入力ストリームを閉じる
			is.close();
				
			// エントリをクローズする
			zos.closeEntry();
			
			// 出力ストリームを閉じる
			zos.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	       
	/*
	* ページのソースのHTMLをSDカードに保存する
	*/
	public static Boolean saveStringToExternelStoragy(File dir, String fileName, String source) { 
		File file = new File(dir, fileName);
		//ディレクトリがない場合は作成する。
		if (!dir.exists()) {
			dir.mkdirs();
		}
		
		String[] files = dir.list();
		//古いファイルは削除。削除しないと前のファイルの最下行から書きだされるため
		if (files.length != 0) {
			for (int i = 0; i < files.length; i++) {
				File deleteFile = new File(dir, files[i]);
				deleteFile.delete();
			}
		}
		
		try {
			BufferedWriter bw = new BufferedWriter(new OutputStreamWriter( new FileOutputStream(file, true), "UTF-8"));
			bw.write(source);
	        bw.close();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	private static final int MENU_ID_TOMAIL = (Menu.FIRST + 1);
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		menu.add(Menu.NONE, MENU_ID_TOMAIL, Menu.NONE, "メールで送る").setIcon(R.drawable.locationsetting);
		return super.onCreateOptionsMenu(menu);
	}
	
	// メニューアイテム押下時に実行
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
		case MENU_ID_TOMAIL:
			//メーラーを起動
			Intent intent=new Intent();
			intent.setAction(Intent.ACTION_SEND);
			intent.setType("message/rfc822");
			String [] mailto = {emailAddress};
			intent.putExtra(Intent.EXTRA_EMAIL, mailto);
			intent.putExtra(Intent.EXTRA_SUBJECT, ImageUtil.createName(System.currentTimeMillis())); 
			intent.putExtra(Intent.EXTRA_TEXT, url);
			intent.putExtra(Intent.EXTRA_STREAM, Uri.parse("file://" + sourceFile.getAbsolutePath()));
//			zipファイルは送信できないようです。
//			intent.putExtra(Intent.EXTRA_STREAM, Uri.parse("file://" + zipFile.getAbsolutePath()));
			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK); 
			startActivity(intent);
			return true;
		}
		return super.onOptionsItemSelected(item);
	}
}
