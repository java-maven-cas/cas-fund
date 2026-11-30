package ph.com.guanzongroup.cas.fund.ui;

import java.util.ArrayList;
import java.util.List;
import org.guanzon.appdriver.agent.screen.ScreenAction;
import org.guanzon.appdriver.agent.screen.ScreenEntry;
import org.guanzon.appdriver.agent.screen.ScreenProvider;

/**
 * The payment request (PRF) screens cas-app opens, by the integsys menu
 * objects (xxxSysMenuOthers.sObjectNm) of the screens they replace: entry,
 * confirmation, history and the PRF reports. They work on cas-fund's
 * PaymentRequest, so a PRF made from a PO shows the PO's attachments (links).
 */
public class FundScreens implements ScreenProvider {

    private static final String INTEGSYS = "ph.com.guanzongroup.integsys.views.";
    private static final String FXML = "/ph/com/guanzongroup/cas/fund/ui/";

    //the buttons user access can allow or deny; each screen hides the denied ones with
    //ScreenAccess in initialize(). Keep the keys the same in both places.
    static final ScreenAction NEW = ScreenAction.of("NEW", "New");
    static final ScreenAction UPDATE = ScreenAction.of("UPDATE", "Update");
    static final ScreenAction CONFIRM = ScreenAction.of("CONFIRM", "Confirm");
    static final ScreenAction RETURN = ScreenAction.of("RETURN", "Return");
    static final ScreenAction VOID = ScreenAction.of("VOID", "Void");
    static final ScreenAction ATTACH = ScreenAction.of("ATTACH", "Add / remove attachments");

    @Override
    public String getModule() {
        return "cas-fund";
    }

    @Override
    public List<ScreenEntry> getScreens() {
        List<ScreenEntry> laScreens = new ArrayList<>();
        laScreens.add(ScreenEntry.of(PaymentRequest_EntryController.class,
                FXML + "PaymentRequest_Entry.fxml", INTEGSYS + "PaymentRequest_EntryController")
                .withActions(NEW, UPDATE, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(PaymentRequest_ConfirmationController.class,
                FXML + "PaymentRequest_Confirmation.fxml", INTEGSYS + "PaymentRequest_ConfirmationController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(PaymentRequest_HistoryController.class,
                FXML + "PaymentRequest_History.fxml", INTEGSYS + "PaymentRequest_HistoryController"));
        laScreens.add(ScreenEntry.of(PaymentRequestReportsController.class,
                FXML + "PaymentRequestReports.fxml", INTEGSYS + "PaymentRequestReportsController"));
        return laScreens;
    }
}
