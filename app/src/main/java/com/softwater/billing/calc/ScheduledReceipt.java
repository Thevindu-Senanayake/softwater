package com.softwater.billing.calc;

import com.softwater.platform.api.money.Money;

import java.time.Instant;
import java.util.UUID;

public record ScheduledReceipt(UUID id, Money amount, Instant createdAt) {
}
