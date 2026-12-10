package com.softwater.billing.calc;

import com.softwater.platform.api.installment.InstallmentKind;
import com.softwater.platform.api.installment.InstallmentLine;
import com.softwater.platform.api.installment.InstallmentSource;
import com.softwater.platform.api.installment.InstallmentType;
import com.softwater.platform.api.installment.PostedStatus;
import com.softwater.platform.api.money.Money;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BillCalculatorPropertiesTest {

    @Property(tries = 1000)
    void p3(@ForAll InstallmentKind kind, @ForAll("installments") List<InstallmentLine> installments) {
        var source = new InstallmentSource(kind, new UUID(0, 0), "PLAN-1", "CONN-1",
                Money.ZERO, Money.ZERO, null, Money.ZERO, installments);
        var flags = new Flags(true, true, true, true, true, false, true, true, true, true);

        assertThat(InstallmentSelector.select(source, flags))
                .allMatch(line -> line.status() == PostedStatus.SCHEDULE);
    }

    @Provide
    Arbitrary<List<InstallmentLine>> installments() {
        return Combinators.combine(
                        Arbitraries.integers().between(0, 10),
                        Arbitraries.of(InstallmentType.values()),
                        Arbitraries.of(PostedStatus.values()),
                        Arbitraries.of(false, true))
                .as((number, type, status, addToBill) ->
                        new InstallmentLine(new UUID(0, number), number, type, Money.of("100"), status, addToBill))
                .list().ofMaxSize(20);
    }
}
