package ph.com.guanzongroup.cas.fund.hook;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.clt.hook.ClientAccreditationListener;
import ph.com.guanzongroup.cas.fund.model.Model_Payee;
import ph.com.guanzongroup.cas.fund.services.FundModels;

/**
 * Creates the payees of a supplier when its accreditation is approved, the
 * same rows cas-client created itself (BR 05-23-2026):
 * <ul>
 * <li>each contact person marked as payee gets a Payee: name = the contact
 * person, AP client = the supplier, client = the contact person's own client
 * ID;</li>
 * <li>with no contact person marked, the supplier itself is the payee: name =
 * company name, AP client = client = the supplier.</li>
 * </ul>
 * Runs inside the accreditation's database transaction: an error stops here and
 * cas-clt rolls the whole accreditation back. Registered in
 * META-INF/services/ph.com.guanzongroup.cas.clt.hook.ClientAccreditationListener.
 */
public class PayeeAccreditationListener implements ClientAccreditationListener {

    @Override
    @SuppressWarnings("unchecked")
    public JSONObject onAccredited(GRiderCAS foApp, AccreditedClient foClient) throws Exception {
        JSONObject loJSON;
        if (foClient.getPayeeContacts().isEmpty()) {
            loJSON = save(foApp, foClient.getClientId(), foClient.getClientId(), foClient.getCompanyName());
        } else {
            loJSON = null;
            for (PayeeContact loContact : foClient.getPayeeContacts()) {
                loJSON = save(foApp, foClient.getClientId(), loContact.getClientId(), loContact.getName());
                if (!isSuccess(loJSON)) {
                    return loJSON;
                }
            }
        }
        return loJSON;
    }

    private JSONObject save(GRiderCAS foApp, String fsAPClientId, String fsClientId, String fsName) throws Exception {
        Model_Payee loPayee = newPayee(foApp);
        JSONObject loJSON = loPayee.newRecord();
        if (!isSuccess(loJSON)) {
            return loJSON;
        }
        loPayee.setAPClientID(fsAPClientId);
        loPayee.setClientID(fsClientId);
        loPayee.setPayeeName(fsName == null ? "" : fsName.trim());
        loPayee.setModifiedDate(foApp.getServerDate());
        loPayee.setModifyingId(foApp.Encrypt(foApp.getUserID()));
        return loPayee.saveRecord();
    }

    /** A new Payee model for each row (tests replace this). */
    protected Model_Payee newPayee(GRiderCAS foApp) {
        return new FundModels(foApp).Payee();
    }

    private static boolean isSuccess(JSONObject foJSON) {
        return foJSON != null && "success".equals(foJSON.get("result"));
    }
}
