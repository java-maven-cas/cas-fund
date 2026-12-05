package ph.com.guanzongroup.cas.fund.model;

import java.sql.SQLException;
import java.util.Date;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.RecordStatus;
import ph.com.guanzongroup.cas.param.model.Model_Branch;
import ph.com.guanzongroup.cas.param.services.ParamModels;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.fund.services.FundModels;

public class Model_Recurring_Issuance extends Model {

    Model_Particular poParticular;
    Model_Branch poBranch;
    Model_Payee poPayee;

    @Override
    public void initialize() {
        try {
            poEntity = MiscUtil.xml2ResultSet(System.getProperty("sys.default.path.metadata") + XML, getTable());

            poEntity.last();
            poEntity.moveToInsertRow();

            MiscUtil.initRowSet(poEntity);

            //assign default values
            poEntity.updateObject("cRecdStat", RecordStatus.ACTIVE);
            //end - assign default values

            poEntity.insertRow();
            poEntity.moveToCurrentRow();

            poEntity.absolute(1);

            ID = "sPrtclrID";
            ID2 = "sBranchCd";
            ID3 = "sPayeeIDx";
            ID4 = "sAcctNoxx";

            //poBranch / poPayee / poParticular are built on first use - see Branch(), Payee(), Particular()

            pnEditMode = EditMode.UNKNOWN;
        } catch (SQLException e) {
            Models.initFailed(logwrapr, getClass(), e);
        }
    }

    public JSONObject setParticularID(String particularId) {
        return setValue("sPrtclrID", particularId);
    }

    public String getParticularID() {
        return (String) getValue("sPrtclrID");
    }

    public JSONObject setBranchCode(String branchCode) {
        return setValue("sBranchCd", branchCode);
    }

    public String getBranchCode() {
        return (String) getValue("sBranchCd");
    }

    public JSONObject setPayeeID(String payeeId) {
        return setValue("sPayeeIDx", payeeId);
    }

    public String getPayeeID() {
        return (String) getValue("sPayeeIDx");
    }

    public JSONObject setAccountNo(String accountNo) {
        return setValue("sAcctNoxx", accountNo);
    }

    public String getAccountNo() {
        return (String) getValue("sAcctNoxx");
    }

    public JSONObject setAccountName(String accountName) {
        return setValue("sAcctName", accountName);
    }

    public String getAccountName() {
        return (String) getValue("sAcctName");
    }

    public JSONObject setAmount(double amount) {
        return setValue("nAmountxx", amount);
    }

    public double getAmount() {
        return Double.parseDouble(String.valueOf(getValue("nAmountxx")));
    }

    public JSONObject setMonth(int month) {
        return setValue("nMonthxxx", month);
    }

    public int getMonth() {
        return (int) getValue("nMonthxxx");
    }

    public JSONObject setBillingDate(Date billingDate) {
        return setValue("dBillDate", billingDate);
    }

    public Date getBillingDate() {
        return (Date) getValue("dBillDate");
    }

    public JSONObject setDueDate(Date dueDate) {
        return setValue("dDueUntil", dueDate);
    }

    public Date getDueDate() {
        return (Date) getValue("dDueUntil");
    }

    public JSONObject setVATRate(double rate) {
        return setValue("nVATRatex", rate);
    }

    public double getVATRate() {
        return Double.parseDouble(String.valueOf(getValue("nVATRatex")));
    }

    public JSONObject setTaxWithheldRate(double rate) {
        return setValue("nTWHldRte", rate);
    }

    public double getTaxWithheldRate() {
        return Double.parseDouble(String.valueOf(getValue("nTWHldRte")));
    }

    public JSONObject setLastPRFTrans(String lastPRFTrans) {
        return setValue("sLastRqNo", lastPRFTrans);
    }

    public String getLastPRFTrans() {
        return (String) getValue("sLastRqNo");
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

    @Override
    public String getNextCode() {
        return "";
    }

    public Model_Particular Particular() throws SQLException, GuanzonException {
        if (poParticular == null) {
            poParticular = new FundModels(poGRider).Particular();
        }
        if (!"".equals((String) getValue("sPrtclrID"))) {
            if (poParticular.getEditMode() == EditMode.READY
                    && poParticular.getParticularID().equals((String) getValue("sPrtclrID"))) {
                return poParticular;
            } else {
                if (ReferenceCache.tryLoad("Particular", (String) getValue("sPrtclrID"), poParticular)) {
                    return poParticular;
                }
                poJSON = poParticular.openRecord((String) getValue("sPrtclrID"));

                if ("success".equals((String) poJSON.get("result"))) {
                    ReferenceCache.store("Particular", (String) getValue("sPrtclrID"), poParticular);
                    return poParticular;
                } else {
                    poParticular.initialize();
                    return poParticular;
                }
            }
        } else {
            poParticular.initialize();
            return poParticular;
        }
    }

    public Model_Branch Branch() throws SQLException, GuanzonException {
        if (poBranch == null) {
            poBranch = new ParamModels(poGRider).Branch();
        }
        if (!"".equals((String) getValue("sBranchCd"))) {
            if (poBranch.getEditMode() == EditMode.READY
                    && poBranch.getBranchCode().equals((String) getValue("sBranchCd"))) {
                return poBranch;
            } else {
                if (ReferenceCache.tryLoad("Branch", (String) getValue("sBranchCd"), poBranch)) {
                    return poBranch;
                }
                poJSON = poBranch.openRecord((String) getValue("sBranchCd"));

                if ("success".equals((String) poJSON.get("result"))) {
                    ReferenceCache.store("Branch", (String) getValue("sBranchCd"), poBranch);
                    return poBranch;
                } else {
                    poBranch.initialize();
                    return poBranch;
                }
            }
        } else {
            poBranch.initialize();
            return poBranch;
        }
    }

    public Model_Payee Payee() throws SQLException, GuanzonException {
        if (poPayee == null) {
            poPayee = new FundModels(poGRider).Payee();
        }
        if (!"".equals((String) getValue("sPayeeIDx"))) {
            if (poPayee.getEditMode() == EditMode.READY
                    && poPayee.getPayeeID().equals((String) getValue("sPayeeIDx"))) {
                return poPayee;
            } else {
                poJSON = poPayee.openRecord((String) getValue("sPayeeIDx"));

                if ("success".equals((String) poJSON.get("result"))) {
                    return poPayee;
                } else {
                    poPayee.initialize();
                    return poPayee;
                }
            }
        } else {
            poPayee.initialize();
            return poPayee;
        }
    }
}
