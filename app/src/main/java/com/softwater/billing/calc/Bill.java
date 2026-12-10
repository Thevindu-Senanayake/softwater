package com.softwater.billing.calc;

import com.softwater.platform.api.money.Money;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Bill(
        UUID id,
        UUID orgId,
        String billCode,
        UUID runId,
        String connectionId,
        UUID billingZoneId,
        int premisesNumber,
        boolean isRedBill,
        boolean isOld,
        String status,
        LocalDate dateToPrint,
        int operationMonth,
        int operationYear,
        Money previousBillDueAmount,
        Money runningBalance,
        Money postedReceiptAmount,
        LocalDate lastPaidReceiptDate,
        Money connectionReconnectAmount,
        Money redBillPenaltyAmount,
        Money redBillOtherChargers,
        Money penaltyAmount,
        Money penaltyOtherChargers,
        Money totalLoanAmount,
        Money totalFundAmount,
        Money totalConcessionAmount,
        Money recoveryAmount,
        Money invoiceAmount,
        Money newConnectionAmount,
        Money billAdjustment,
        Money billDiscount,
        Money consumptionCharge,
        Money currentReadingFixedCharge,
        Integer currentReading,
        Integer previousReading,
        Integer consumption,
        Instant currentReadingAt,
        Instant previousReadingAt,
        String specialNoteRentalBox,
        String specialNoteTotalBox,
        String specialNoteCurrentReadingBox,
        String specialNotePreviousReadingBox,
        String specialNoteConsumedThisMonthBox,
        UUID createdBy,
        Instant createdAt,
        Instant updatedAt,
        long version) {
}
