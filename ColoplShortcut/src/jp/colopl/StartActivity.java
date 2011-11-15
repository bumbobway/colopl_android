package jp.colopl;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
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

	private static final String AU_ONE_MARKET_PACKAGE_NAME = "com.kddi.market";

	private static final String SITE_JS_NAME = "shortcutapp";

	private static final String URI = "http://i.pl.colopl.jp/pli/auone/android/shortcut/index.htm";

	private NetworkInfo mNetworkInfo;

	/** Called when the activity is first created. */
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
	}

	@Override
	protected void onResume() {
		super.onResume();
		//以下追加 ***

		setContentView(R.layout.main);

		// ネットワークのオンオフ
		ConnectivityManager cm;
		cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
		mNetworkInfo = cm.getActiveNetworkInfo();
		if (mNetworkInfo == null || mNetworkInfo.isConnected() == false) {
			showDialog(this, getString(R.string.network_error_message_title), getString(R.string.network_error_message_body));

		} else {

			// パッケージマネージャーを使用して、AuOneMarketアプリがインストール済みか調べます。
			PackageManager manager = getPackageManager();
			Intent intent = new Intent().setPackage(StartActivity.AU_ONE_MARKET_PACKAGE_NAME);
			List<ResolveInfo> infos = manager.queryIntentActivities(intent, PackageManager.GET_INTENT_FILTERS);

			// AuOneMarketアプリがインストールされていない場合、AuOneMarketのDLページに飛ばす
			if (infos == null || infos.size() < 1) {

				Toast.makeText(this, getResources().getString(R.string.none_au_one_market_message), Toast.LENGTH_LONG).show();
				Uri uri = Uri.parse("http://win.auone.jp/r/top/sp/top_r0107016557.php");
				Intent market = new Intent(Intent.ACTION_VIEW, uri);
				market.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				startActivity(market);
				this.finish();

			}
			// AuOneMarketアプリがインストールされている場合、中間サイトを表示します。
			else {

				WebView webview = new WebView(this.getApplicationContext());

				LayoutParams params = new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT);
				webview.setLayoutParams(params);

				webview.clearCache(true);

				webview.setBackgroundColor(0x00000000);
				webview.setHorizontalScrollBarEnabled(false);
				webview.setVerticalScrollBarEnabled(false);

				WebSettings settings = webview.getSettings();
				settings.setJavaScriptEnabled(true);

				webview.setWebViewClient(new ShortCutWebViewClient());
				webview.loadUrl(StartActivity.URI);

				ShortCutSiteJs js = new ShortCutSiteJs();
				webview.addJavascriptInterface(js, StartActivity.SITE_JS_NAME);

				LinearLayout layout = (LinearLayout) this.findViewById(R.id.LinearLayout02);
				layout.addView(webview);

			}

		}
		if (mNetworkInfo == null || mNetworkInfo.isConnected() == false) {
			showDialog(this, getString(R.string.network_error_message_title), getString(R.string.network_error_message_body));
		}
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
	}

	private class ShortCutWebViewClient extends WebViewClient {

		private ProgressDialog mProgressDialog;
		private String mBlankHtml = "<!DOCTYPE html><html lang=\"ja\"><head><meta charset=\"utf-8\"></head><body></body></html>";

		public ShortCutWebViewClient() {
			mProgressDialog = new ProgressDialog(StartActivity.this);
			mProgressDialog.setTitle(getString(R.string.webview_client_progress_message_title));
			mProgressDialog.setMessage(getString(R.string.webview_client_progress_message_body));
			mProgressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
			mProgressDialog.setCancelable(false);		//追加 ***
			mProgressDialog.show();						//追加 ***
		}

		@Override
		public void onPageStarted(WebView view, String url,
				Bitmap favicon) {
			super.onPageStarted(view, url, favicon);
			//mProgressDialog.show();					//削除 ***
		}

		@Override
		public void onPageFinished(WebView view, String url) {
			super.onPageFinished(view, url);

			new Thread(new Runnable() {
				public void run() {
					try {
						Thread.sleep(1 * 800);
						closeDialog();
					} catch (InterruptedException e) {
						e.printStackTrace();
						closeDialog();
						showDialog(StartActivity.this, getString(R.string.webview_client_error_message_title), getString(R.string.webview_client_error_message_body));
					}
				}
			}).start();

		}

		@Override
		public void onReceivedError(WebView view, int errorCode,
				String description, String failingUrl) {
			super.onReceivedError(view, errorCode, description, failingUrl);
			view.loadData(mBlankHtml, "text/html", "utf-8");
			showDialog(StartActivity.this, getString(R.string.webview_client_error_message_title), getString(R.string.webview_client_error_message_body));
		}

		private void closeDialog() {
			if (mProgressDialog.isShowing()) {
				mProgressDialog.dismiss();
			}
		}

	}

	/*
	 * Javascript オブジェクト
	 */
	final class ShortCutSiteJs {

		public ShortCutSiteJs() {
		}

		public void exitApp() {
			Toast.makeText(StartActivity.this.getApplicationContext(), getResources().getString(R.string.exit_app), Toast.LENGTH_SHORT).show();
			StartActivity.this.finish();
		}

		public void downloadApp(String uri) {
			try {
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				StartActivity.this.startActivity(intent);
				StartActivity.this.finish();
			} catch (ActivityNotFoundException e) {
				showDialog(StartActivity.this, getString(R.string.webview_client_error_message_title), getString(R.string.webview_client_error_message_body));
			}
		}

	}

	private static void showDialog(final Activity activity, String title, String text) {
		AlertDialog.Builder ad = new AlertDialog.Builder(activity);

		ad.setPositiveButton("OK", new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog, int which) {
				activity.setResult(Activity.RESULT_OK);
				activity.finish();
			}
		});
		ad.setTitle(title).setMessage(text).create().show();
	}


}
