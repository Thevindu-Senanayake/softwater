package com.softwater.billing.calc;

import com.softwater.platform.api.money.Money;

import java.time.Instant;

public record PreviousBill(Money dueAmount, Instant createdAt) {
}
