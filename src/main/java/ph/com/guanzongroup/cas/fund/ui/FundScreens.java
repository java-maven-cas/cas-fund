package ph.com.guanzongroup.cas.fund.ui;

import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenAction;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;

/**
 * The payment request (PRF) screens cas-app opens, by the integsys menu
 * objects (xxxSysMenuOthers.sObjectNm) of the screens they replace: entry,
 * confirmation, history and the PRF reports, and the Payee and Particular
 * files. They work on cas-fund's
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
    static final ScreenAction ACTIVATE = ScreenAction.of("ACTIVATE", "Activate / deactivate");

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
        //payee and particular files
        laScreens.add(ScreenEntry.of(PayeeController.class,
                FXML + "Payee.fxml", INTEGSYS + "PayeeController")
                .withActions(NEW, UPDATE, ACTIVATE));
        laScreens.add(ScreenEntry.of(ParticularController.class,
                FXML + "Particular.fxml", INTEGSYS + "ParticularController")
                .withActions(NEW, UPDATE, ACTIVATE));
        //TBJ parameter: the journal entry template of a transaction source (industry / category)
        laScreens.add(ScreenEntry.of(TBJ_ParameterController.class,
                FXML + "TBJ_Parameter.fxml", INTEGSYS + "TBJ_ParameterController")
                .withActions(NEW, UPDATE, CONFIRM, VOID));
        return laScreens;
    }
}
