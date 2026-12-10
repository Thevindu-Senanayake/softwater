package com.softwater.billing.calc;

import com.softwater.customers.api.ChargePlanQuery.ReconnectFeeView;
import com.softwater.customers.api.ConnectionDetail;
import com.softwater.ledger.api.BalanceQuery.MigratedBalance;
import com.softwater.ledger.api.BalanceQuery.OutstandingPoint;
import com.softwater.platform.api.installment.InstallmentSource;
import com.softwater.platform.api.money.Money;
import com.softwater.platform.api.time.OperationPeriod;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record BillingSnapshot(
        UUID orgId,
        UUID billId,
        String billCode,
        UUID createdBy,
        ConnectionDetail connection,
        OperationPeriod period,
        LocalDate dateToPrint,
        LocalDate todayForLegacyDates,
        Optional<OutstandingPoint> outstanding,
        Optional<PreviousBill> previousClosedBill,
        Optional<MigratedBalance> migratedBalance,
        List<ScheduledReceipt> scheduledReceipts,
        List<ScheduledAdjustment> scheduledAdjustments,
        List<ReconnectFeeView> reconnects,
        List<InstallmentSource> sources,
        Money discount,
        SpecialNotes notes,
        Flags flags) {

    public BillingSnapshot {
        scheduledReceipts = List.copyOf(scheduledReceipts);
        scheduledAdjustments = List.copyOf(scheduledAdjustments);
        reconnects = List.copyOf(reconnects);
        sources = List.copyOf(sources);
    }
}
