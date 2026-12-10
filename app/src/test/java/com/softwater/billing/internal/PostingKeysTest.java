package com.softwater.billing.internal;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PostingKeysTest {

    private static final UUID ID = UUID.fromString("019ab7ab-8000-7000-8000-000000000001");

    @Test
    void formatsEachPostingKey() {
        assertAll(
                () -> assertEquals("BILL:" + ID, PostingKeys.bill(ID)),
                () -> assertEquals("READING:" + ID, PostingKeys.reading(ID)),
                () -> assertEquals("REVREAD:" + ID, PostingKeys.reverseReading(ID)),
                () -> assertEquals("REVBILL:" + ID, PostingKeys.reverseBill(ID)),
                () -> assertEquals("REC:" + ID, PostingKeys.receipt(ID)),
                () -> assertEquals("REVREC:" + ID, PostingKeys.reverseReceipt(ID)),
                () -> assertEquals("RECAGT:" + ID, PostingKeys.agentReceipt(ID)),
                () -> assertEquals("DEP:" + ID, PostingKeys.deposit(ID)),
                () -> assertEquals("DEPREF:" + ID, PostingKeys.depositRefund(ID)),
                () -> assertEquals("SUBREC:" + ID, PostingKeys.subscriptionReceipt(ID)),
                () -> assertEquals("SUBREF:" + ID, PostingKeys.subscriptionRefund(ID)),
                () -> assertEquals("VOU:" + ID, PostingKeys.voucher(ID)),
                () -> assertEquals("SUPVOU:" + ID, PostingKeys.supplierVoucher(ID)),
                () -> assertEquals("SUPREF:" + ID, PostingKeys.supplierRefund(ID)),
                () -> assertEquals("IAT:" + ID, PostingKeys.cashTransfer(ID)),
                () -> assertEquals("INT:" + ID, PostingKeys.cashInterest(ID)),
                () -> assertEquals("INC:" + ID, PostingKeys.income(ID)),
                () -> assertEquals("FNVOU:" + ID, PostingKeys.fundVoucher(ID)),
                () -> assertEquals("UNREC:" + ID, PostingKeys.unrecognizedSettlement(ID)),
                () -> assertEquals("MIBAL:" + "REF-17", PostingKeys.balanceMigrator("REF-17")),
                () -> assertEquals("PLAN:LOAN:" + ID, PostingKeys.loan(ID)),
                () -> assertEquals("PLAN:FUND:" + ID, PostingKeys.fund(ID)),
                () -> assertEquals("PLAN:RECOVERY:" + ID, PostingKeys.recovery(ID)),
                () -> assertEquals("PLAN:CONCESSION:" + ID, PostingKeys.concession(ID)),
                () -> assertEquals("PLAN:NEWCONN:" + "NC-17", PostingKeys.newConnection("NC-17")),
                () -> assertEquals("PLAN:RECONNECT:" + "RECON-17", PostingKeys.reconnect("RECON-17")),
                () -> assertEquals("OPENING:" + ID, PostingKeys.opening(ID)));
    }

    @Test
    void prefixesReversalsWithoutChangingTheOriginalKey() {
        assertAll(
                () -> assertEquals("REVBILL:" + ID, PostingKeys.reversal(PostingKeys.bill(ID))),
                () -> assertEquals("REVREC:" + ID, PostingKeys.reversal(PostingKeys.receipt(ID))),
                () -> assertEquals("REVRECAGT:" + ID, PostingKeys.reversal(PostingKeys.agentReceipt(ID))),
                () -> assertEquals("REVMIBAL:REF-17", PostingKeys.reversal(PostingKeys.balanceMigrator("REF-17"))),
                () -> assertEquals("REVPLAN:NEWCONN:NC-17", PostingKeys.reversal(PostingKeys.newConnection("NC-17"))),
                () -> assertEquals("REVOPENING:" + ID, PostingKeys.reversal(PostingKeys.opening(ID))));
    }
}
