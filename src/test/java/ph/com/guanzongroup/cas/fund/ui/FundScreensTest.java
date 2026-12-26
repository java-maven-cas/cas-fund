package ph.com.guanzongroup.cas.fund.ui;

import java.util.ServiceLoader;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;
import org.junit.Test;

import static org.junit.Assert.*;

public class FundScreensTest {

    @Test
    public void providerIsRegistered() {
        boolean found = false;
        for (ScreenProvider provider : ServiceLoader.load(ScreenProvider.class)) {
            found |= provider instanceof FundScreens;
        }
        assertTrue(found);
    }

    @Test
    public void everyScreenHasItsFxml() {
        FundScreens screens = new FundScreens();
        assertEquals("cas-fund", screens.getModule());
        assertEquals(7, screens.getScreens().size());
        for (ScreenEntry entry : screens.getScreens()) {
            assertNotNull(entry.getFxml(), FundScreens.class.getResource(entry.getFxml()));
            assertTrue(entry.getKeys().get(entry.getKeys().size() - 1).startsWith("ph.com.guanzongroup.integsys.views."));
        }
    }

    @Test
    public void stylesArePackaged() {
        assertNotNull(FundScreens.class.getResource("/ph/com/guanzongroup/cas/fund/css/StyleSheet.css"));
        assertNotNull(FundScreens.class.getResource("/ph/com/guanzongroup/cas/fund/css/Tables.css"));
    }

    @Test
    public void actionsMatchWhatTheScreensHide() throws Exception {
        //the keys declared for user access are the ones each screen passes to ScreenAccess
        java.io.File loDir = new java.io.File(System.getProperty("fund.src", "src/main/java"), "ph/com/guanzongroup/cas/fund/ui");
        org.junit.Assume.assumeTrue("sources not found from " + new java.io.File(".").getAbsolutePath(), loDir.isDirectory());
        for (ScreenEntry entry : new FundScreens().getScreens()) {
            String lsSource = new String(java.nio.file.Files.readAllBytes(
                    new java.io.File(loDir, entry.getControllerClass().getSimpleName() + ".java").toPath()), "UTF-8");
            java.util.Set<String> laDeclared = new java.util.TreeSet<>();
            for (ph.com.guanzongroup.appdriver.agent.screen.ScreenAction action : entry.getActions()) {
                laDeclared.add(action.getKey());
            }
            java.util.Set<String> laUsed = new java.util.TreeSet<>();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\.action\\(\"([A-Z]+)\"").matcher(lsSource);
            while (m.find()) {
                laUsed.add(m.group(1));
            }
            assertEquals(entry.getControllerClass().getSimpleName(), laDeclared, laUsed);
        }
    }
}
