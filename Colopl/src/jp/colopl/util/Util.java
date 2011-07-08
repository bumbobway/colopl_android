package jp.colopl.util;

import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Util {

	/**
	 * バイト配列を16進数の文字列に変換する。
	 * 
	 * @param bytes バイト配列
	 * @return 16進数の文字列
	 */
	public static String asHex(byte bytes[]) {
		// バイト配列の２倍の長さの文字列バッファを生成。
		StringBuffer strbuf = new StringBuffer(bytes.length * 2);

		// バイト配列の要素数分、処理を繰り返す。
		for (int index = 0; index < bytes.length; index++) {

			int bt = ubyte2int(bytes[index]);

			// バイト値が0x10以下か判定。
			if (bt < 0x10) {
				// 0x10以下の場合、文字列バッファに0を追加。
				strbuf.append("0");
			}

			// バイト値を16進数の文字列に変換して、文字列バッファに追加。
			strbuf.append(Integer.toHexString(bt));
		}

		/// 16進数の文字列を返す。
		return strbuf.toString().toUpperCase();
	}

	/**
	 * 16進数の文字列をバイト配列に変換する。バイト列の16進ダンプをバイト列に戻す用途のため、String の長さが奇数の場合は最後の１バイトは byte に格納されない。
	 * 
	 * @param hex 16進数の文字列
	 * @return バイト配列
	 */
	public static byte[] asByteArray(String hex) {
		// 文字列長の1/2の長さのバイト配列を生成。
		byte[] bytes = new byte[hex.length() / 2];

		// バイト配列の要素数分、処理を繰り返す。
		for (int index = 0; index < bytes.length; index++) {
			// 16進数文字列をバイトに変換して配列に格納。
			bytes[index] =
				(byte) Integer.parseInt(
					hex.substring(index * 2, (index + 1) * 2),
					16);
		}

		// バイト配列を返す。
		return bytes;
	}

	/**
	 * 16進数を表す文字列を受け取り該当のバイト配列を返す。
	 * @param str	16進数を表す文字列
	 * @return	バイト配列
	 */
  	public static final int hexStr2int(String str) {
		//チェック
		if (str.length() < 2) {
			throw new NumberFormatException("Number of digits is less than 2.");
		}
		if (str.length() % 2 == 1) {
			throw new NumberFormatException("Odd number of hex digits");
		}
		Integer m_ans = Integer.parseInt(str,16);
		return m_ans.intValue();
	}

	/**
	 * 16進ダンプ<BR>
	 * 文字列を１６進表現文字列に変換したものを返却する。
	 * @param byteBuff
	 * @return	16進文字列
	 */
  	public static String getDump(ByteBuffer byteBuff) {
  		byte tmpByte ;
  		int tmpInt;
  		StringBuffer tmpStr = null;
  		StringBuffer result = new StringBuffer();
  		int i;
  		
  		byteBuff.position(0);
  		//	   文字列の頭から最後までループする
  		while (byteBuff.hasRemaining()) {
  			tmpByte = byteBuff.get();
  			tmpInt = ubyte2int(tmpByte);
  			// 文字列から指定位置の文字を取り出す。
  			// 文字をInteger.toHexStringを使い、16進数の文字列に変換したものを表示
  			tmpStr = new StringBuffer(Integer.toHexString(tmpInt));
  			//ゼロ埋め固定長で一旦作成
  			if (tmpStr.length() <= 1) {
  				tmpStr.insert(0,"0");
			}
  			result.append(tmpStr);
		}
  		return result.toString().toUpperCase();
	}

  	public static String getDump(byte[] I_Bytes) {
  		return getDump(ByteBuffer.wrap(I_Bytes));
	}

  	public static int ubyte2int(byte bt){
  		return bt & 0xff;
  	}
  	
	/**
	 * 日付 + 時間　形式でのSimpleDateFormatを返す。
	 * 
	 * @param ctx the application context
	 * @return the {@link java.text.DateFormat} object
	 */
	public static final String getDateTimeFormat(Date date, String format){
		SimpleDateFormat sdf = new SimpleDateFormat(format);
		return sdf.format(date);
	}

	
}
