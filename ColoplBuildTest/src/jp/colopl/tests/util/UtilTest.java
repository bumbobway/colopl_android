package jp.colopl.tests.util;

import java.nio.ByteBuffer;
import java.util.Arrays;

import jp.colopl.util.Util;
import junit.framework.TestCase;

public class UtilTest extends TestCase {
	
	public void testHexStr2int() {
		assertEquals(0x01, Util.hexStr2int("01"));
		assertEquals(0x0a, Util.hexStr2int("0a"));
		assertEquals(0x12, Util.hexStr2int("12"));
		assertEquals(0xab, Util.hexStr2int("ab"));
		assertEquals(0x1234, Util.hexStr2int("1234"));
		assertEquals(0xabcd, Util.hexStr2int("abcd"));
		assertEquals(0xabcd12, Util.hexStr2int("abcd12"));
		assertEquals(0x12345678, Util.hexStr2int("12345678"));
		assertEquals(0x1234abcd, Util.hexStr2int("1234abcd"));
		testHexStr2intThrowsException("0");
		testHexStr2intThrowsException("1");
		testHexStr2intThrowsException("a");
		testHexStr2intThrowsException("b");
		testHexStr2intThrowsException("q");
		testHexStr2intThrowsException("123");
		testHexStr2intThrowsException("abc");
		testHexStr2intThrowsException("123q");
		testHexStr2intThrowsException("abcq");
		testHexStr2intThrowsException("80000000"); // Unsigned INT_MAX を超える hex 文字列は例外が出る
		testHexStr2intThrowsException("abcd1234");
		testHexStr2intThrowsException("abcdefab");
	}
		
	public void testAsHex() {
		assertEquals("12", Util.asHex(new byte[]{0x12}));
		assertEquals("0A", Util.asHex(new byte[]{0x0a}));
		assertEquals("AB", Util.asHex(new byte[]{(byte)0xab}));
		assertEquals("AB30", Util.asHex(new byte[]{(byte)0xab,0x30}));
		assertEquals("AB03", Util.asHex(new byte[]{(byte)0xab,0x03}));
		assertEquals("01020304", Util.asHex(new byte[]{0x01,0x02,0x03,0x04}));
		assertEquals("0A0B0C0D", Util.asHex(new byte[]{0x0a,0x0b,0x0c,0x0d}));
		assertEquals("ABCD1234", Util.asHex(new byte[]{(byte)0xab,(byte)0xcd,0x12,0x34}));
	}
	
	public void testAsByteArray() {
		assertEquals(0, Util.asByteArray("1").length);
		assertEquals(0, Util.asByteArray("A").length);
		assertTrue(Arrays.equals(new byte[]{0x12}, Util.asByteArray("12")));
		assertTrue(Arrays.equals(new byte[]{0x0a}, Util.asByteArray("0A")));
		assertTrue(Arrays.equals(new byte[]{0x12}, Util.asByteArray("123")));
		assertTrue(Arrays.equals(new byte[]{0x0a}, Util.asByteArray("0AB")));
		assertTrue(Arrays.equals(new byte[]{(byte)0xab}, Util.asByteArray("ab")));
		assertTrue(Arrays.equals(new byte[]{(byte)0xab}, Util.asByteArray("AB")));
		assertTrue(Arrays.equals(new byte[]{(byte)0xab,0x30}, Util.asByteArray("AB30")));
		assertTrue(Arrays.equals(new byte[]{(byte)0xab,0x03}, Util.asByteArray("AB03")));
		assertTrue(Arrays.equals(new byte[]{0x01,0x02,0x03,0x04}, Util.asByteArray("01020304")));
		assertTrue(Arrays.equals(new byte[]{0x0a,0x0b,0x0c,0x0d}, Util.asByteArray("0A0B0C0D")));
		assertTrue(Arrays.equals(new byte[]{(byte)0xab,(byte)0xcd,0x12,0x34}, Util.asByteArray("ABCD1234")));
		testAsByteArrayThrowsException("1Q");
		testAsByteArrayThrowsException("123Q");
	}
	
	public void testGetDump() {
		assertEquals("12", Util.getDump(ByteBuffer.wrap(new byte[]{0x12})));
		assertEquals("0A", Util.getDump(ByteBuffer.wrap(new byte[]{0x0a})));
		assertEquals("AB", Util.getDump(ByteBuffer.wrap(new byte[]{(byte)0xab})));
		assertEquals("AB30", Util.getDump(ByteBuffer.wrap(new byte[]{(byte)0xab,0x30})));
		assertEquals("AB03", Util.getDump(ByteBuffer.wrap(new byte[]{(byte)0xab,0x03})));
		assertEquals("01020304", Util.getDump(ByteBuffer.wrap(new byte[]{0x01,0x02,0x03,0x04})));
		assertEquals("0A0B0C0D", Util.getDump(ByteBuffer.wrap(new byte[]{0x0a,0x0b,0x0c,0x0d})));
		assertEquals("ABCD1234", Util.getDump(ByteBuffer.wrap(new byte[]{(byte)0xab,(byte)0xcd,0x12,0x34})));

		assertEquals("12", Util.getDump(new byte[]{0x12}));
		assertEquals("0A", Util.getDump(new byte[]{0x0a}));
		assertEquals("AB", Util.getDump(new byte[]{(byte)0xab}));
		assertEquals("AB30", Util.getDump(new byte[]{(byte)0xab,0x30}));
		assertEquals("AB03", Util.getDump(new byte[]{(byte)0xab,0x03}));
		assertEquals("01020304", Util.getDump(new byte[]{0x01,0x02,0x03,0x04}));
		assertEquals("0A0B0C0D", Util.getDump(new byte[]{0x0a,0x0b,0x0c,0x0d}));
		assertEquals("ABCD1234", Util.getDump(new byte[]{(byte)0xab,(byte)0xcd,0x12,0x34}));
	}
	
	public void testUbyte2int() {
		assertEquals(0x01, 0x01);
		assertEquals(0x0F, 0x0F);
		assertEquals(0xF0, 0xF0);
		assertEquals(0xFF, 0xFF);
		assertEquals(0xab, 0xab);
	}
	
	private void testHexStr2intThrowsException(String param){
		try {
			Util.hexStr2int(param);
			fail();
		} catch (  NumberFormatException e ){
			// success
		}
	}
	
	private void testAsByteArrayThrowsException(String param){
		try {
			Util.asByteArray(param);
			fail();
		} catch ( NumberFormatException e ) {
			// success
		}
	}
}
