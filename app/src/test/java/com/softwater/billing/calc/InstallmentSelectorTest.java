package com.softwater.billing.calc;

import com.softwater.ledger.api.AccountRef;
import com.softwater.ledger.api.PostingLine;
import com.softwater.platform.api.installment.InstallmentKind;
import com.softwater.platform.api.installment.InstallmentLine;
import com.softwater.platform.api.installment.InstallmentSource;
import com.softwater.platform.api.installment.InstallmentType;
import com.softwater.platform.api.installment.PostedInstallment;
import com.softwater.platform.api.installment.PostedStatus;
import com.softwater.platform.api.money.Money;
import com.softwater.platform.api.time.OperationPeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.softwater.platform.api.installment.InstallmentKind.CONCESSION;
import static com.softwater.platform.api.installment.InstallmentKind.FUND;
import static com.softwater.platform.api.installment.InstallmentKind.LOAN;
import static com.softwater.platform.api.installment.InstallmentKind.MATERIAL_ISSUE;
import static com.softwater.platform.api.installment.InstallmentKind.NEW_CONNECTION;
import static com.softwater.platform.api.installment.InstallmentKind.RECOVERY;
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

        assertThat(InstallmentPostingRules.calculate(snapshot(flags, loan(downPayment, first, second)))
                .totalLoanAmount()).isEqualTo(Money.of("500"));
        assertThat(InstallmentPostingRules.calculate(snapshot(flags, loan(postedDownPayment, first, second)))
                .totalLoanAmount()).isEqualTo(Money.of("300"));
        assertThat(InstallmentPostingRules.calculate(snapshot(flags, loan(downPayment, first, extraSecond)))
                .totalLoanAmount()).isEqualTo(Money.of("800"));
    }

    @Test
    void concession_firstPosting_reducesAdjustment() {
        var concession = concession(SCHEDULE, monthly(1, "100", SCHEDULE, false));
        var result = InstallmentPostingRules.calculate(snapshot(Flags.defaults(), concession));
        assertThat(result.totalConcessionAmount()).isEqualTo(Money.of("100"));
        assertThat(result.billAdjustmentDelta()).isEqualTo(Money.of("-200"));
        assertThat(result.concessionIdsPosted()).containsExactly(concession.parentId());
        assertThat(result.installments()).extracting(PostedInstallment::parentId).containsExactly(concession.parentId());
    }

    @Test
    void concession_secondPosting_noReduction() {
        var concession = concession(POSTED, monthly(1, "100", POSTED, false),
                monthly(2, "100", SCHEDULE, false));
        var result = InstallmentPostingRules.calculate(snapshot(Flags.defaults(), concession));
        assertThat(result.totalConcessionAmount()).isEqualTo(Money.of("100"));
        assertThat(result.billAdjustmentDelta()).isEqualTo(Money.ZERO);
        assertThat(result.concessionIdsPosted()).isEmpty();
        assertThat(result.installments()).extracting(PostedInstallment::number).containsExactly(2);
    }

    @Test
    void concession_scheduledParentWithoutSelectedLines_reducesAdjustment() {
        var concession = concession(SCHEDULE, monthly(1, "100", POSTED, false));
        var result = InstallmentPostingRules.calculate(snapshot(Flags.defaults(), concession));
        assertThat(result.totalConcessionAmount()).isEqualTo(Money.ZERO);
        assertThat(result.billAdjustmentDelta()).isEqualTo(Money.of("-200"));
        assertThat(result.concessionIdsPosted()).containsExactly(concession.parentId());
        assertThat(result.installments()).isEmpty();
        assertThat(result.pairs()).isEmpty();
    }

    @Test
    void newConnection_multiple_lastWins_Q5() {
        var first = source(NEW_CONNECTION, "PAY-1", monthly(1, "150", SCHEDULE, false));
        var last = source(NEW_CONNECTION, "PAY-2", monthly(1, "200", SCHEDULE, false),
                monthly(2, "100", SCHEDULE, true));
        var result = InstallmentPostingRules.calculate(snapshot(Flags.defaults(), first, last));
        assertThat(result.newConnectionAmount()).isEqualTo(Money.of("300"));
        assertThat(result.installments()).extracting(PostedInstallment::parentCode)
                .containsExactly("PAY-1", "PAY-2", "PAY-2");
        assertThat(result.pairs()).hasSize(3);
    }

    @Test
    void newConnection_multiple_accumulates_Q5Off() {
        var first = source(NEW_CONNECTION, "PAY-1", monthly(1, "150", SCHEDULE, false));
        var last = source(NEW_CONNECTION, "PAY-2", monthly(1, "200", SCHEDULE, false),
                monthly(2, "100", SCHEDULE, true));
        var flags = new Flags(true, true, true, true, false, true, true, true, true, true);
        assertThat(InstallmentPostingRules.calculate(snapshot(flags, first, last)).newConnectionAmount())
                .isEqualTo(Money.of("450"));
    }

    @Test
    void invoice_remarkAndReference() {
        var line = monthly(1, "125.50", SCHEDULE, false);
        var invoice = source(MATERIAL_ISSUE, "INV-21", line);
        var snapshot = snapshot(Flags.defaults(), invoice);
        var result = InstallmentPostingRules.calculate(snapshot);
        assertThat(result.invoiceAmount()).isEqualTo(line.amount());
        assertThat(result.installments()).containsExactly(new PostedInstallment(MATERIAL_ISSUE, invoice.parentId(),
                "INV-21", "CONN-1", line.id(), INSTALLMENT, 1, line.amount(), snapshot.billId()));
        String remark = "Material Issue Installment (INSTALLMENT)";
        assertThat(result.pairs()).singleElement().satisfies(pair -> {
            assertThat(pair.first()).isEqualTo(PostingLine.debit(AccountRef.connection("CONN-1", "CONN-1"),
                    false, line.amount(), "INV-21", remark).withPeriod(2026, 11));
            assertThat(pair.second()).isEqualTo(PostingLine.credit(AccountRef.connectionLending("CONN-1", "CONN-1"),
                    true, line.amount(), "INV-21", remark).withPeriod(2026, 11));
        });
    }

    @Test
    void installmentKinds_useTheirOwnRemarksAndTotals() {
        var line = monthly(1, "20", SCHEDULE, false);
        var result = InstallmentPostingRules.calculate(snapshot(Flags.defaults(),
                source(LOAN, "LOAN-1", line), source(LOAN, "LOAN-2", monthly(1, "30", SCHEDULE, false)),
                source(FUND, "FUND-1", line), source(CONCESSION, "CON-1", line),
                source(RECOVERY, "REC-1", line), source(NEW_CONNECTION, "PAY-1", line),
                source(MATERIAL_ISSUE, "INV-1", line)));

        assertThat(result.pairs()).extracting(pair -> pair.first().remark()).containsExactly(
                "Loan Installment (INSTALLMENT)", "Loan Installment (INSTALLMENT)",
                "Funding Installment (INSTALLMENT)", "Concession Installment (INSTALLMENT)",
                "Recovery Installment (INSTALLMENT)", "New Connection Installment (INSTALLMENT)",
                "Material Issue Installment (INSTALLMENT)");
        assertThat(List.of(result.totalLoanAmount(), result.totalFundAmount(), result.totalConcessionAmount(),
                result.recoveryAmount(), result.newConnectionAmount(), result.invoiceAmount()))
                .containsExactly(Money.of("50"), Money.of("20"), Money.of("20"), Money.of("20"),
                        Money.of("20"), Money.of("20"));
    }

    private static InstallmentSource loan(InstallmentLine... lines) {
        return source(LOAN, "LOAN-1", lines);
    }

    private static InstallmentSource source(InstallmentKind kind, String code, InstallmentLine... lines) {
        return new InstallmentSource(kind, UUID.randomUUID(), code, "CONN-1",
                Money.ZERO, Money.ZERO, null, Money.ZERO, List.of(lines));
    }

    private static InstallmentSource concession(PostedStatus status, InstallmentLine... lines) {
        return new InstallmentSource(CONCESSION, UUID.randomUUID(), "CON-1", "CONN-1",
                Money.of("200"), Money.ZERO, status, Money.of("200"), List.of(lines));
    }

    private static BillingSnapshot snapshot(Flags flags, InstallmentSource... sources) {
        var date = LocalDate.of(2026, 11, 1);
        return new BillingSnapshot(UUID.randomUUID(), UUID.randomUUID(), "BILL-1", UUID.randomUUID(),
                null, new OperationPeriod(2026, 11), date, date, Optional.empty(), Optional.empty(), Optional.empty(),
                List.of(), List.of(), List.of(), List.of(sources), Money.ZERO, null, flags);
    }

    private static InstallmentLine monthly(int number, String amount, PostedStatus status, boolean addToBill) {
        return new InstallmentLine(UUID.randomUUID(), number, INSTALLMENT, Money.of(amount), status, addToBill);
    }

    private static InstallmentLine line(int number, InstallmentType type, PostedStatus status, boolean addToBill) {
        return new InstallmentLine(UUID.randomUUID(), number, type, Money.of("300"), status, addToBill);
    }
}
