package com.softwater.billing.calc;

import com.softwater.platform.api.time.OperationPeriod;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PeriodResolverTest {
    @ParameterizedTest
    @CsvSource({"2026-11-18, 10, 2026, 11", "2027-01-03, 0, 2027, 1"})
    @Tag("C01")
    void period_inputEqualsCurrentMonth(LocalDate today, int input0, int expectedYear, int expectedMonth) {
        var period = PeriodResolver.resolve(null, input0, today, Flags.defaults());

        assertThat(period).isEqualTo(new OperationPeriod(expectedYear, expectedMonth));
    }

    @Test
    @Tag("C02")
    void period_inputBeforeCurrentMonth() {
        var period = PeriodResolver.resolve(null, 9, LocalDate.of(2026, 11, 18), Flags.defaults());

        assertThat(period).isEqualTo(new OperationPeriod(2026, 10));
    }

    @Test
    @Tag("C03")
    void period_januaryTodayDecemberInput_previousYear() {
        var period = PeriodResolver.resolve(null, 11, LocalDate.of(2027, 1, 3), Flags.defaults());

        assertThat(period).isEqualTo(new OperationPeriod(2026, 12));
    }

    @Test
    @Tag("C04")
    void period_marchTodayInput11_legacyQuirk() {
        var period = PeriodResolver.resolve(null, 11, LocalDate.of(2026, 3, 10), Flags.defaults());

        assertThat(period).isEqualTo(new OperationPeriod(2026, 12));
    }

    @Test
    @Tag("C05")
    void period_explicitYearMonthOverrides() {
        var period = PeriodResolver.resolve(2024, 12, LocalDate.of(2027, 1, 3), Flags.defaults());

        assertThat(period).isEqualTo(new OperationPeriod(2024, 12));
    }

    @ParameterizedTest
    @CsvSource({
            "2026-03-10, 11, 2025, 12",
            "2027-01-03, 11, 2026, 12",
            "2026-11-18, 2, 2026, 3",
            "2026-11-18, 10, 2026, 11"
    })
    @Tag("C04b")
    void period_flagOff_usesMostRecentInputMonth(LocalDate today, int input0, int expectedYear, int expectedMonth) {
        var flags = new Flags(true, true, false, true, true, true, true, true, true, true);
        var period = PeriodResolver.resolve(null, input0, today, flags);

        assertThat(period).isEqualTo(new OperationPeriod(expectedYear, expectedMonth));
    }
}
