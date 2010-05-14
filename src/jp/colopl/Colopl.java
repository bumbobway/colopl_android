package jp.colopl;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import android.view.Menu;
import android.view.MenuItem;
import android.app.AlertDialog; // @debug

public class Colopl extends Activity {
    private static final int MENU_ID_CHECKIN = (Menu.FIRST + 1);
    private static final int MENU_ID_BUILD   = (Menu.FIRST + 2);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        WebView webView = (WebView)findViewById(R.id.webview);
        webView.setWebViewClient(new android.webkit.WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("http://colopl.jp/s/top.do?id=1248265&uid=fFiWLqThvUlyiKH0a-9dsb&guid=ON");
    }

    // メニューボタン押下時に実行
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(Menu.NONE, MENU_ID_CHECKIN, Menu.NONE, "位置登録").setIcon(android.R.drawable.ic_menu_myplaces);
        menu.add(Menu.NONE, MENU_ID_BUILD, Menu.NONE, "建設").setIcon(android.R.drawable.ic_menu_mapmode);
        return super.onCreateOptionsMenu(menu); 
    }

    //メニューアイテム押下時に実行
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case MENU_ID_CHECKIN:
                new AlertDialog.Builder(this)
                    .setTitle("Menu Test")
                    .setMessage("Clicked checkin")
                    .setCancelable(true)
                    .setNeutralButton(android.R.string.cancel,  
                      new DialogInterface.OnClickListener() {  
                        public void onClick(DialogInterface dialog, int whichButton){}  
                    }).show(); 
                return true;
            case MENU_ID_BUILD:
               new AlertDialog.Builder(this)
                    .setTitle("Menu Test")
                    .setMessage("Clicked build")
                    .setCancelable(true)
                    .setNeutralButton(android.R.string.cancel,  
                      new DialogInterface.OnClickListener() {  
                        public void onClick(DialogInterface dialog, int whichButton){}  
                    }).show(); 
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
