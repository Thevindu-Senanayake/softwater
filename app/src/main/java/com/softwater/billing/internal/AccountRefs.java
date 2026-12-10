package com.softwater.billing.internal;

import com.softwater.identity.api.CashAccountQuery.CashAccountView;
import com.softwater.ledger.api.AccountRef;
import com.softwater.ledger.api.AccountType;
import com.softwater.ledger.api.FixedAccount;

public final class AccountRefs {

    private AccountRefs() {
    }

    public static AccountRef connection(String id, String name) {
        return AccountRef.connection(id, name);
    }

    public static AccountRef lendingLeg(String id, String name) {
        return AccountRef.connectionLending(id, name);
    }

    public static AccountRef cash(CashAccountView account) {
        var currentAssetType = account.currentAssetType();
        String subtype = currentAssetType == null ? null : currentAssetType.name();
        return AccountRef.typed(account.accountCode(), AccountType.ASSETS, account.name(), subtype);
    }

    public static AccountRef fixed(FixedAccount account) {
        return AccountRef.fixed(account);
    }
}
