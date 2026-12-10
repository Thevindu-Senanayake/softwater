package com.softwater.billing.calc;

import com.softwater.ledger.api.AccountRef;
import com.softwater.ledger.api.PostingPair;
import com.softwater.ledger.api.PostingPair.Leg;
import com.softwater.platform.api.installment.InstallmentKind;
import com.softwater.platform.api.installment.PostedInstallment;
import com.softwater.platform.api.installment.PostedStatus;
import com.softwater.platform.api.money.Money;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

final class InstallmentPostingRules {

    private InstallmentPostingRules() {
    }

    static Result calculate(BillingSnapshot snapshot) {
        var totals = new EnumMap<InstallmentKind, Money>(InstallmentKind.class);
        var pairs = new ArrayList<PostingPair>();
        var installments = new ArrayList<PostedInstallment>();
        var concessionIdsPosted = new HashSet<UUID>();
        Money billAdjustmentDelta = Money.ZERO;
        var period = snapshot.period();
        var flags = snapshot.flags();

        for (var source : snapshot.sources()) {
            InstallmentKind kind = source.kind();
            Money parentTotal = Money.ZERO;
            String connectionId = source.connectionId();
            // The v1 connection getName() used by installment postings returns the connection ID.
            var debit = Leg.normal(AccountRef.connection(connectionId, connectionId));
            var credit = Leg.lending(AccountRef.connectionLending(connectionId, connectionId));
            for (var line : InstallmentSelector.select(source, flags)) {
                String remark = remarkPrefix(kind) + " (" + line.type() + ")";
                var pair = PostingPair.transfer(debit, credit, line.amount(), source.parentCode(), remark);
                pairs.add(new PostingPair(pair.first().withPeriod(period.year(), period.month()),
                        pair.second().withPeriod(period.year(), period.month())));
                installments.add(new PostedInstallment(kind, source.parentId(), source.parentCode(), connectionId,
                        line.id(), line.type(), line.number(), line.amount(), snapshot.billId()));
                parentTotal = parentTotal.plus(line.amount());
            }

            if (kind == InstallmentKind.NEW_CONNECTION && flags.q5NewConnectionLastWins()) {
                totals.put(kind, parentTotal);
            } else {
                totals.merge(kind, parentTotal, Money::plus);
            }
            if (kind == InstallmentKind.CONCESSION && source.parentStatus() == PostedStatus.SCHEDULE) {
                billAdjustmentDelta = billAdjustmentDelta.minus(source.parentAdjustmentAmount());
                concessionIdsPosted.add(source.parentId());
            }
        }

        return new Result(
                totals.getOrDefault(InstallmentKind.LOAN, Money.ZERO),
                totals.getOrDefault(InstallmentKind.FUND, Money.ZERO),
                totals.getOrDefault(InstallmentKind.CONCESSION, Money.ZERO),
                totals.getOrDefault(InstallmentKind.RECOVERY, Money.ZERO),
                totals.getOrDefault(InstallmentKind.MATERIAL_ISSUE, Money.ZERO),
                totals.getOrDefault(InstallmentKind.NEW_CONNECTION, Money.ZERO),
                billAdjustmentDelta, pairs, installments, concessionIdsPosted);
    }

    private static String remarkPrefix(InstallmentKind kind) {
        return switch (kind) {
            case LOAN -> "Loan Installment";
            case FUND -> "Funding Installment";
            case CONCESSION -> "Concession Installment";
            case RECOVERY -> "Recovery Installment";
            case NEW_CONNECTION -> "New Connection Installment";
            case MATERIAL_ISSUE -> "Material Issue Installment";
        };
    }

    record Result(Money totalLoanAmount, Money totalFundAmount, Money totalConcessionAmount,
                  Money recoveryAmount, Money invoiceAmount, Money newConnectionAmount, Money billAdjustmentDelta,
                  List<PostingPair> pairs, List<PostedInstallment> installments, Set<UUID> concessionIdsPosted) {

        Result {
            pairs = List.copyOf(pairs);
            installments = List.copyOf(installments);
            concessionIdsPosted = Set.copyOf(concessionIdsPosted);
        }
    }
}
