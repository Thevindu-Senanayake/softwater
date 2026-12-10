package com.softwater.billing.calc;

import com.softwater.platform.api.time.FinancialPeriods;
import com.softwater.platform.api.time.OperationPeriod;

import java.time.LocalDate;

public final class PeriodResolver {
    private PeriodResolver() {
    }

    /** The client supplies a zero-based month when the operation year is absent. */
    public static OperationPeriod resolve(Integer operationYear, int operationMonth, LocalDate today, Flags flags) {
        if (operationYear != null) {
            return new OperationPeriod(operationYear, operationMonth);
        }
        if (flags.q3LegacyPeriod()) {
            return FinancialPeriods.fromOperationMonth(operationMonth, today);
        }
        int month = operationMonth + 1;
        int year = month <= today.getMonthValue() ? today.getYear() : today.getYear() - 1;
        return new OperationPeriod(year, month);
    }
}
