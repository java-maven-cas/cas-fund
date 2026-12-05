package ph.com.guanzongroup.cas.fund.tbj;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.agent.services.Parameter;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.Logical;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import ph.com.guanzongroup.cas.fund.tbj.model.Model_xxxSysTable;
import ph.com.guanzongroup.cas.fund.tbj.services.TBJModels;
import org.json.simple.JSONObject;

public class SysTable extends Parameter{
    Model_xxxSysTable poModel;
    
    @Override
    public void initialize() throws SQLException, GuanzonException{
        psRecdStat = Logical.YES;
        
        poModel = new TBJModels(poGRider).SysTable();
        
        super.initialize();
    }
    
    @Override
    public JSONObject isEntryOkay() throws SQLException {
        poJSON = new JSONObject();
        
        if (poGRider.getUserLevel() < UserRight.SYSADMIN){
            poJSON.put("result", "error");
            poJSON.put("message", "User is not allowed to save record.");
            return poJSON;
        } else {
            poJSON = new JSONObject();
            
            if (poModel.getTableNamex().isEmpty()){
                poJSON.put("result", "error");
                poJSON.put("message", "Table Name must not be empty.");
                return poJSON;
            }
            
            
        }
        
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    @Override
    public Model_xxxSysTable getModel() {
        return poModel;
    }
    
    @Override
    public JSONObject searchRecord(String value, boolean byCode) throws SQLException, GuanzonException{
        String lsCondition = "";

        if (psRecdStat.length() > 1) {
            for (int lnCtr = 0; lnCtr <= psRecdStat.length() - 1; lnCtr++) {
                lsCondition += ", " + SQLUtil.toSQL(Character.toString(psRecdStat.charAt(lnCtr)));
            }

            lsCondition = "cRecdStat IN (" + lsCondition.substring(2) + ")";
        } else {
            lsCondition = "cRecdStat = " + SQLUtil.toSQL(psRecdStat);
        }
        String lsSQL = MiscUtil.addCondition(getSQ_Browse(), lsCondition);

        poJSON = ShowDialogFX.Search(poGRider,
                lsSQL,
                value,
                "Table Name»Table Type»Parent",
                "sTableNme»cTableTyp»sParentxx",
                "sTableNme»cTableTyp»sParentxx",
                byCode ? 0 : 1);

        if (poJSON != null) {
            return poModel.openRecord((String) poJSON.get("sTableNme"));
        } else {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "No record loaded.");
            return poJSON;
        }
    }
}
