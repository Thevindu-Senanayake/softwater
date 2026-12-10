package com.softwater.billing.internal;

import com.softwater.ledger.api.PostingPair;
import com.softwater.ledger.api.PostingPair.Leg;
import com.softwater.platform.api.money.Money;
import com.softwater.platform.api.time.OperationPeriod;

public final class Pairs {

    private Pairs() {
    }

    public static PostingPair transfer(Leg debit, Leg credit, Money amount, String referenceId, String remark) {
        return PostingPair.transfer(debit, credit, amount, referenceId, remark);
    }

    public static PostingPair withPeriod(PostingPair pair, OperationPeriod period) {
        return new PostingPair(
                pair.first().withPeriod(period.year(), period.month()),
                pair.second().withPeriod(period.year(), period.month()));
    }
}
