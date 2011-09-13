package jp.colopl.libs;

import jp.colopl.R;
import jp.colopl.StartActivity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class ShortCutIcon {

	public static final String DEFAULT_ACTIVITY = "StartActivity";
	
	public static void createAppShortCutIcon(Context context){
		String packageName = context.getPackageName();
		String shortcutName = context.getString(R.string.app_name);
		int shortcutIconResourceId = ColoplAppInfo.isFromAuOneMarket(context) ? R.drawable.icon_au : R.drawable.icon;
		Intent mainIntent = createMainIntent(context, packageName, DEFAULT_ACTIVITY);
		createShortCutIcon(context, mainIntent, shortcutName, shortcutIconResourceId);
	}
	
	public static void createShortCutIcon(Context context, Intent shortcutIntent, String shortcutName, int shortcutIconResourceId){
		final Intent intent = new Intent();
		intent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
		// Sets the custom shortcut's title
		intent.putExtra(Intent.EXTRA_SHORTCUT_NAME, shortcutName);
		// Set the custom shortcut icon
		intent.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, Intent.ShortcutIconResource.fromContext(context, shortcutIconResourceId));
		// add the shortcut
		intent.setAction("com.android.launcher.action.INSTALL_SHORTCUT");
		context.sendBroadcast(intent);	
	}

	public static void createShortCutIcon(Context context, String shortcutName, String targetUrl, int shortcutIconResourceId) {
		String packageName = context.getPackageName();
		final Intent shortcutIntent = createShortCutIntent(context, packageName, DEFAULT_ACTIVITY, targetUrl);
		createShortCutIcon(context, shortcutIntent, shortcutName, shortcutIconResourceId);
	}

	private static Intent createShortCutIntent(Context context, String packageName, String activityName, String targetUrl) {
		if( targetUrl == null ){
			return null;
		}
		final Intent shortcutIntent = new Intent(context, StartActivity.class);
		shortcutIntent.setAction(Intent.ACTION_VIEW);
		shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		shortcutIntent.setData(Uri.parse(targetUrl));
		return shortcutIntent;
	}

	private static Intent createMainIntent(Context context, String packageName, String activityName){
		final Intent shortcutIntent = new Intent(context, StartActivity.class);
		shortcutIntent.setAction(Intent.ACTION_MAIN);
		shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
		return shortcutIntent;
	}

	public static int getAppIcon(Context context, int appId) {
		int iconId = context.getResources().getIdentifier("app_icon_"+appId, "drawable", context.getPackageName());
		return iconId == 0 ? context.getApplicationInfo().icon : iconId;
	}

}
