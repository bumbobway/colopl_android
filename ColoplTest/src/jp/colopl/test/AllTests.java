package jp.colopl.test;

import junit.framework.Test;
import junit.framework.TestSuite;
import android.test.suitebuilder.TestSuiteBuilder;

/*
全てのテストを実行するクラス

■ HTTP経由のテストを実行する方法
(1) cp ../../../../assets/TestController.java ~/Documents/workspace/colopl/colopl/web/src/main/java/jp/colopl/smartphone/web/
(2) cp ../../../../assets/*.jsp ~/Documents/workspace/colopl/colopl/web/src/main/webapp/WEB-INF/jsps/smartphone/api/
(3) jp.colopl.colopl.webモジュールのRefresh
(4) AllTests.runHttpTestsの値をtrueに変更

■ Cleaning up
rm -f ~/Documents/workspace/colopl/colopl/web/src/main/java/jp/colopl/smartphone/web//TestController.java
rm -f ~/Documents/workspace/colopl/colopl/web/src/main/webapp/WEB-INF/jsps/smartphone/api/http.jsp
rm -f ~/Documents/workspace/colopl/colopl/web/src/main/webapp/WEB-INF/jsps/smartphone/api/token.jsp

*/

public class AllTests extends TestSuite {
	final public static Boolean runHttpTests = false;

    public static Test suite() {
        return new TestSuiteBuilder(AllTests.class).includeAllPackagesUnderHere().build();
    }
}
