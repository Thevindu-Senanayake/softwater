package com.softwater.billing.calc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuirkFlagsDefaultTest {

    @Test
    void defaultsEnableAllCalculatorQuirks() {
        Flags flags = Flags.defaults();
        assertAll(
                () -> assertTrue(flags.q1EarlyReturn(), "q1EarlyReturn"),
                () -> assertTrue(flags.q2LegacyEndDate(), "q2LegacyEndDate"),
                () -> assertTrue(flags.q3LegacyPeriod(), "q3LegacyPeriod"),
                () -> assertTrue(flags.q4ReconnectIncludesCanceled(), "q4ReconnectIncludesCanceled"),
                () -> assertTrue(flags.q5NewConnectionLastWins(), "q5NewConnectionLastWins"),
                () -> assertTrue(flags.q6SelectorNoStatusCheck(), "q6SelectorNoStatusCheck"),
                () -> assertTrue(flags.q7ReverseAlwaysCanceled(), "q7ReverseAlwaysCanceled"),
                () -> assertTrue(flags.q8FixedAccountAliases(), "q8FixedAccountAliases"),
                () -> assertTrue(flags.q10PreviousBillWins(), "q10PreviousBillWins"),
                () -> assertTrue(flags.q11AgentSubscriptionCheck(), "q11AgentSubscriptionCheck"));
    }
}
