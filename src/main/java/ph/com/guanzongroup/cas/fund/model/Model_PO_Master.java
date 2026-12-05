package ph.com.guanzongroup.cas.fund.model;

import java.sql.SQLException;
import java.util.Date;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Master;
import ph.com.guanzongroup.cas.clt.services.ClientModels;

/**
 * A purchase order as payment requests read it (PO_Master, same metadata as
 * the PO models). Read only: the payment request never saves a PO.
 *
 * <p>
 * cas-fund cannot use cas-po's Model_PO_Master (cas-po depends on cas-fund),
 * so this keeps the getters PaymentRequest uses, with the names of cas-po's /
 * cas-purchasing's model.</p>
 */
public class Model_PO_Master extends Model {

    private Model_Client_Master poSupplier;

    @Override
    public void initialize() {
        try {
            poEntity = MiscUtil.xml2ResultSet(System.getProperty("sys.default.path.metadata") + XML, getTable());
            poEntity.last();
            poEntity.moveToInsertRow();
            MiscUtil.initRowSet(poEntity);
            poEntity.insertRow();
            poEntity.moveToCurrentRow();
            poEntity.absolute(1);
            ID = poEntity.getMetaData().getColumnLabel(1);
            pnEditMode = EditMode.UNKNOWN;
        } catch (SQLException e) {
            Models.initFailed(logwrapr, getClass(), e);
        }
    }

    public String getTransactionNo() {
        return (String) getValue("sTransNox");
    }

    public Date getTransactionDate() {
        return (Date) getValue("dTransact");
    }

    public String getTransactionStatus() {
        return (String) getValue("cTranStat");
    }

    public String getBranchCode() {
        return (String) getValue("sBranchCd");
    }

    public String getIndustryID() {
        return (String) getValue("sIndstCdx");
    }

    public String getCompanyID() {
        return (String) getValue("sCompnyID");
    }

    public String getSupplierID() {
        return (String) getValue("sSupplier");
    }

    public String getDestinationID() {
        return (String) getValue("sDestinat");
    }

    public String getRemarks() {
        return (String) getValue("sRemarksx");
    }

    /** Net total (0 when not set). */
    public Number getNetTotal() {
        return number("nNetTotal");
    }

    /** Amount already paid (0 when not set). */
    public Number getAmountPaid() {
        return number("nAmtPaidx");
    }

    /** The supplier, loaded on first use (Client_Master, kept in ReferenceCache). */
    public Model_Client_Master Supplier() throws SQLException, GuanzonException {
        if (poSupplier == null) {
            poSupplier = new ClientModels(poGRider).ClientMaster();
        }
        String lsId = getSupplierID();
        if (lsId == null || lsId.isEmpty()) {
            poSupplier.initialize();
            return poSupplier;
        }
        if (poSupplier.getEditMode() == EditMode.READY && lsId.equals(poSupplier.getClientId())) {
            return poSupplier;
        }
        if (ReferenceCache.tryLoad("Client_Master", lsId, poSupplier)) {
            return poSupplier;
        }
        poJSON = poSupplier.openRecord(lsId);
        if ("success".equals((String) poJSON.get("result"))) {
            ReferenceCache.store("Client_Master", lsId, poSupplier);
        } else {
            poSupplier.initialize();
        }
        return poSupplier;
    }

    private Number number(String fsColumn) {
        Object loValue = getValue(fsColumn);
        return loValue instanceof Number ? (Number) loValue : 0;
    }
}
