package com.softwater.billing.internal;

import com.softwater.platform.api.money.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LedgerRemarksTest {

    private static final LocalDate BUSINESS_DATE = LocalDate.of(2026, 2, 3);

    @Test
    void combinesNoParts() {
        assertEquals("", LedgerRemarks.combine());
    }

    @Test
    void dropsAnEmptyPart() {
        assertEquals("", LedgerRemarks.combine(""));
    }

    @Test
    void dropsNullParts() {
        assertEquals("Receipt", LedgerRemarks.combine(null, "Receipt", null));
    }

    @Test
    void dropsWhitespaceOnlyParts() {
        assertEquals("Receipt", LedgerRemarks.combine(" \t\n", "Receipt"));
    }

    @Test
    void trimsPartsAndJoinsThemInOrder() {
        assertEquals("Receipt / Water bill / Paid", LedgerRemarks.combine(" Receipt ", "\tWater bill", "Paid\n"));
    }

    @Test
    void dropsZeroMoneyAndNumericZeros() {
        assertEquals("Receipt", LedgerRemarks.combine(Money.ZERO, 0, 0L, -0.0, BigInteger.ZERO,
                new BigDecimal("0.000"), "Receipt"));
    }

    @Test
    void keepsNonzeroNumbersAndMoneyWithItsScale() {
        assertEquals("3 / -0.50 / 1E-1000", LedgerRemarks.combine(3, Money.of("-0.5"), new BigDecimal("1E-1000")));
    }

    @Test
    void keepsZeroWhenItIsText() {
        assertEquals("0", LedgerRemarks.combine(" 0 "));
    }

    @Test
    void dropsFalseAndKeepsTrue() {
        assertEquals("true", LedgerRemarks.combine(false, true));
    }

    @Test
    void formatsChequeReference() {
        assertEquals("CHEQUE(0123)", LedgerRemarks.cheque("0123"));
    }

    @Test
    void dropsNullChequeReference() {
        assertEquals("", LedgerRemarks.cheque(null));
    }

    @Test
    void dropsBlankChequeReference() {
        assertEquals("", LedgerRemarks.cheque(" \t "));
    }

    @Test
    void formatsBareBusinessDate() {
        assertEquals("2026-02-03", LedgerRemarks.date(BUSINESS_DATE, null));
    }

    @Test
    void wrapsBusinessDateAndPreservesWrapperSpacing() {
        assertEquals("Payment Date (2026-02-03)", LedgerRemarks.date(BUSINESS_DATE, "Payment Date "));
    }

    @Test
    void formatsBareDateWithAnEmptyWrapper() {
        assertEquals("2026-02-03", LedgerRemarks.date(BUSINESS_DATE, ""));
    }

    @Test
    void dropsMissingDate() {
        assertEquals("", LedgerRemarks.date(null, "Payment Date"));
    }
}
