package ph.com.guanzongroup.cas.fund.status;

/** PO_Master.cTranStat codes the payment request checks (same values as cas-po's PurchaseOrderStatus). */
public final class PurchaseOrderStatus {

    /** The PO's transaction source code (cas-inv / cas-invx InvTransCons.PURCHASE_ORDER). */
    public static final String SOURCE_CODE = "POxx";

    public static final String OPEN = "0";
    public static final String CONFIRMED = "1";
    public static final String CANCELLED = "3";
    public static final String VOID = "4";
    public static final String APPROVED = "5";
    public static final String POSTED = "6";
    public static final String RETURNED = "9";

    private PurchaseOrderStatus() {
    }
}
