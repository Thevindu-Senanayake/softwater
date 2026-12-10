package com.softwater.billing.calc.legacy;

import com.softwater.billing.calc.Flags;
import com.softwater.platform.api.time.FinancialPeriods;
import com.softwater.platform.api.time.OperationPeriod;

import java.time.LocalDate;

public record LegacyEndDate(LocalDate date) {
    public LegacyEndDate(LocalDate today, int input0, OperationPeriod operationPeriod, Flags flags) {
        this(flags.q2LegacyEndDate()
                ? legacyDate(today, input0)
                : FinancialPeriods.toYearMonth(operationPeriod).atEndOfMonth());
    }

    public int year() {
        return date.getYear();
    }

    public int month0() {
        return date.getMonthValue() - 1;
    }

    private static LocalDate legacyDate(LocalDate today, int input0) {
        int weekday0 = today.getDayOfWeek().getValue() % 7;
        int diff = Math.abs(input0 - today.getMonthValue());
        JsDate end = new JsDate(today.getYear(), today.getMonthValue() - 1, weekday0);
        return end.setMonth(end.month0() - diff).date();
    }
}
