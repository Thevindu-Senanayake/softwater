package com.softwater.billing.internal;

import com.softwater.platform.api.money.Money;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.StringJoiner;

public final class LedgerRemarks {

    private LedgerRemarks() {
    }

    public static String combine(Object... values) {
        StringJoiner remark = new StringJoiner(" / ");
        if (values == null) {
            return remark.toString();
        }

        for (Object value : values) {
            switch (value) {
                case null -> { }
                case String part -> {
                    String trimmed = part.strip();
                    if (!trimmed.isEmpty()) {
                        remark.add(trimmed);
                    }
                }
                case Boolean flag -> {
                    if (flag) {
                        remark.add(flag.toString());
                    }
                }
                case Money amount -> {
                    if (!amount.isZero()) {
                        remark.add(amount.toPlainString());
                    }
                }
                case Number number -> {
                    if (isNonzero(number)) {
                        remark.add(number.toString());
                    }
                }
                default -> remark.add(value.toString());
            }
        }
        return remark.toString();
    }

    private static boolean isNonzero(Number number) {
        return switch (number) {
            case BigDecimal decimal -> decimal.signum() != 0;
            case BigInteger integer -> integer.signum() != 0;
            default -> number.doubleValue() != 0 && !Double.isNaN(number.doubleValue());
        };
    }

    public static String cheque(String ref) {
        return ref == null || ref.isBlank() ? "" : "CHEQUE(" + ref + ")";
    }

    public static String date(LocalDate date, String wrapper) {
        if (date == null) {
            return "";
        }
        return wrapper == null || wrapper.isEmpty() ? date.toString() : wrapper + "(" + date + ")";
    }
}
