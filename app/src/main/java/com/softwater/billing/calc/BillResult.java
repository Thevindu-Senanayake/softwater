package com.softwater.billing.calc;

import com.softwater.ledger.api.PostingPair;

import java.util.List;

public record BillResult(Bill bill, List<PostingPair> pairs, Effects effects) {

    public BillResult {
        pairs = List.copyOf(pairs);
    }
}
