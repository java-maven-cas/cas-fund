package ph.com.guanzongroup.cas.fund.utility;

import java.text.DecimalFormat;

/** The amount formatting PaymentRequest used from cas-cashflow's CustomCommonUtil (same results). */
public final class Amounts {

    private Amounts() {
    }

    /** "#,##0.0000" when fbIs4Decimal, else "#,##0.00"; null or not a number gives zero in that format. */
    public static String setIntegerValueToDecimalFormat(Object foObject, boolean fbIs4Decimal) {
        DecimalFormat loFormat = new DecimalFormat(fbIs4Decimal ? "#,##0.0000" : "#,##0.00");
        if (foObject != null) {
            try {
                return loFormat.format(Double.parseDouble(String.valueOf(foObject)));
            } catch (NumberFormatException e) {
                System.err.println("Error: Invalid number format for input - " + foObject);
            }
        }
        return fbIs4Decimal ? "0.0000" : "0.00";
    }
}
