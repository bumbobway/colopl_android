package jp.colopl.tests.util;

import java.util.ArrayList;

import android.location.Location;
import jp.colopl.util.LocationUtil;
import junit.framework.TestCase;

public class LocationUtilTest extends TestCase {

	Location nullLoc = null;
	Location noAccLoc = new Location("dummy");
	Location bigAccLoc = new Location("dummy"){{
		setAccuracy(LocationUtil.THRESHOLD_ACCURACY_TO_STOP + 0.1f);
	}};
	Location enoughAccLoc = new Location("dummy"){{
		setAccuracy(LocationUtil.THRESHOLD_ACCURACY_TO_STOP);
	}};
	Location smallAccLoc = new Location("dummy"){{
		setAccuracy(LocationUtil.THRESHOLD_ACCURACY_TO_STOP - 0.1f);
	}};

	public void testHasEnoughAccuracy(){
		assertFalse(LocationUtil.hasEnoughAccuracy(nullLoc));
		assertFalse(LocationUtil.hasEnoughAccuracy(noAccLoc));
		assertFalse(LocationUtil.hasEnoughAccuracy(bigAccLoc));
		assertTrue(LocationUtil.hasEnoughAccuracy(enoughAccLoc));
		assertTrue(LocationUtil.hasEnoughAccuracy(smallAccLoc));
	}

	public void testGetMostAccurateLocation(){
		assertEquals( bigAccLoc, LocationUtil.getMostAccurateLocation(new ArrayList<Location>(){{add(bigAccLoc); add(noAccLoc); }} ));
		assertEquals( bigAccLoc, LocationUtil.getMostAccurateLocation(new ArrayList<Location>(){{add(noAccLoc); add(bigAccLoc); }} ));
		assertEquals( smallAccLoc, LocationUtil.getMostAccurateLocation(new ArrayList<Location>(){{add(noAccLoc); add(smallAccLoc); }} ));
		assertEquals( enoughAccLoc, LocationUtil.getMostAccurateLocation(new ArrayList<Location>(){{add(enoughAccLoc); add(noAccLoc); }} ));
		assertEquals( smallAccLoc, LocationUtil.getMostAccurateLocation(new ArrayList<Location>(){{add(bigAccLoc); add(enoughAccLoc); add(smallAccLoc); }} ));
	}
}
