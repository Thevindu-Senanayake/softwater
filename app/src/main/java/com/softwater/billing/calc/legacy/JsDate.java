package com.softwater.billing.calc.legacy;

import java.time.LocalDate;

record JsDate(LocalDate date) {
    JsDate(int year, int month0, int day) {
        this(normalize(year >= 0 && year <= 99 ? year + 1900 : year, month0, day));
    }

    JsDate setMonth(int month0) {
        return new JsDate(normalize(date.getYear(), month0, date.getDayOfMonth()));
    }

    int month0() {
        return date.getMonthValue() - 1;
    }

    private static LocalDate normalize(int year, int month0, int day) {
        return LocalDate.of(year, 1, 1).plusMonths(month0).plusDays(day - 1L);
    }
}
