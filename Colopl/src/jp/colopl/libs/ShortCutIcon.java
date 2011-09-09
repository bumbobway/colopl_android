package jp.colopl.libs;

import jp.colopl.R;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

public class ShortCutIcon {

	public static final String DEFAULT_ACTIVITY = ".StartActivity";
	
	public static void createAppShortCutIcon(Context context){
		String packageName = context.getPackageName();
		String shortcutName = context.getString(R.string.app_name);
		int shortcutIconResourceId = ColoplAppInfo.isFromAuOneMarket(context) ? R.drawable.icon_au : R.drawable.icon;
		createShortCutIcon(context, packageName, DEFAULT_ACTIVITY, shortcutName, shortcutIconResourceId);
	}
	
	public static void createShortCutIcon(Context context, String packageName, String activityName, String shortcutName, int shortcutIconResourceId){
		// build the shortcut's intents
		final Intent shortcutIntent = new Intent("android.intent.action.MAIN");
		shortcutIntent.setComponent(new ComponentName(packageName, activityName));
		shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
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


}
