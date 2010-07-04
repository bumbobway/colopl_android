package jp.colopl;

public class HexString {

	/**
	 * 引数のバイト列を16進数の文字列に変換
	 * 
	 * @param byte 変換したいバイト列
	 * @return 変換された16進数の文字列
	 */
	public static String valueOf(byte[] b) throws Exception {
		String result = "";
		for (int i=0; i<b.length; i++) {
			result += Integer.toString((b[i] & 0xff) + 0x100, 16).substring(1);
		}
		return result;
	}

	/**
	 * 引数の16進数の文字列をバイト列に変換
	 * 
	 * @param text 変換したい16進数の文字列
	 * @return 変換されたバイト列
	 */
	public static byte[] toByteArray(String s) {
		int len = s.length();
		byte[] data = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			data[i/2] = (byte)((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i+1), 16));
		}
		return data;
	}
}
