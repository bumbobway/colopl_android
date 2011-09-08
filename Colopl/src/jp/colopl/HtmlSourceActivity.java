package jp.colopl;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import jp.colopl.config.Config;
import jp.colopl.util.Crypto;
import jp.colopl.util.HTTP;
import jp.colopl.util.ImageUtil;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

public class HtmlSourceActivity extends ColoplActivity implements Runnable {

	private static final String EXTERNAL_STORAGE_PATH = Environment.getExternalStorageDirectory() + "/jp.colopl";
	
	//source.html用のパス
	private static final String SOURCE_PATH = EXTERNAL_STORAGE_PATH + "/source";
	private static final String SOURCE_FILE_NAME = "source.html";

	private File sourceFile;

	//送信先のメールアドレス
	private String emailAddress = "itabashi@colopl.co.jp";
	
	private TextView sourceView;
	
	private String url;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.html_source);
		sourceView = (TextView)findViewById(R.id.source_view);
		showProgressDialog("ソースコード取得中...");
		new Thread(this).start();
	}
	
	@Override
	public void run() {
		url = getIntent().getExtras().getString("url");
		
		List<String> cookies = new ArrayList<String>();
		cookies.add(getConfig().getAndroidTokenCookieName() + "=" + getConfig().generateToken());
		cookies.add(getConfig().getSession().getName() + "=" + getConfig().getSession().getSid());
		cookies.add(getConfig().getAppVersionCookieName() + "=" + getConfig().getVersionCode());
		cookies.add(getConfig().getAppTypeCookieName() + "=" + getConfig().getAppTypeCookieValue());
		if (Config.debuggable) {
			long currentTime = System.currentTimeMillis();
			try {
				String value = Crypto.encryptMD5("lhmovdkjedd," + String.valueOf(currentTime));
				cookies.add("_dyhsiuj" + "=" + value);
			} catch (Exception e) {
				e.printStackTrace();
			}
			cookies.add("_yomr" + "=" + String.valueOf(currentTime));
		}

		//HTTP通信
		final String source = HTTP.get(url, cookies);

		dismissProgressDialog();
		
		/*ページソースをSDカードに保存*/
		saveStringToExternelStorage(source);

		/*zip圧縮*/
		//HtmlSourceActivity.compressStringToZip(new File(zipDirectoryPath), zipFileName, source);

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
 			
			File zipFile = new File(dir, zipFileName);
		    zos = new ZipOutputStream(new FileOutputStream(zipFile));
		    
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
	public boolean saveStringToExternelStorage(String source) { 
		File dir = new File(SOURCE_PATH);
		//ディレクトリがない場合は作成する。
		if (!dir.exists()) {
			dir.mkdirs();
		}
		
		sourceFile = new File(dir, SOURCE_FILE_NAME);
				
		try {
			BufferedWriter bw = new BufferedWriter(new OutputStreamWriter( new FileOutputStream(sourceFile), "UTF-8"));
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
			String[] mailto = new String[]{emailAddress};
			intent.putExtra(Intent.EXTRA_EMAIL, mailto);
			intent.putExtra(Intent.EXTRA_SUBJECT, ImageUtil.createName(System.currentTimeMillis())); 
			intent.putExtra(Intent.EXTRA_TEXT, url);
			intent.putExtra(Intent.EXTRA_STREAM, Uri.parse("file://" + sourceFile.getAbsolutePath()));
//			intent.putExtra(Intent.EXTRA_STREAM, Uri.parse("file://" + zipFile.getAbsolutePath()));
			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK); 
			startActivity(intent);
			return true;
		}
		return super.onOptionsItemSelected(item);
	}
}

