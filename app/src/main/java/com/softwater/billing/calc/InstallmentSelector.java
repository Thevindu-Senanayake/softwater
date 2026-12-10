package com.softwater.billing.calc;

import com.softwater.platform.api.installment.InstallmentLine;
import com.softwater.platform.api.installment.InstallmentSource;
import com.softwater.platform.api.installment.InstallmentType;
import com.softwater.platform.api.installment.PostedStatus;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class InstallmentSelector {

    private InstallmentSelector() {
    }

    public static List<InstallmentLine> select(InstallmentSource source, Flags flags) {
        List<InstallmentLine> installments = source.installments().stream()
                .sorted(Comparator.comparingInt(InstallmentLine::number))
                .toList();
        boolean hasZero = installments.stream()
                .anyMatch(line -> line.number() == 0 && line.status() == PostedStatus.SCHEDULE);
        boolean hasDownPayment = installments.stream().anyMatch(line ->
                line.type() == InstallmentType.DOWN_PAYMENT && line.status() == PostedStatus.SCHEDULE);
        Set<Integer> selected = new LinkedHashSet<>();

        for (int index = 0; index < installments.size(); index++) {
            InstallmentLine line = installments.get(index);
            boolean scheduled = line.status() == PostedStatus.SCHEDULE;
            if (!hasZero) {
                if (scheduled) {
                    selected.add(index);
                    break;
                }
                continue;
            }
            switch (line.type()) {
                case DOWN_PAYMENT, SERVICE_CHARGE, DOCUMENT_CHARGE -> {
                    if (scheduled) {
                        selected.add(index);
                    }
                    continue;
                }
                case INSTALLMENT -> {
                    if (!hasDownPayment && (scheduled || flags.q6SelectorNoStatusCheck())) {
                        selected.add(index);
                    }
                }
            }
            break;
        }

        for (int index = 0; index < installments.size(); index++) {
            InstallmentLine line = installments.get(index);
            if (line.addToBill() && line.status() == PostedStatus.SCHEDULE) {
                selected.add(index);
            }
        }
        return selected.stream().map(installments::get).toList();
    }
}
