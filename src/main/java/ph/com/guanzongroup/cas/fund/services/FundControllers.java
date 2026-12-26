package ph.com.guanzongroup.cas.fund.services;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.services.Parameter;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.fund.controller.CachePayable;
import ph.com.guanzongroup.cas.fund.controller.Journal;
import ph.com.guanzongroup.cas.fund.controller.Particular;
import ph.com.guanzongroup.cas.fund.controller.Payee;
import ph.com.guanzongroup.cas.fund.controller.PaymentRequest;
import ph.com.guanzongroup.cas.fund.controller.RecurringIssuance;

/**
 * Creates the cas-fund controllers, set up like cas-cashflow's
 * CashflowControllers did (application driver, no parent, log wrapper,
 * initialize). Each call gives a new controller.
 */
public class FundControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;

    public FundControllers(GRiderCAS foGRider, LogWrapper foLogWrapper) {
        poGRider = foGRider;
        poLogWrapper = foLogWrapper;
    }

    public Payee Payee() throws SQLException, GuanzonException {
        return init(new Payee(), "Payee");
    }

    public Particular Particular() throws SQLException, GuanzonException {
        return init(new Particular(), "Particular");
    }

    /**
     * A payment request, set up as CashflowControllers.PaymentRequest() did
     * (branch of the user, entry numbers verified, no parent). Hold on to it:
     * each call gives a new one (CashflowControllers kept one per factory).
     */
    public PaymentRequest PaymentRequest() {
        if (poGRider == null) {
            if (poLogWrapper != null) {
                poLogWrapper.severe("FundControllers.PaymentRequest: Application driver is not set.");
            }
            return null;
        }
        PaymentRequest loController = new PaymentRequest();
        loController.setApplicationDriver(poGRider);
        loController.setBranchCode(poGRider.getBranchCode());
        loController.setLogWrapper(poLogWrapper);
        loController.setVerifyEntryNo(true);
        loController.setWithParent(false);
        return loController;
    }

    /**
     * A journal, set up as CashflowControllers.Journal() did (branch of the
     * user, with parent: it is saved inside its parent's transaction). Each
     * call gives a new one.
     */
    public Journal Journal() throws SQLException, GuanzonException {
        if (!driverSet("Journal")) {
            return null;
        }
        Journal loController = new Journal();
        loController.setApplicationDriver(poGRider);
        loController.setBranchCode(poGRider.getBranchCode());
        loController.setLogWrapper(poLogWrapper);
        loController.setWithParent(true);
        return loController;
    }

    /**
     * A payable cache entry, set up as CashflowControllers.CachePayable() did
     * (branch of the user, entry numbers verified, no parent). Each call gives
     * a new one.
     */
    public CachePayable CachePayable() throws SQLException, GuanzonException {
        if (!driverSet("CachePayable")) {
            return null;
        }
        CachePayable loController = new CachePayable();
        loController.setApplicationDriver(poGRider);
        loController.setBranchCode(poGRider.getBranchCode());
        loController.setVerifyEntryNo(true);
        loController.setWithParent(false);
        loController.setLogWrapper(poLogWrapper);
        return loController;
    }

    private boolean driverSet(String fsName) {
        if (poGRider == null && poLogWrapper != null) {
            poLogWrapper.severe("FundControllers." + fsName + ": Application driver is not set.");
        }
        return poGRider != null;
    }

    /** Recurring issuance (as CashflowControllers: initialized and starting a new record). */
    public RecurringIssuance RecurringIssuance() throws SQLException, GuanzonException {
        RecurringIssuance loController = init(new RecurringIssuance(), "RecurringIssuance");
        if (loController != null) {
            loController.newRecord();
        }
        return loController;
    }

    private <T extends Parameter> T init(T foController, String fsName) throws SQLException, GuanzonException {
        if (poGRider == null) {
            if (poLogWrapper != null) {
                poLogWrapper.severe("FundControllers." + fsName + ": Application driver is not set.");
            }
            return null;
        }
        foController.setApplicationDriver(poGRider);
        foController.setWithParentClass(false);
        foController.setLogWrapper(poLogWrapper);
        foController.initialize();
        return foController;
    }
}
