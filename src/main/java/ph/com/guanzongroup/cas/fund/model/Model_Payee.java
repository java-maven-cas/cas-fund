package ph.com.guanzongroup.cas.fund.model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.RecordStatus;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.clt.model.Model_AP_Client_Master;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Address;
import ph.com.guanzongroup.cas.clt.model.Model_Client_Master;
import ph.com.guanzongroup.cas.clt.services.ClientModels;
import ph.com.guanzongroup.cas.fund.services.FundModels;

/**
 * A row of Payee (copied from cas-cashflow; same columns and methods).
 *
 * <p>
 * The related records load only when their method is called: Client, APClient
 * and Particular are also kept in ReferenceCache (reference tables), the
 * client address by its address ID; AP_Client_Master (balances, terms) is read
 * fresh each time.</p>
 */
public class Model_Payee extends Model {

    private Model_Client_Master poClient;
    private Model_Client_Address poClientAddress;
    private Model_Client_Master poAPClient;
    private Model_AP_Client_Master poAPClientMaster;
    private Model_Particular poParticular;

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

            //the related models are built on first use - see Client(), APClient(), ...
            pnEditMode = EditMode.UNKNOWN;
        } catch (SQLException e) {
            Models.initFailed(logwrapr, getClass(), e);
        }
    }

    @Override
    public String getNextCode() {
        return MiscUtil.getNextCode(this.getTable(), ID, false, poGRider.getGConnection().getConnection(), poGRider.getBranchCode());
    }

    public JSONObject setPayeeID(String payeeId) {
        return setValue("sPayeeIDx", payeeId);
    }

    public String getPayeeID() {
        return (String) getValue("sPayeeIDx");
    }

    public JSONObject setPayeeName(String payeeName) {
        return setValue("sPayeeNme", payeeName);
    }

    public String getPayeeName() {
        return (String) getValue("sPayeeNme");
    }

    public JSONObject setParticularID(String particularId) {
        return setValue("sPrtclrID", particularId);
    }

    public String getParticularID() {
        return (String) getValue("sPrtclrID");
    }

    public JSONObject setAPClientID(String apClientId) {
        return setValue("sAPClntID", apClientId);
    }

    public String getAPClientID() {
        return (String) getValue("sAPClntID");
    }

    public JSONObject setClientID(String clientId) {
        return setValue("sClientID", clientId);
    }

    public String getClientID() {
        return (String) getValue("sClientID");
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

    public Model_Particular Particular() throws SQLException, GuanzonException {
        if (poParticular == null) {
            poParticular = new FundModels(poGRider).Particular();
        }
        String lsId = (String) getValue("sPrtclrID");
        if (isEmpty(lsId)) {
            poParticular.initialize();
            return poParticular;
        }
        if (poParticular.getEditMode() == EditMode.READY && lsId.equals(poParticular.getParticularID())) {
            return poParticular;
        }
        if (ReferenceCache.tryLoad("Particular", lsId, poParticular)) {
            return poParticular;
        }
        poJSON = poParticular.openRecord(lsId);
        if ("success".equals((String) poJSON.get("result"))) {
            ReferenceCache.store("Particular", lsId, poParticular);
        } else {
            poParticular.initialize();
        }
        return poParticular;
    }

    public Model_Client_Master APClient() throws SQLException, GuanzonException {
        if (poAPClient == null) {
            poAPClient = new ClientModels(poGRider).ClientMaster();
        }
        return clientMaster(poAPClient, (String) getValue("sAPClntID"));
    }

    public Model_AP_Client_Master APClientMaster() throws SQLException, GuanzonException {
        if (poAPClientMaster == null) {
            poAPClientMaster = new ClientModels(poGRider).APClientMaster();
        }
        String lsId = (String) getValue("sAPClntID");
        if (isEmpty(lsId)) {
            poAPClientMaster.initialize();
            return poAPClientMaster;
        }
        if (poAPClientMaster.getEditMode() == EditMode.READY && lsId.equals(poAPClientMaster.getClientId())) {
            return poAPClientMaster;
        }
        //not cached: the supplier account holds balances and terms that change with every transaction
        poJSON = poAPClientMaster.openRecord(lsId);
        if (!"success".equals((String) poJSON.get("result"))) {
            poAPClientMaster.initialize();
        }
        return poAPClientMaster;
    }

    public Model_Client_Master Client() throws SQLException, GuanzonException {
        if (poClient == null) {
            poClient = new ClientModels(poGRider).ClientMaster();
        }
        return clientMaster(poClient, (String) getValue("sClientID"));
    }

    public Model_Client_Address ClientAddress() throws SQLException, GuanzonException {
        if (poClientAddress == null) {
            poClientAddress = new ClientModels(poGRider).ClientAddress();
        }
        String lsClientId = (String) getValue("sClientID");
        if (isEmpty(lsClientId)) {
            poClientAddress.initialize();
            return poClientAddress;
        }
        if (poClientAddress.getEditMode() == EditMode.READY && lsClientId.equals(poClientAddress.getClientId())) {
            return poClientAddress;
        }
        String lsAddressId = OpenClientAddress(lsClientId);
        if (!isEmpty(lsAddressId) && ReferenceCache.tryLoad("Client_Address", lsAddressId, poClientAddress)) {
            return poClientAddress;
        }
        poJSON = poClientAddress.openRecord(lsAddressId);
        if ("success".equals((String) poJSON.get("result"))) {
            ReferenceCache.store("Client_Address", lsAddressId, poClientAddress);
        } else {
            poClientAddress.initialize();
        }
        return poClientAddress;
    }

    /** The client's primary address ID ("" when none). */
    public String OpenClientAddress(String fsValue) throws SQLException, GuanzonException {
        if (poClientAddress == null) {
            poClientAddress = new ClientModels(poGRider).ClientAddress();
        }
        String lsAddressId = "";
        String lsSQL = MiscUtil.addCondition(MiscUtil.makeSelect(poClientAddress), " sClientID = " + SQLUtil.toSQL(fsValue)
                + " AND cPrimaryx = '1' "
                + " GROUP BY sAddrssID");
        ResultSet loRS = poGRider.executeQuery(lsSQL);
        try {
            if (MiscUtil.RecordCount(loRS) > 0L) {
                if (loRS.next()) {
                    lsAddressId = loRS.getString("sAddrssID");
                }
            }
            MiscUtil.close(loRS);
        } catch (SQLException e) {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", e.getMessage());
        }
        return lsAddressId;
    }

    /** Opens the payee of a client (the first row with this sClientID). */
    public JSONObject openRecordByReference(String Id1) throws SQLException, GuanzonException {
        poJSON = new JSONObject();

        String lsSQL = MiscUtil.makeSelect(this);
        lsSQL = MiscUtil.addCondition(lsSQL, "sClientID = " + SQLUtil.toSQL(Id1));

        ResultSet loRS = poGRider.executeQuery(lsSQL);

        try {
            if (loRS.next()) {
                for (int lnCtr = 1; lnCtr <= loRS.getMetaData().getColumnCount(); lnCtr++) {
                    setValue(lnCtr, loRS.getObject(lnCtr));
                }

                MiscUtil.close(loRS);

                pnEditMode = EditMode.READY;

                poJSON = new JSONObject();
                poJSON.put("result", "success");
                poJSON.put("message", "Record loaded successfully.");
            } else {
                poJSON = new JSONObject();
                poJSON.put("result", "error");
                poJSON.put("message", "No record to load.");
            }
        } catch (SQLException e) {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", e.getMessage());
        }

        return poJSON;
    }

    private Model_Client_Master clientMaster(Model_Client_Master foModel, String fsId) throws SQLException, GuanzonException {
        if (isEmpty(fsId)) {
            foModel.initialize();
            return foModel;
        }
        if (foModel.getEditMode() == EditMode.READY && fsId.equals(foModel.getClientId())) {
            return foModel;
        }
        if (ReferenceCache.tryLoad("Client_Master", fsId, foModel)) {
            return foModel;
        }
        poJSON = foModel.openRecord(fsId);
        if ("success".equals((String) poJSON.get("result"))) {
            ReferenceCache.store("Client_Master", fsId, foModel);
        } else {
            foModel.initialize();
        }
        return foModel;
    }

    private static boolean isEmpty(String fsValue) {
        return fsValue == null || fsValue.isEmpty();
    }
}
