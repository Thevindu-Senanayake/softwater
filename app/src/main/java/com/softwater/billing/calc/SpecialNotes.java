package com.softwater.billing.calc;

public record SpecialNotes(
        String specialNoteRentalBox,
        String specialNoteTotalBox,
        String specialNoteCurrentReadingBox,
        String specialNotePreviousReadingBox,
        String specialNoteConsumedThisMonthBox) {
}
