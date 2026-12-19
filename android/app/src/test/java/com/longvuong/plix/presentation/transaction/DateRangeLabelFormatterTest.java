package com.longvuong.plix.presentation.transaction;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.LocalDate;

public class DateRangeLabelFormatterTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 16);

    @Test
    public void sameDay_inCurrentYear_showsSingleShortDate() {
        assertEquals("16/12", DateRangeLabelFormatter.format(TODAY, TODAY, TODAY));
    }

    @Test
    public void range_inCurrentYear_showsShortDates() {
        assertEquals("01/12 - 16/12",
                DateRangeLabelFormatter.format(LocalDate.of(2026, 12, 1), TODAY, TODAY));
    }

    @Test
    public void range_acrossYears_showsYears() {
        assertEquals("28/12/2025 - 05/01/2026",
                DateRangeLabelFormatter.format(LocalDate.of(2025, 12, 28), LocalDate.of(2026, 1, 5), TODAY));
    }

    @Test
    public void sameDay_inOtherYear_showsYear() {
        assertEquals("16/12/2025",
                DateRangeLabelFormatter.format(LocalDate.of(2025, 12, 16), LocalDate.of(2025, 12, 16), TODAY));
    }
}
