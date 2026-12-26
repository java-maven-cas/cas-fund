package ph.com.guanzongroup.cas.fund.tbj.services;

import java.util.logging.Level;
import java.util.logging.Logger;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.fund.tbj.model.Model_TBJ_Detail;
import ph.com.guanzongroup.cas.fund.tbj.model.Model_TBJ_Master;
import ph.com.guanzongroup.cas.fund.tbj.model.Model_xxxSysColumn;
import ph.com.guanzongroup.cas.fund.tbj.model.Model_xxxSysTable;

/**
 * The TBJ (transaction-based journal) parameter models, with cas-tbjhandler's
 * TBJModels method names. A new model per call (cas-tbjhandler kept one per factory).
 */
public class TBJModels {

    private final GRiderCAS poGRider;

    public TBJModels(GRiderCAS applicationDriver) {
        poGRider = applicationDriver;
    }

    public Model_TBJ_Detail TBJDetail() {
        return init(new Model_TBJ_Detail(), "TBJDetail", "Model_TBJ_Detail", "TBJ_Detail");
    }

    public Model_TBJ_Master TBJMaster() {
        return init(new Model_TBJ_Master(), "TBJMaster", "Model_TBJ_Master", "TBJ_Master");
    }

    public Model_xxxSysColumn SysColumn() {
        return init(new Model_xxxSysColumn(), "SysColumn", "Model_xxxSysColumn", "xxxSysColumn");
    }

    public Model_xxxSysTable SysTable() {
        return init(new Model_xxxSysTable(), "SysTable", "Model_xxxSysTable", "xxxSysTable");
    }

    private <T extends Model> T init(T foModel, String fsName, String fsXml, String fsTable) {
        if (poGRider == null) {
            Logger.getLogger(TBJModels.class.getName()).log(Level.SEVERE, "TBJModels.{0}: Application driver is not set.", fsName);
            return null;
        }
        foModel.setApplicationDriver(poGRider);
        foModel.setXML(fsXml);
        foModel.setTableName(fsTable);
        foModel.initialize();
        return foModel;
    }
}
