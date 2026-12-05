package ph.com.guanzongroup.cas.fund.hook;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import org.json.simple.JSONObject;
import org.junit.Before;
import org.junit.Test;
import ph.com.guanzongroup.cas.clt.hook.AccreditationListeners;
import ph.com.guanzongroup.cas.clt.hook.ClientAccreditationListener;
import ph.com.guanzongroup.cas.clt.hook.ClientAccreditationListener.AccreditedClient;
import ph.com.guanzongroup.cas.clt.hook.ClientAccreditationListener.PayeeContact;
import ph.com.guanzongroup.cas.fund.model.Model_Payee;

public class PayeeAccreditationListenerTest {

    private GRiderCAS poApp;
    private final List<Model_Payee> paPayees = new ArrayList<>();
    private final java.sql.Timestamp pdNow = new java.sql.Timestamp(System.currentTimeMillis());

    /** The listener with mocked Payee models; saveResult is what each save returns. */
    private PayeeAccreditationListener listener(final JSONObject... faSaveResults) {
        return new PayeeAccreditationListener() {
            @Override
            protected Model_Payee newPayee(GRiderCAS foApp) {
                Model_Payee loPayee = mock(Model_Payee.class);
                try {
                    when(loPayee.newRecord()).thenReturn(result("success"));
                    int lnRow = Math.min(paPayees.size(), faSaveResults.length - 1);
                    when(loPayee.saveRecord()).thenReturn(faSaveResults.length == 0 ? result("success") : faSaveResults[lnRow]);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
                paPayees.add(loPayee);
                return loPayee;
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static JSONObject result(String fsResult) {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", fsResult);
        if (!"success".equals(fsResult)) {
            loJSON.put("message", "save failed");
        }
        return loJSON;
    }

    @Before
    public void setUp() throws Exception {
        poApp = mock(GRiderCAS.class);
        when(poApp.getServerDate()).thenReturn(pdNow);
        when(poApp.getUserID()).thenReturn("M001");
        when(poApp.Encrypt("M001")).thenReturn("ENC");
    }

    @Test
    public void noPayeeContactMakesTheSupplierThePayee() throws Exception {
        JSONObject loJSON = listener().onAccredited(poApp,
                new AccreditedClient("GCC626000516", " ACME TRADING ", Collections.<PayeeContact>emptyList()));

        assertEquals("success", loJSON.get("result"));
        assertEquals(1, paPayees.size());
        Model_Payee loPayee = paPayees.get(0);
        verify(loPayee).setAPClientID("GCC626000516");
        verify(loPayee).setClientID("GCC626000516");
        verify(loPayee).setPayeeName("ACME TRADING");
        verify(loPayee).setModifiedDate(pdNow);
        verify(loPayee).setModifyingId("ENC");
        verify(loPayee).saveRecord();
    }

    @Test
    public void eachPayeeContactGetsItsOwnPayee() throws Exception {
        JSONObject loJSON = listener().onAccredited(poApp, new AccreditedClient("SUP001", "ACME", Arrays.asList(
                new PayeeContact("CP001", "Juan Dela Cruz "), new PayeeContact("CP002", "Maria Santos"))));

        assertEquals("success", loJSON.get("result"));
        assertEquals(2, paPayees.size());
        verify(paPayees.get(0)).setAPClientID("SUP001");
        verify(paPayees.get(0)).setClientID("CP001");
        verify(paPayees.get(0)).setPayeeName("Juan Dela Cruz");
        verify(paPayees.get(1)).setAPClientID("SUP001");
        verify(paPayees.get(1)).setClientID("CP002");
        verify(paPayees.get(1)).setPayeeName("Maria Santos");
    }

    @Test
    public void aFailedSaveStopsAndIsReturned() throws Exception {
        JSONObject loJSON = listener(result("error"), result("success")).onAccredited(poApp, new AccreditedClient("SUP001", "ACME",
                Arrays.asList(new PayeeContact("CP001", "A"), new PayeeContact("CP002", "B"))));

        assertEquals("error", loJSON.get("result"));
        assertEquals("save failed", loJSON.get("message"));
        assertEquals("the second contact is not saved", 1, paPayees.size());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void aFailedNewRecordIsReturnedWithoutSaving() throws Exception {
        final Model_Payee loPayee = mock(Model_Payee.class);
        JSONObject loError = result("error");
        when(loPayee.newRecord()).thenReturn(loError);
        PayeeAccreditationListener loListener = new PayeeAccreditationListener() {
            @Override
            protected Model_Payee newPayee(GRiderCAS foApp) {
                return loPayee;
            }
        };

        JSONObject loJSON = loListener.onAccredited(poApp, new AccreditedClient("SUP001", "ACME", Collections.<PayeeContact>emptyList()));

        assertEquals("error", loJSON.get("result"));
        verify(loPayee, never()).saveRecord();
        verify(loPayee, never()).setAPClientID(anyString());
    }

    @Test
    public void registeredForCasClt() {
        boolean lbFound = false;
        for (ClientAccreditationListener loListener : AccreditationListeners.registered()) {
            lbFound |= loListener instanceof PayeeAccreditationListener;
        }
        assertTrue("cas-clt finds the listener through ServiceLoader", lbFound);
    }

    @Test
    public void casCltRollsBackOnTheListenersError() {
        JSONObject loJSON = AccreditationListeners.notify(
                Collections.<ClientAccreditationListener>singletonList(listener(result("error"))), poApp,
                new AccreditedClient("SUP001", "ACME", Collections.<PayeeContact>emptyList()));
        assertEquals("error", loJSON.get("result"));
    }
}
