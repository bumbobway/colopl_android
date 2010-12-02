package jp.colopl;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup.LayoutParams;
import android.view.Window;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.List;

public class StartActivity extends Activity {

	final class ShortCutSiteJs {

		public void downloadApp(final String uri) {
			StartActivity.this.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
			StartActivity.this.finish();
		}

		public void exitApp() {
			Toast.makeText(StartActivity.this.getApplicationContext(), StartActivity.this.getResources().getString(R.string.exit_app), Toast.LENGTH_SHORT).show();
			StartActivity.this.finish();
		}

	}

	private static final String AU_ONE_MARKET_PACKAGE_NAME = "com.kddi.market";

	private static final String SITE_JS_NAME = "shortcutapp";

	private static final String URI = "http://i.pl.colopl.jp/pli/auone/android/shortcut/index.htm";

	@Override
	public void onCreate(final Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		this.requestWindowFeature(Window.FEATURE_NO_TITLE);
		this.setContentView(R.layout.main);
		final PackageManager manager = this.getPackageManager();
		final Intent intent = new Intent().setPackage(StartActivity.AU_ONE_MARKET_PACKAGE_NAME);
		final List<ResolveInfo> infos = manager.queryIntentActivities(intent, PackageManager.GET_INTENT_FILTERS);
		if ((infos == null) || (infos.size() < 1)) {
			Toast.makeText(this, this.getResources().getString(R.string.none_au_one_market_message), Toast.LENGTH_LONG).show();
			final Uri uri = Uri.parse("market://details?id=" + StartActivity.AU_ONE_MARKET_PACKAGE_NAME);
			final Intent market = new Intent(Intent.ACTION_VIEW, uri);
			this.startActivityForResult(market, 0);
			this.finish();
		} else {
			final WebView webview = new WebView(this.getApplicationContext());
			final LayoutParams params = new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT);
			webview.setLayoutParams(params);
			webview.setBackgroundColor(0x00FFFFFF);
			webview.setHorizontalScrollBarEnabled(false);
			webview.setVerticalScrollBarEnabled(false);
			webview.setWebViewClient(new WebViewClient());
			final WebSettings settings = webview.getSettings();
			settings.setJavaScriptEnabled(true);
			final ShortCutSiteJs js = new ShortCutSiteJs();
			webview.addJavascriptInterface(js, StartActivity.SITE_JS_NAME);
			webview.loadUrl(StartActivity.URI);
			final LinearLayout layout = (LinearLayout) this.findViewById(R.id.LinearLayout02);
			layout.addView(webview);
		}
	}

}
