package com.softwater.customers.api;

import com.softwater.platform.api.installment.InstallmentSource;
import com.softwater.platform.api.installment.PostedStatus;
import com.softwater.platform.api.money.Money;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Data for billing's InstallmentSelector (D-003). Selection logic is NOT in customers. Returns every unsettled parent
 * (posted_amount below net_amount; concessions only APPROVED) of kinds NEW_CONNECTION, LOAN, FUND, CONCESSION, RECOVERY
 * with ALL their installments. Set-based: one statement per kind plus one for installments.
 */
public interface ChargePlanQuery {
    record ReconnectFeeView(UUID id, String code, Money amount, PostedStatus status) {
    }

    List<InstallmentSource> loadScheduled(UUID orgId, Collection<String> connectionIds);

    /** Reconnect fees with status SCHEDULE or CANCELED (v1 generateForBills quirk Q4), keyed by connection id; amounts summed per id list. */
    Map<String, List<ReconnectFeeView>> scheduledReconnectFees(UUID orgId, Collection<String> connectionIds);
}
