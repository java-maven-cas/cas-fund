package ph.com.guanzongroup.cas.fund.model;

import java.sql.SQLException;
import java.util.Date;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.RecordStatus;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.param.model.Model_Account_Chart;
import ph.com.guanzongroup.cas.param.services.ParamModels;

/**
 * A row of Particular (copied from cas-cashflow; same columns and methods).
 * The account chart comes from cas-param and loads only when
 * {@link #Account_Chart()} is called.
 */
public class Model_Particular extends Model {

    private Model_Account_Chart poAccountChart;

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

            //assign default values
            poEntity.updateObject("cRecdStat", RecordStatus.ACTIVE);
            //end - assign default values

            ID = poEntity.getMetaData().getColumnLabel(1);

            //poAccountChart is built on first use - see Account_Chart().
            pnEditMode = EditMode.UNKNOWN;
        } catch (SQLException e) {
            Models.initFailed(logwrapr, getClass(), e);
        }
    }

    @Override
    public String getNextCode() {
        return MiscUtil.getNextCode(this.getTable(), ID, false, poGRider.getGConnection().getConnection(), poGRider.getBranchCode());
    }

    public JSONObject setParticularID(String particularId) {
        return setValue("sPrtclrID", particularId);
    }

    public String getParticularID() {
        return (String) getValue("sPrtclrID");
    }

    public JSONObject setDescription(String description) {
        return setValue("sDescript", description);
    }

    public String getDescription() {
        return (String) getValue("sDescript");
    }

    public JSONObject setAccountCode(String accountCode) {
        return setValue("sAcctCode", accountCode);
    }

    public String getAccountCode() {
        return (String) getValue("sAcctCode");
    }

    public JSONObject setTransactionType(String transactionType) {
        return setValue("sTranType", transactionType);
    }

    public String getTransactionType() {
        return (String) getValue("sTranType");
    }

    public JSONObject setRecordStatus(String recordStatus) {
        return setValue("cRecdStat", recordStatus);
    }

    public String getRecordStatus() {
        return (String) getValue("cRecdStat");
    }

    public JSONObject setModifyingId(String modifyingId) {
        return setValue("sModified", modifyingId);
    }

    public String getModifyingId() {
        return (String) getValue("sModified");
    }

    public JSONObject setModifiedDate(Date modifiedDate) {
        return setValue("dModified", modifiedDate);
    }

    public Date getModifiedDate() {
        return (Date) getValue("dModified");
    }

    public Model_Account_Chart Account_Chart() throws SQLException, GuanzonException {
        if (poAccountChart == null) {
            poAccountChart = new ParamModels(poGRider).AccountChart();
        }

        String lsCode = (String) getValue("sAcctCode");
        if (lsCode == null || "".equals(lsCode)) {
            poAccountChart.initialize();
            return poAccountChart;
        }
        if (poAccountChart.getEditMode() == EditMode.READY && lsCode.equals(poAccountChart.getAccountCode())) {
            return poAccountChart;
        }
        //not cached: Account_Chart is keyed by account + parent + industry, so the code alone can match
        //more than one row (opened by code as cas-cashflow did)
        poJSON = poAccountChart.openRecord(lsCode);
        if (!"success".equals((String) poJSON.get("result"))) {
            poAccountChart.initialize();
        }
        return poAccountChart;
    }
}
