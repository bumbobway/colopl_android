package jp.colopl;

// 設定保持クラス
public class ColoplConfig {
	// 暗号化
	public static class crypto {
		// AES暗号に利用するキー（サーバーと共通）
		public static String key = "0lqGTyfyK9I2kv5.YWnSYvcywHLbZbzJ";
	}

	// HTTPタイムアウト
	public static class httpTimeout { // ミリ秒
		// 接続
		public static int connect = 10000; 
		// 読み込み
		public static int read    = 10000;
	}

	// URL
	public static class url {
		public static String base = "http://tomo.colopl.jp/";
		public static String home = "http://tomo.colopl.jp/s/";
		public static String token = "http://tomo.colopl.jp/s/c/colonies/10002,BEhQtv4iz3B2dagG_kguAC/android/token";
		public static String checkIn = "http://tomo.colopl.jp/s/c/colonies/10002,BEhQtv4iz3B2dagG_kguAC/android/checkIn";
	}
}
