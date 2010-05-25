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
		public static String home = "http://colopl.jp/s/top.do?id=1248265&uid=fFiWLqThvUlyiKH0a-9dsb&guid=ON";
		public static String token = "http://tomo.colopl.jp/s/c/colonies/1,yE6-RtiTW-lXz9KpTFkSKC/android/token";
		public static String checkIn = "http://tomo.colopl.jp/s/c/colonies/1,yE6-RtiTW-lXz9KpTFkSKC/android/checkIn";
	}
}
