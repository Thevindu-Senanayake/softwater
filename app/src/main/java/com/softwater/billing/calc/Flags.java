package com.softwater.billing.calc;

public record Flags(
        boolean q1EarlyReturn,
        boolean q2LegacyEndDate,
        boolean q3LegacyPeriod,
        boolean q4ReconnectIncludesCanceled,
        boolean q5NewConnectionLastWins,
        boolean q6SelectorNoStatusCheck,
        boolean q7ReverseAlwaysCanceled,
        boolean q8FixedAccountAliases,
        boolean q10PreviousBillWins,
        boolean q11AgentSubscriptionCheck) {

    public static Flags defaults() {
        return new Flags(true, true, true, true, true, true, true, true, true, true);
    }
}
