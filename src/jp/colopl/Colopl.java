package jp.colopl;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.webkit.WebView;
import android.view.Menu;
import android.view.MenuItem;
import android.app.AlertDialog; // @debug

public class Colopl extends Activity implements LocationListener {
    private Handler handler = null; // @tmp
    private ProgressDialog dialog = null;;
    private LocationManager locationManager = null;
    private static final int MENU_ID_CHECKIN = (Menu.FIRST + 1);
    private static final int MENU_ID_BUILD   = (Menu.FIRST + 2);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        handler = new Handler(); // @tmp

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
                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                Criteria criteria = new Criteria();
                criteria.setAccuracy(Criteria.ACCURACY_FINE);
                String locationProvider = locationManager.getBestProvider(criteria, true);
                if (locationProvider == null) {
                    new AlertDialog.Builder(this)
                        .setTitle("位置登録エラー")
                        .setMessage("位置情報が取得できません。携帯電話の設定画面から位置情報通知機能を有効にして下さい。")
                        .setCancelable(true)
                        .setNeutralButton(android.R.string.cancel,  
                          new DialogInterface.OnClickListener() {  
                            public void onClick(DialogInterface dialog, int whichButton){}  
                    }).show(); 
                } else {
                    dialog = new ProgressDialog(this);
                    dialog.setIndeterminate(true);
                    dialog.setMessage("位置情報取得中");
                    dialog.setButton("中止", new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface dialog, int whichButton) {
                            stopLocationUpdates();
                        }
                    });
                    dialog.show();
                    locationManager.requestLocationUpdates(locationProvider, 0, 0, this);
                }
                return true;

            case MENU_ID_BUILD:
                new AlertDialog.Builder(this)
                    .setTitle("施設を建造")
                    .setMessage("実装中です")
                    .setCancelable(true)
                    .setNeutralButton(android.R.string.cancel,  
                      new DialogInterface.OnClickListener() {  
                        public void onClick(DialogInterface dialog, int whichButton){}  
                }).show(); 
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void stopLocationUpdates() {
        if (locationManager != null) {
            locationManager.removeUpdates(this);
        }
        if (dialog != null) {
            dialog.dismiss();
        }
    }

    public void onLocationChanged(Location location) {
       final String msg = "緯度: " + String.valueOf(location.getLatitude()) + "\n" +
                          "経度: " + String.valueOf(location.getLongitude());

        handler.post(new Runnable() {
            public void run() {
                new AlertDialog.Builder(Colopl.this)
                    .setTitle("位置情報取得成功")
                    .setMessage(msg)
                    .setCancelable(true)
                    .setNeutralButton(android.R.string.cancel,  
                      new DialogInterface.OnClickListener() {  
                        public void onClick(DialogInterface dialog, int whichButton){}
                }).show();
            }
        });
        stopLocationUpdates();
    }

    public void onProviderDisabled(String provider) {}

    public void onProviderEnabled(String provider) {}

    public void onStatusChanged(String provider, int status, Bundle extras) {}

    @Override
    protected void onPause() {
        super.onPause();
        stopLocationUpdates();
    }
}
