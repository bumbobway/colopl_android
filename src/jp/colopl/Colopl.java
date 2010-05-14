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
        webView.setWebViewClient(new android.webkit.WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("http://colopl.jp/s/top.do?id=1248265&uid=fFiWLqThvUlyiKH0a-9dsb&guid=ON");
    }
}
