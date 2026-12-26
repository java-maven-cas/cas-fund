package ph.com.guanzongroup.cas.fund.controller;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import org.json.simple.JSONObject;

/**
 * Links a transaction to attachments another transaction owns, without copying
 * the files (table Transaction_Attachment_Link, see
 * {@code cas-fund/docs/attachment-link.sql}).
 *
 * <p>
 * Used by the payment request: a PRF made from a PO shows the PO's attachments.
 * The file and its Transaction_Attachment row stay the PO's (source POxx + PO
 * number); the PRF keeps only the link (its source code + number and the
 * attachment's sTransNox).</p>
 */
public class AttachmentLinks {

    public static final String TABLE = "Transaction_Attachment_Link";

    private final GRiderCAS poGRider;

    public AttachmentLinks(GRiderCAS foGRider) {
        poGRider = foGRider;
    }

    /** The active links of a transaction: Transaction_Attachment.sTransNox values, in the order they were linked. */
    public List<String> linkedTo(String fsSourceCd, String fsSourceNo) throws SQLException {
        List<String> laLinks = new ArrayList<>();
        ResultSet loRS = poGRider.executeQuery("SELECT sAttachNo FROM " + TABLE
                + " WHERE sSourceCd = " + SQLUtil.toSQL(fsSourceCd)
                + " AND sSourceNo = " + SQLUtil.toSQL(fsSourceNo)
                + " AND cRecdStat = '1'"
                + " ORDER BY dModified, sAttachNo");
        try {
            while (loRS != null && loRS.next()) {
                laLinks.add(loRS.getString("sAttachNo"));
            }
        } finally {
            MiscUtil.close(loRS);
        }
        return laLinks;
    }

    /** Links (or links again) an attachment to a transaction. Runs inside the caller's database transaction. */
    public JSONObject link(String fsSourceCd, String fsSourceNo, String fsAttachNo, String fsBranchCd)
            throws SQLException, GuanzonException {
        String lsSQL = "INSERT INTO " + TABLE + " (sSourceCd, sSourceNo, sAttachNo, cRecdStat, sModified, dModified)"
                + " VALUES (" + SQLUtil.toSQL(fsSourceCd)
                + ", " + SQLUtil.toSQL(fsSourceNo)
                + ", " + SQLUtil.toSQL(fsAttachNo)
                + ", '1'"
                + ", " + SQLUtil.toSQL(poGRider.Encrypt(poGRider.getUserID()))
                + ", " + SQLUtil.toSQL(poGRider.getServerDate()) + ")"
                + " ON DUPLICATE KEY UPDATE cRecdStat = '1'"
                + ", sModified = VALUES(sModified)"
                + ", dModified = VALUES(dModified)";
        return write(lsSQL, fsBranchCd, "Unable to link attachment " + fsAttachNo + ".");
    }

    /** Ends a link (the attachment itself is not touched). Runs inside the caller's database transaction. */
    public JSONObject unlink(String fsSourceCd, String fsSourceNo, String fsAttachNo, String fsBranchCd)
            throws SQLException, GuanzonException {
        String lsSQL = "UPDATE " + TABLE + " SET cRecdStat = '0'"
                + ", sModified = " + SQLUtil.toSQL(poGRider.Encrypt(poGRider.getUserID()))
                + ", dModified = " + SQLUtil.toSQL(poGRider.getServerDate())
                + " WHERE sSourceCd = " + SQLUtil.toSQL(fsSourceCd)
                + " AND sSourceNo = " + SQLUtil.toSQL(fsSourceNo)
                + " AND sAttachNo = " + SQLUtil.toSQL(fsAttachNo);
        return write(lsSQL, fsBranchCd, "Unable to remove the link to attachment " + fsAttachNo + ".");
    }

    @SuppressWarnings("unchecked")
    private JSONObject write(String fsSQL, String fsBranchCd, String fsError) throws SQLException, GuanzonException {
        JSONObject loJSON = new JSONObject();
        if (poGRider.executeQuery(fsSQL, TABLE, fsBranchCd, "", "") <= 0L) {
            loJSON.put("result", "error");
            loJSON.put("message", fsError);
            return loJSON;
        }
        loJSON.put("result", "success");
        return loJSON;
    }
}
