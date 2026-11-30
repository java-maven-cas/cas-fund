-- cas-fund: a PRF made from a PO shows the PO's attachments without copying the files.
-- Review first, then run on the test database, then production.
-- The file and its Transaction_Attachment row stay the PO's (sSourceCd 'POxx', sSourceNo = PO number);
-- the PRF ('PRFx' + PRF number) keeps only the link to that row.

CREATE TABLE IF NOT EXISTS Transaction_Attachment_Link (
    sSourceCd VARCHAR(10) NOT NULL COMMENT 'transaction that shows the file (PRFx)',
    sSourceNo VARCHAR(20) NOT NULL COMMENT 'its transaction number',
    sAttachNo VARCHAR(20) NOT NULL COMMENT 'Transaction_Attachment.sTransNox of the file (owned by the PO)',
    cRecdStat CHAR(1) NOT NULL DEFAULT '1' COMMENT '1 linked, 0 removed from the PRF',
    sModified VARCHAR(64) NULL,
    dModified DATETIME NULL,
    PRIMARY KEY (sSourceCd, sSourceNo, sAttachNo),
    KEY idx_attachment (sAttachNo)
);

-- Optional, PRFs saved before this change (they hold copies of the PO's rows whose files were never
-- uploaded under the PRF). Run the SELECT first; only when its rows look right, run the INSERT and UPDATE.
--
-- SELECT p.sTransNox xPRF, p.sSourceNo xPO, a.sTransNox xCopy, a.sFileName, o.sTransNox xPOFile
--   FROM Payment_Request_Master p
--     JOIN Transaction_Attachment a ON a.sSourceCd = 'PRFx' AND a.sSourceNo = p.sTransNox AND a.cRecdStat = '1'
--     JOIN Transaction_Attachment o ON o.sSourceCd = 'POxx' AND o.sSourceNo = p.sSourceNo AND o.sFileName = a.sFileName
--  WHERE p.sSourceCd = 'POxx';
--
-- INSERT IGNORE INTO Transaction_Attachment_Link (sSourceCd, sSourceNo, sAttachNo, cRecdStat, dModified)
-- SELECT 'PRFx', p.sTransNox, o.sTransNox, '1', NOW()
--   FROM Payment_Request_Master p
--     JOIN Transaction_Attachment a ON a.sSourceCd = 'PRFx' AND a.sSourceNo = p.sTransNox AND a.cRecdStat = '1'
--     JOIN Transaction_Attachment o ON o.sSourceCd = 'POxx' AND o.sSourceNo = p.sSourceNo AND o.sFileName = a.sFileName
--  WHERE p.sSourceCd = 'POxx';
--
-- UPDATE Transaction_Attachment a
--     JOIN Payment_Request_Master p ON a.sSourceCd = 'PRFx' AND a.sSourceNo = p.sTransNox AND p.sSourceCd = 'POxx'
--     JOIN Transaction_Attachment o ON o.sSourceCd = 'POxx' AND o.sSourceNo = p.sSourceNo AND o.sFileName = a.sFileName
--    SET a.cRecdStat = '0';
