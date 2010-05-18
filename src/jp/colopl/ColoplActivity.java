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

public class ColoplActivity extends Activity implements LocationListener {
    private ColoplTask task;
    private Handler handler;
    private ProgressDialog progressDialog;
    private static final int MENU_ID_CHECKIN = (Menu.FIRST + 1);
    private static final int MENU_ID_BUILD   = (Menu.FIRST + 2);
    private LocationManager locationManager;

    // デバイス回転時に処理状態を保持するプライベートstaticクラス
    private static class ColoplTask {
        public Boolean isPending = false;
    }

    // 画面の作成時
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        handler = new Handler();

        WebView webView = (WebView)findViewById(R.id.webview);
        webView.setWebViewClient(new android.webkit.WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("http://colopl.jp/s/top.do?id=1248265&uid=fFiWLqThvUlyiKH0a-9dsb&guid=ON");
    }

    // 画面の起動時
    @Override
    public void onStart() {
        super.onStart();
        task = (ColoplTask)getLastNonConfigurationInstance(); 
        if (task == null) {
            task = new ColoplTask();
        } else {
            if (task.isPending) {
                requestLocationUpdates();
            }
        }
    }

    // メニューボタン押下時
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(Menu.NONE, MENU_ID_CHECKIN, Menu.NONE, "位置登録").setIcon(android.R.drawable.ic_menu_myplaces);
        menu.add(Menu.NONE, MENU_ID_BUILD, Menu.NONE, "建設").setIcon(android.R.drawable.ic_menu_mapmode);
        return super.onCreateOptionsMenu(menu); 
    }

    //メニューアイテム押下時
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case MENU_ID_CHECKIN:
                requestLocationUpdates();
                return true;

            case MENU_ID_BUILD:
                new AlertDialog.Builder(this)
                    .setTitle("施設を建造")
                    .setMessage("実装中です")
                    .setCancelable(true)
                    .setNeutralButton(android.R.string.ok,
                      new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int whichButton){}
                }).show(); 
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // デバイス回転時
    @Override
    public Object onRetainNonConfigurationInstance() {
        return task;
    }

    // 現在位置の取得
    private void requestLocationUpdates() {
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        Criteria criteria = new Criteria();
        criteria.setAccuracy(Criteria.ACCURACY_COARSE);
        String locationProvider = locationManager.getBestProvider(criteria, true);
        if (locationProvider == null) {
            new AlertDialog.Builder(this)
                .setTitle("位置登録エラー")
                .setMessage("位置情報が取得できません。携帯電話の設定画面から位置情報通知機能を有効にして下さい。")
                .setCancelable(true)
                .setNeutralButton(android.R.string.ok,
                  new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton){}
            }).show();
        } else {
            progressDialog = new ProgressDialog(this);
            progressDialog.setIndeterminate(true);
            progressDialog.setMessage("位置情報取得中");
            progressDialog.setButton("中止", new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface dialog, int whichButton) {
                    removeLocationUpdates();
                }
            });
            task.isPending = true;
            progressDialog.show();
            locationManager.requestLocationUpdates(locationProvider, 10000, 0, this);
        }
    }

    // 現在位置が取得できた場合
    public void onLocationChanged(Location location) {
        final String msg = "緯度: " + String.valueOf(location.getLatitude()) + "\n" +
                           "経度: " + String.valueOf(location.getLongitude());

        handler.post(new Runnable() {
            public void run() {
                new AlertDialog.Builder(ColoplActivity.this)
                    .setTitle("位置情報取得成功")
                    .setMessage(msg)
                    .setCancelable(true)
                    .setNeutralButton(android.R.string.ok,
                      new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int whichButton){}
                }).show();
            }
        });
        removeLocationUpdates();
    }

    // LocationListenerの実装に必要なメソッド
    public void onProviderDisabled(String provider) {}
    public void onProviderEnabled(String provider) {}
    public void onStatusChanged(String provider, int status, Bundle extras) {}

    // Location listeningを中止
    private void removeLocationUpdates() {
        if (locationManager != null) {
            locationManager.removeUpdates(this);
        }
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
        task.isPending = false;
    }
}
