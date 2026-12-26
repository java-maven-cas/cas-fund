package ph.com.guanzongroup.cas.fund.ui;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.fund.controller.PaymentRequest;
import ph.com.guanzongroup.cas.fund.services.FundControllers;

/**
 * The one payment request a PRF screen works on. The screens call
 * {@code PaymentRequest()} many times and expect the same object (cas-cashflow's
 * CashflowControllers kept one per factory; FundControllers gives a new one per
 * call), so the screen keeps it here.
 */
public class PRFControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;
    private PaymentRequest poPaymentRequest;

    public PRFControllers(GRiderCAS foGRider, LogWrapper foLogWrapper) {
        poGRider = foGRider;
        poLogWrapper = foLogWrapper;
    }

    /** Declares the exceptions CashflowControllers.PaymentRequest() did, so the screens' try blocks stay valid. */
    public PaymentRequest PaymentRequest() throws SQLException, GuanzonException {
        if (poPaymentRequest == null) {
            poPaymentRequest = new FundControllers(poGRider, poLogWrapper).PaymentRequest();
        }
        return poPaymentRequest;
    }
}
