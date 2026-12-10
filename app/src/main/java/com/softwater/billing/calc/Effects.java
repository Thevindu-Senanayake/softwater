package com.softwater.billing.calc;

import com.softwater.customers.api.ChargePlanPosting.ReconnectPosting;
import com.softwater.platform.api.installment.PostedInstallment;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public record Effects(
        List<PostedInstallment> installments,
        Set<UUID> concessionIdsPosted,
        List<UUID> receiptIds,
        List<ReconnectPosting> reconnects,
        List<UUID> adjustmentIds) {

    public Effects {
        installments = List.copyOf(installments);
        concessionIdsPosted = Set.copyOf(concessionIdsPosted);
        receiptIds = List.copyOf(receiptIds);
        reconnects = List.copyOf(reconnects);
        adjustmentIds = List.copyOf(adjustmentIds);
    }
}
