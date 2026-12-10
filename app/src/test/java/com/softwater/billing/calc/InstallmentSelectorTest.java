package com.softwater.billing.calc;

import com.softwater.platform.api.installment.InstallmentLine;
import com.softwater.platform.api.installment.InstallmentSource;
import com.softwater.platform.api.installment.InstallmentType;
import com.softwater.platform.api.installment.PostedStatus;
import com.softwater.platform.api.money.Money;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static com.softwater.platform.api.installment.InstallmentKind.LOAN;
import static com.softwater.platform.api.installment.InstallmentType.DOCUMENT_CHARGE;
import static com.softwater.platform.api.installment.InstallmentType.DOWN_PAYMENT;
import static com.softwater.platform.api.installment.InstallmentType.INSTALLMENT;
import static com.softwater.platform.api.installment.InstallmentType.SERVICE_CHARGE;
import static com.softwater.platform.api.installment.PostedStatus.CANCELED;
import static com.softwater.platform.api.installment.PostedStatus.POSTED;
import static com.softwater.platform.api.installment.PostedStatus.SCHEDULE;
import static org.assertj.core.api.Assertions.assertThat;

class InstallmentSelectorTest {

    @Test
    void installments_no0_firstScheduledOnly() {
        var downPayment = line(0, DOWN_PAYMENT, POSTED, false);
        var first = line(1, INSTALLMENT, SCHEDULE, false);
        var second = line(2, INSTALLMENT, SCHEDULE, false);
        assertThat(InstallmentSelector.select(loan(second, downPayment, first), Flags.defaults()))
                .containsExactly(first);
    }

    @Test
    void installments_0AndDown_postsFeeTypesThenStops() {
        var downPayment = line(0, DOWN_PAYMENT, SCHEDULE, false);
        var service = line(1, SERVICE_CHARGE, SCHEDULE, false);
        var postedFee = line(2, DOCUMENT_CHARGE, POSTED, false);
        var document = line(3, DOCUMENT_CHARGE, SCHEDULE, false);
        var monthly = line(4, INSTALLMENT, SCHEDULE, false);
        var lateFee = line(5, SERVICE_CHARGE, SCHEDULE, false);
        assertThat(InstallmentSelector.select(
                loan(lateFee, document, monthly, postedFee, service, downPayment), Flags.defaults()))
                .containsExactly(downPayment, service, document);
    }

    @Test
    void installments_0NoDown_postsFirstNonFeeEvenIfPosted_Q6() {
        var fee = line(0, SERVICE_CHARGE, SCHEDULE, false);
        var posted = line(1, INSTALLMENT, POSTED, false);
        var scheduled = line(2, INSTALLMENT, SCHEDULE, false);
        assertThat(InstallmentSelector.select(loan(scheduled, posted, fee), Flags.defaults()))
                .containsExactly(fee, posted);
    }

    @Test
    void installments_0NoDown_checksFirstNonFeeStatus_Q6Off() {
        var fee = line(0, SERVICE_CHARGE, SCHEDULE, false);
        var posted = line(1, INSTALLMENT, POSTED, false);
        var scheduled = line(2, INSTALLMENT, SCHEDULE, false);
        var flags = new Flags(true, true, true, true, true, false, true, true, true, true);
        assertThat(InstallmentSelector.select(loan(scheduled, posted, fee), flags))
                .containsExactly(fee);
        assertThat(InstallmentSelector.select(loan(scheduled, fee), flags))
                .containsExactly(fee, scheduled);
    }

    @Test
    void installments_addToBill_postsExtra() {
        var downPayment = line(0, DOWN_PAYMENT, SCHEDULE, true);
        var monthly = line(1, INSTALLMENT, SCHEDULE, false);
        var extra = line(2, INSTALLMENT, SCHEDULE, true);
        var canceled = line(3, INSTALLMENT, CANCELED, true);
        assertThat(InstallmentSelector.select(loan(extra, downPayment, canceled, monthly), Flags.defaults()))
                .containsExactly(downPayment, extra);
    }

    @Test
    void installments_allPosted_nothing() {
        var downPayment = line(0, DOWN_PAYMENT, POSTED, false);
        var monthly = line(1, INSTALLMENT, POSTED, true);
        assertThat(InstallmentSelector.select(loan(downPayment, monthly), Flags.defaults())).isEmpty();
    }

    @Test
    void e5_loanSelectionAcrossRuns() {
        var downPayment = new InstallmentLine(UUID.randomUUID(), 0, DOWN_PAYMENT, Money.of("500"), SCHEDULE, false);
        var first = line(1, INSTALLMENT, SCHEDULE, false);
        var second = line(2, INSTALLMENT, SCHEDULE, false);
        var postedDownPayment = new InstallmentLine(
                downPayment.id(), 0, DOWN_PAYMENT, downPayment.amount(), POSTED, false);
        var extraSecond = new InstallmentLine(second.id(), 2, INSTALLMENT, second.amount(), SCHEDULE, true);
        var flags = Flags.defaults();

        assertThat(InstallmentSelector.select(loan(downPayment, first, second), flags))
                .extracting(InstallmentLine::amount).containsExactly(Money.of("500"));
        assertThat(InstallmentSelector.select(loan(postedDownPayment, first, second), flags))
                .extracting(InstallmentLine::amount).containsExactly(Money.of("300"));
        assertThat(Money.sum(InstallmentSelector.select(loan(downPayment, first, extraSecond), flags)
                .stream().map(InstallmentLine::amount).toList())).isEqualTo(Money.of("800"));
    }

    private static InstallmentSource loan(InstallmentLine... lines) {
        return new InstallmentSource(LOAN, UUID.randomUUID(), "LOAN-1", "CONN-1",
                Money.ZERO, Money.ZERO, null, Money.ZERO, List.of(lines));
    }

    private static InstallmentLine line(int number, InstallmentType type, PostedStatus status, boolean addToBill) {
        return new InstallmentLine(UUID.randomUUID(), number, type, Money.of("300"), status, addToBill);
    }
}
