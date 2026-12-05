package ph.com.guanzongroup.cas.fund.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.agent.systables.Model_Transaction_Attachment;
import ph.com.guanzongroup.appdriver.agent.systables.TransactionAttachment;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import org.json.simple.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import ph.com.guanzongroup.cas.fund.model.Model_Payment_Request_Master;

/** A PRF links the PO's attachments: no copies, the PO's rows are never saved by the PRF. */
public class PaymentRequestLinksTest {

    /** The payment request with a mocked driver and master (no database). */
    static class TestPRF extends PaymentRequest {

        TestPRF(GRiderCAS foApp, Model_Payment_Request_Master foMaster) {
            poGRider = foApp;
            poMaster = foMaster;
            SOURCE_CODE = "PRFx";
            paAttachments = new ArrayList<>();
        }

        void savedLinks(String... faAttachNo) throws Exception {
            java.lang.reflect.Field loField = PaymentRequest.class.getDeclaredField("psSavedLinks");
            loField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Set<String> laSaved = (java.util.Set<String>) loField.get(this);
            for (String lsNo : faAttachNo) {
                laSaved.add(lsNo);
            }
        }
    }

    private GRiderCAS app;
    private TestPRF prf;
    private ArgumentCaptor<String> sql;

    @Before
    public void prf() throws Exception {
        app = mock(GRiderCAS.class);
        when(app.getUserID()).thenReturn("U001");
        when(app.Encrypt(anyString())).thenReturn("enc");
        when(app.getServerDate()).thenReturn(new Timestamp(System.currentTimeMillis()));
        sql = ArgumentCaptor.forClass(String.class);
        when(app.executeQuery(sql.capture(), eq(AttachmentLinks.TABLE), anyString(), eq(""), eq(""))).thenReturn(1L);
        Model_Payment_Request_Master loMaster = mock(Model_Payment_Request_Master.class);
        when(loMaster.getTransactionNo()).thenReturn("M00126000009");
        when(loMaster.getBranchCode()).thenReturn("M001");
        prf = new TestPRF(app, loMaster);
    }

    /** The link writes so far. */
    private List<String> writes() {
        return sql.getAllValues();
    }

    private static TransactionAttachment row(String fsTransNo, String fsSourceCd, String fsSourceNo, int fnEditMode) throws Exception {
        Model_Transaction_Attachment loModel = mock(Model_Transaction_Attachment.class);
        when(loModel.getTransactionNo()).thenReturn(fsTransNo);
        when(loModel.getSourceCode()).thenReturn(fsSourceCd);
        when(loModel.getSourceNo()).thenReturn(fsSourceNo);
        TransactionAttachment loRow = mock(TransactionAttachment.class);
        when(loRow.getModel()).thenReturn(loModel);
        when(loRow.getEditMode()).thenReturn(fnEditMode);
        JSONObject loOk = new JSONObject();
        loOk.put("result", "success");
        when(loRow.saveRecord()).thenReturn(loOk);
        return loRow;
    }

    @Test
    public void onlyThePOsRowsAreLinked() throws Exception {
        prf.paAttachments.add(row("A001", "POxx", "PO0001", EditMode.READY));     //PO file
        prf.paAttachments.add(row("", "", "", EditMode.ADDNEW));                   //new own file
        prf.paAttachments.add(row("A900", "PRFx", "M00126000009", EditMode.UPDATE)); //saved own file
        assertTrue(prf.isLinkedAttachment(0));
        assertFalse(prf.isLinkedAttachment(1));
        assertFalse(prf.isLinkedAttachment(2));
    }

    @Test
    public void savingWritesNewLinksAndNeverSavesThePOsRows() throws Exception {
        TransactionAttachment loPOFile = row("A001", "POxx", "PO0001", EditMode.READY);
        TransactionAttachment loOwn = row("", "", "", EditMode.ADDNEW);
        prf.paAttachments.add(loPOFile);
        prf.paAttachments.add(loOwn);

        assertEquals("success", prf.saveOthers().get("result"));
        verify(loPOFile, never()).saveRecord();
        verify(loOwn).saveRecord();
        assertEquals(1, writes().size());
        assertTrue(writes().get(0).startsWith("INSERT INTO Transaction_Attachment_Link"));
        assertTrue(writes().get(0).contains("'PRFx', 'M00126000009', 'A001'"));
    }

    @Test
    public void savedLinksAreNotWrittenAgain() throws Exception {
        prf.paAttachments.add(row("A001", "POxx", "PO0001", EditMode.READY));
        prf.savedLinks("A001");
        assertEquals("success", prf.saveOthers().get("result"));
        assertTrue(writes().isEmpty());
    }

    @Test
    public void removingASavedLinkEndsItOnSaveAndKeepsThePOsFile() throws Exception {
        TransactionAttachment loPOFile = row("A001", "POxx", "PO0001", EditMode.READY);
        prf.paAttachments.add(loPOFile);
        prf.savedLinks("A001");

        assertEquals("success", prf.removeAttachment(0).get("result"));
        assertEquals(0, prf.getTransactionAttachmentCount());
        verify(loPOFile.getModel(), never()).setRecordStatus(anyString());

        assertEquals("success", prf.saveOthers().get("result"));
        assertEquals(1, writes().size());
        assertTrue(writes().get(0).startsWith("UPDATE Transaction_Attachment_Link SET cRecdStat = '0'"));
        assertTrue(writes().get(0).contains("sAttachNo = 'A001'"));
    }

    @Test
    public void removingAnUnsavedLinkWritesNothing() throws Exception {
        prf.paAttachments.add(row("A001", "POxx", "PO0001", EditMode.READY));
        prf.removeAttachment(0);
        assertEquals("success", prf.saveOthers().get("result"));
        assertTrue(writes().isEmpty());
    }

    @Test
    public void afterSaveTheLinksCountAsSaved() throws Exception {
        prf.paAttachments.add(row("A001", "POxx", "PO0001", EditMode.READY));
        prf.saveOthers();
        prf.saveComplete();
        prf.saveOthers();
        assertEquals(1, writes().size()); //only the first save inserted it
    }

    @Test
    public void aFailedLinkStopsTheSave() throws Exception {
        when(app.executeQuery(anyString(), eq(AttachmentLinks.TABLE), anyString(), eq(""), eq(""))).thenReturn(0L);
        prf.paAttachments.add(row("A001", "POxx", "PO0001", EditMode.READY));
        assertEquals("error", prf.saveOthers().get("result"));
    }
}
