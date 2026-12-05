package ph.com.guanzongroup.cas.fund.tbj.services;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.fund.tbj.SysColumn;
import ph.com.guanzongroup.cas.fund.tbj.SysTable;
import ph.com.guanzongroup.cas.fund.tbj.TBJParameter;

/**
 * The TBJ parameter controllers, with cas-tbjhandler's TBJControllers method
 * names and setup. A new object per call (cas-tbjhandler kept one per factory):
 * a screen keeps the one it works on.
 */
public class TBJControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;

    public TBJControllers(GRiderCAS applicationDriver, LogWrapper logWrapper) {
        poGRider = applicationDriver;
        poLogWrapper = logWrapper;
    }

    public TBJParameter TBJParameter() throws SQLException, GuanzonException {
        if (!driverSet("TBJParameter")) {
            return null;
        }
        TBJParameter loController = new TBJParameter();
        loController.setApplicationDriver(poGRider);
        loController.setBranchCode(poGRider.getBranchCode());
        loController.setVerifyEntryNo(true);
        loController.setWithParent(false);
        loController.setLogWrapper(poLogWrapper);
        return loController;
    }

    public SysTable SysTable() throws SQLException, GuanzonException {
        if (!driverSet("SysTable")) {
            return null;
        }
        SysTable loController = new SysTable();
        loController.setApplicationDriver(poGRider);
        loController.setWithParentClass(false);
        loController.setLogWrapper(poLogWrapper);
        loController.initialize();
        //no newRecord(), as cas-tbjhandler ("to prevent clearing loaded data")
        return loController;
    }

    public SysColumn SysColumn() throws SQLException, GuanzonException {
        if (!driverSet("SysColumn")) {
            return null;
        }
        SysColumn loController = new SysColumn();
        loController.setApplicationDriver(poGRider);
        loController.setWithParentClass(false);
        loController.setLogWrapper(poLogWrapper);
        loController.initialize();
        loController.newRecord();
        return loController;
    }

    private boolean driverSet(String fsName) {
        if (poGRider != null) {
            return true;
        }
        if (poLogWrapper != null) {
            poLogWrapper.severe("TBJControllers." + fsName + ": Application driver is not set.");
        } else {
            Logger.getLogger(TBJControllers.class.getName()).log(Level.SEVERE, "TBJControllers.{0}: Application driver is not set.", fsName);
        }
        return false;
    }
}
