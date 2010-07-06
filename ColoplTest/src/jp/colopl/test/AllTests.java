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
(4) Config.runHttpTestsの値をtrueに変更し、Config.hostの値をローカルのHost URLに変更
(5) EclipseでAllTests.javaを右クリックし、Run as -> Android JUnit Testでテスト実行

■ Cleaning up
rm -f ~/Documents/workspace/colopl/colopl/web/src/main/java/jp/colopl/smartphone/web//TestController.java
rm -f ~/Documents/workspace/colopl/colopl/web/src/main/webapp/WEB-INF/jsps/smartphone/api/http.jsp
rm -f ~/Documents/workspace/colopl/colopl/web/src/main/webapp/WEB-INF/jsps/smartphone/api/token.jsp

*/

public class AllTests extends TestSuite {
    public static Test suite() {
        return new TestSuiteBuilder(AllTests.class).includeAllPackagesUnderHere().build();
    }
}
