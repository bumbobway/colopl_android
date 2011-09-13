package jp.colopl.libs;

import android.content.Context;
import jp.colopl.R;

public class ColoplAppInfo {

	// アプリアイコンが icon_au かどうかで au one market からインストールしたアプリか判定する
	public static boolean isFromAuOneMarket(Context context) {
		return context.getApplicationInfo().icon == R.drawable.icon_au;
	}

}
