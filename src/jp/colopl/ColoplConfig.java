package jp.colopl;

public class ColoplConfig {
	public static class crypto {
		public static String key = "0lqGTyfyK9I2kv5.YWnSYvcywHLbZbzJ";
	}

	public static class httpTimeout { // ミリ秒
		public static int connect = 10000; 
		public static int read    = 10000;
	}

	public static class url {
		public static String home = "http://colopl.jp/s/top.do?id=1248265&uid=fFiWLqThvUlyiKH0a-9dsb&guid=ON";
		public static String token = "http://tomo.colopl.jp/s/c/colonies/1,yE6-RtiTW-lXz9KpTFkSKC/android/token";
		public static String checkIn = "http://tomo.colopl.jp/s/c/colonies/1,yE6-RtiTW-lXz9KpTFkSKC/android/checkIn";
	}
}
