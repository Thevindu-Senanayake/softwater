package com.softwater.billing.calc;

import com.softwater.billing.calc.legacy.LegacyEndDate;
import com.softwater.platform.api.time.OperationPeriod;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyEndDateTest {
    @Test
    @Tag("C06")
    void legacyEndDate_sundayFallsInPreviousMonth() {
        var end = new LegacyEndDate(LocalDate.of(2026, 11, 1), 11, new OperationPeriod(2026, 12), Flags.defaults());

        assertThat(end.date()).isEqualTo(LocalDate.of(2026, 10, 31));
        assertThat(end.year()).isEqualTo(2026);
        assertThat(end.month0()).isEqualTo(9);
    }

    @Test
    @Tag("C07")
    void legacyEndDate_wednesdayDiff1_oct3() {
        var end = new LegacyEndDate(LocalDate.of(2026, 11, 18), 10, new OperationPeriod(2026, 11), Flags.defaults());

        assertThat(end.date()).isEqualTo(LocalDate.of(2026, 10, 3));
    }

    @Test
    @Tag("C08")
    void legacyEndDate_marchOverflowRollsForward() {
        var end = new LegacyEndDate(LocalDate.of(2026, 5, 31), 3, new OperationPeriod(2026, 4), Flags.defaults());

        assertThat(end.date()).isEqualTo(LocalDate.of(2026, 3, 2));
    }

    @Test
    @Tag("C06b")
    void legacyEndDate_flagOff_lastDayOfOperationMonth() {
        var flags = new Flags(true, false, true, true, true, true, true, true, true, true);
        var end = new LegacyEndDate(LocalDate.of(2028, 3, 5), 1, new OperationPeriod(2028, 2), flags);

        assertThat(end.date()).isEqualTo(LocalDate.of(2028, 2, 29));
    }
}
