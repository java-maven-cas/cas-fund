package ph.com.guanzongroup.cas.fund.ui;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.fund.controller.Particular;
import ph.com.guanzongroup.cas.fund.controller.Payee;
import ph.com.guanzongroup.cas.fund.services.FundControllers;
import ph.com.guanzongroup.cas.fund.tbj.TBJParameter;
import ph.com.guanzongroup.cas.fund.tbj.services.TBJControllers;

/**
 * The one payee, particular or TBJ parameter a screen works on. The screens call
 * {@code Payee()} / {@code Particular()} / {@code TBJParameter()} many times and expect the same
 * object (cas-cashflow's CashflowControllers kept one per factory;
 * FundControllers gives a new one per call), so the screen keeps it here.
 */
public class FundScreenControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;
    private Payee poPayee;
    private Particular poParticular;
    private TBJParameter poTBJParameter;

    public FundScreenControllers(GRiderCAS foGRider, LogWrapper foLogWrapper) {
        poGRider = foGRider;
        poLogWrapper = foLogWrapper;
    }

    public Payee Payee() throws SQLException, GuanzonException {
        if (poPayee == null) {
            poPayee = new FundControllers(poGRider, poLogWrapper).Payee();
        }
        return poPayee;
    }

    public Particular Particular() throws SQLException, GuanzonException {
        if (poParticular == null) {
            poParticular = new FundControllers(poGRider, poLogWrapper).Particular();
        }
        return poParticular;
    }

    /** cas-tbjhandler's TBJControllers kept one per factory; TBJControllers gives a new one per call. */
    public TBJParameter TBJParameter() throws SQLException, GuanzonException {
        if (poTBJParameter == null) {
            poTBJParameter = new TBJControllers(poGRider, poLogWrapper).TBJParameter();
        }
        return poTBJParameter;
    }
}
