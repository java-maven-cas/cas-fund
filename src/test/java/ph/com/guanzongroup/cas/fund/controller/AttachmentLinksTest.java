package ph.com.guanzongroup.cas.fund.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Arrays;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class AttachmentLinksTest {

    private GRiderCAS app;

    @Before
    public void app() throws Exception {
        app = mock(GRiderCAS.class);
        when(app.getUserID()).thenReturn("U001");
        when(app.Encrypt("U001")).thenReturn("enc");
        when(app.getServerDate()).thenReturn(Timestamp.valueOf("2026-11-29 10:00:00"));
    }

    @Test
    public void readsTheActiveLinksOfATransaction() throws Exception {
        ResultSet loRS = mock(ResultSet.class);
        when(loRS.next()).thenReturn(true, true, false);
        when(loRS.getString("sAttachNo")).thenReturn("A001", "A002");
        ArgumentCaptor<String> loSQL = ArgumentCaptor.forClass(String.class);
        when(app.executeQuery(loSQL.capture())).thenReturn(loRS);

        assertEquals(Arrays.asList("A001", "A002"), new AttachmentLinks(app).linkedTo("PRFx", "M00126000001"));
        assertTrue(loSQL.getValue().contains("FROM Transaction_Attachment_Link"));
        assertTrue(loSQL.getValue().contains("sSourceCd = 'PRFx'"));
        assertTrue(loSQL.getValue().contains("sSourceNo = 'M00126000001'"));
        assertTrue(loSQL.getValue().contains("cRecdStat = '1'"));
    }

    @Test
    public void linkingInsertsOrRevivesTheLink() throws Exception {
        ArgumentCaptor<String> loSQL = ArgumentCaptor.forClass(String.class);
        when(app.executeQuery(loSQL.capture(), eq(AttachmentLinks.TABLE), eq("M001"), eq(""), eq(""))).thenReturn(1L);

        assertEquals("success", new AttachmentLinks(app).link("PRFx", "M00126000001", "A001", "M001").get("result"));
        String lsSQL = loSQL.getValue();
        assertTrue(lsSQL.startsWith("INSERT INTO Transaction_Attachment_Link"));
        assertTrue(lsSQL.contains("'PRFx', 'M00126000001', 'A001', '1'"));
        assertTrue(lsSQL.contains("ON DUPLICATE KEY UPDATE cRecdStat = '1'"));
    }

    @Test
    public void unlinkingOnlyEndsTheLink() throws Exception {
        ArgumentCaptor<String> loSQL = ArgumentCaptor.forClass(String.class);
        when(app.executeQuery(loSQL.capture(), eq(AttachmentLinks.TABLE), anyString(), eq(""), eq(""))).thenReturn(1L);

        assertEquals("success", new AttachmentLinks(app).unlink("PRFx", "M00126000001", "A001", "M001").get("result"));
        String lsSQL = loSQL.getValue();
        assertTrue(lsSQL.startsWith("UPDATE Transaction_Attachment_Link SET cRecdStat = '0'"));
        assertTrue(lsSQL.contains("sAttachNo = 'A001'"));
    }

    @Test
    public void aFailedWriteIsAnError() throws Exception {
        when(app.executeQuery(anyString(), eq(AttachmentLinks.TABLE), anyString(), eq(""), eq(""))).thenReturn(0L);
        assertEquals("error", new AttachmentLinks(app).link("PRFx", "M00126000001", "A001", "M001").get("result"));
        verify(app).executeQuery(anyString(), eq(AttachmentLinks.TABLE), eq("M001"), eq(""), eq(""));
    }
}
