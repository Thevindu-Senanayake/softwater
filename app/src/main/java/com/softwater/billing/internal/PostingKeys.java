package com.softwater.billing.internal;

import java.util.Objects;
import java.util.UUID;

public final class PostingKeys {

    private PostingKeys() {
    }

    public static String bill(UUID id) {
        return key("BILL", id);
    }

    public static String reading(UUID id) {
        return key("READING", id);
    }

    public static String reverseReading(UUID id) {
        return key("REVREAD", id);
    }

    public static String reverseBill(UUID id) {
        return key("REVBILL", id);
    }

    public static String receipt(UUID id) {
        return key("REC", id);
    }

    public static String reverseReceipt(UUID id) {
        return key("REVREC", id);
    }

    public static String agentReceipt(UUID id) {
        return key("RECAGT", id);
    }

    public static String deposit(UUID id) {
        return key("DEP", id);
    }

    public static String depositRefund(UUID id) {
        return key("DEPREF", id);
    }

    public static String subscriptionReceipt(UUID id) {
        return key("SUBREC", id);
    }

    public static String subscriptionRefund(UUID id) {
        return key("SUBREF", id);
    }

    public static String voucher(UUID id) {
        return key("VOU", id);
    }

    public static String supplierVoucher(UUID id) {
        return key("SUPVOU", id);
    }

    public static String supplierRefund(UUID id) {
        return key("SUPREF", id);
    }

    public static String cashTransfer(UUID id) {
        return key("IAT", id);
    }

    public static String cashInterest(UUID id) {
        return key("INT", id);
    }

    public static String income(UUID id) {
        return key("INC", id);
    }

    public static String fundVoucher(UUID id) {
        return key("FNVOU", id);
    }

    public static String unrecognizedSettlement(UUID id) {
        return key("UNREC", id);
    }

    public static String balanceMigrator(String referenceId) {
        return key("MIBAL", referenceId);
    }

    public static String loan(UUID id) {
        return key("PLAN:LOAN", id);
    }

    public static String fund(UUID id) {
        return key("PLAN:FUND", id);
    }

    public static String recovery(UUID id) {
        return key("PLAN:RECOVERY", id);
    }

    public static String concession(UUID id) {
        return key("PLAN:CONCESSION", id);
    }

    public static String newConnection(String paymentCode) {
        return key("PLAN:NEWCONN", paymentCode);
    }

    public static String reconnect(String reconnectCode) {
        return key("PLAN:RECONNECT", reconnectCode);
    }

    public static String opening(UUID id) {
        return key("OPENING", id);
    }

    public static String reversal(String postingKey) {
        return "REV" + Objects.requireNonNull(postingKey, "postingKey");
    }

    private static String key(String prefix, Object id) {
        return prefix + ":" + Objects.requireNonNull(id, "posting id");
    }
}
