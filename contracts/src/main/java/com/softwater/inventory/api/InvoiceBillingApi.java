package com.softwater.inventory.api;

import com.softwater.platform.api.installment.InstallmentSource;
import com.softwater.platform.api.installment.InstallmentType;
import com.softwater.platform.api.installment.PostedInstallment;
import com.softwater.platform.api.money.Money;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Billing-facing side of invoice installments (D-003). Inventory selects nothing and posts nothing at bill time:
 * billing runs InstallmentSelector (04 R9) over loadScheduled() and posts the ledger entry. markPosted/unpostByBills run
 * in the caller's transaction (MANDATORY).
 */
public interface InvoiceBillingApi {
    record PendingInstallment(UUID id, Money amount, InstallmentType type) {
    }

    /** Unsettled invoices (posted_amount below net_amount) of the connections with all installments; kind MATERIAL_ISSUE. */
    List<InstallmentSource> loadScheduled(UUID orgId, Collection<String> connectionIds);

    /** Sets installments POSTED with postedAt/billId/runId and adds amounts to invoice.posted_amount. */
    void markPosted(UUID orgId, UUID runId, Instant postedAt, List<PostedInstallment> installments);

    /** Back to SCHEDULE; invoice.posted_amount reduced. */
    void unpostByBills(UUID orgId, Collection<UUID> billIds);

    /** v1 getTotalLendingAmount (R-INV-24). maintenance: true = complaint invoices only, false = non-complaint, null = both. */
    Money totalPendingAmount(UUID orgId, String connectionId, Boolean maintenance);

    /** v1 SuperInstallmentService.addToBill (R-INV-23): INSTALLMENT_NOT_SCHEDULED / INSTALLMENT_ALREADY_ADDED. */
    void addInstallmentToBill(UUID orgId, UUID installmentId, UUID actor);

    /** v1 invoice.service.ts:67 count(orgId, connectionId): all invoices of the connection, no status filter (D-078). */
    long invoiceCount(UUID orgId, String connectionId);
}
