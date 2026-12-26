package ph.com.guanzongroup.cas.fund.services;

import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.fund.model.Model_Cache_Payable_Detail;
import ph.com.guanzongroup.cas.fund.model.Model_Cache_Payable_Master;
import ph.com.guanzongroup.cas.fund.model.Model_Journal_Detail;
import ph.com.guanzongroup.cas.fund.model.Model_Journal_Master;
import ph.com.guanzongroup.cas.fund.model.Model_PO_Master;
import ph.com.guanzongroup.cas.fund.model.Model_Particular;
import ph.com.guanzongroup.cas.fund.model.Model_Payee;
import ph.com.guanzongroup.cas.fund.model.Model_Payment_Request_Detail;
import ph.com.guanzongroup.cas.fund.model.Model_Payment_Request_Master;
import ph.com.guanzongroup.cas.fund.model.Model_Recurring_Expense;
import ph.com.guanzongroup.cas.fund.model.Model_Recurring_Expense_Payment_Monitor;
import ph.com.guanzongroup.cas.fund.model.Model_Recurring_Expense_Schedule;
import ph.com.guanzongroup.cas.fund.model.Model_Recurring_Issuance;

/**
 * Creates the cas-fund models (same names as cas-cashflow's CashflowModels).
 * Each call gives a new model: CashflowModels kept one per factory, so two
 * callers of the same factory shared one record.
 */
public class FundModels {

    private final GRiderCAS poGRider;

    public FundModels(GRiderCAS foGRider) {
        poGRider = foGRider;
    }

    public Model_Payee Payee() {
        return init(new Model_Payee(), "Model_Payee", "Payee");
    }

    public Model_Particular Particular() {
        return init(new Model_Particular(), "Model_Particular", "Particular");
    }

    public Model_Payment_Request_Master PaymentRequestMaster() {
        return init(new Model_Payment_Request_Master(), "Model_Payment_Request_Master", "Payment_Request_Master");
    }

    public Model_Payment_Request_Detail PaymentRequestDetail() {
        return init(new Model_Payment_Request_Detail(), "Model_Payment_Request_Detail", "Payment_Request_Detail");
    }

    public Model_Recurring_Issuance Recurring_Issuance() {
        return init(new Model_Recurring_Issuance(), "Model_Recurring_Issuance", "Recurring_Issuance");
    }

    public Model_Recurring_Expense Recurring_Expense() {
        return init(new Model_Recurring_Expense(), "Model_Recurring_Expense", "Recurring_Expense");
    }

    public Model_Recurring_Expense_Schedule Recurring_Expense_Schedule() {
        return init(new Model_Recurring_Expense_Schedule(), "Model_Recurring_Expense_Schedule", "Recurring_Expense_Schedule");
    }

    public Model_Recurring_Expense_Payment_Monitor Recurring_Expense_Payment_Monitor() {
        return init(new Model_Recurring_Expense_Payment_Monitor(), "Model_Recurring_Expense_Payment_Monitor", "Recurring_Expense_Payment_Monitor");
    }

    public Model_Journal_Master Journal_Master() {
        return init(new Model_Journal_Master(), "Model_Journal_Master", "Journal_Master");
    }

    public Model_Journal_Detail Journal_Detail() {
        return init(new Model_Journal_Detail(), "Model_Journal_Detail", "Journal_Detail");
    }

    public Model_Cache_Payable_Master Cache_Payable_Master() {
        return init(new Model_Cache_Payable_Master(), "Model_Cache_Payable_Master", "Cache_Payable_Master");
    }

    public Model_Cache_Payable_Detail Cache_Payable_Detail() {
        return init(new Model_Cache_Payable_Detail(), "Model_Cache_Payable_Detail", "Cache_Payable_Detail");
    }

    /** A purchase order, read only (see {@link Model_PO_Master}). */
    public Model_PO_Master PurchaseOrderMaster() {
        return init(new Model_PO_Master(), "Model_PO_Master", "PO_Master");
    }

    private <T extends Model> T init(T foModel, String fsXML, String fsTable) {
        if (poGRider == null) {
            System.err.println("FundModels." + fsTable + ": Application driver is not set.");
            return null;
        }
        foModel.setApplicationDriver(poGRider);
        foModel.setXML(fsXML);
        foModel.setTableName(fsTable);
        foModel.initialize();
        return foModel;
    }
}
