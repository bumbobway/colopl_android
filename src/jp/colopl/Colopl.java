package jp.colopl;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;

public class Colopl extends Activity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        WebView webView = (WebView)findViewById(R.id.webview);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("http://colopl.jp/");
    }
}
