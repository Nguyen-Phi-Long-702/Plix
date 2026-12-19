package com.longvuong.plix.presentation.transaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class TransactionMetaTextTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final long NOW = at(2026, 12, 16, 10, 0);

    private static long at(int year, int month, int day, int hour, int minute) {
        return LocalDateTime.of(year, month, day, hour, minute).atZone(ZONE).toInstant().toEpochMilli();
    }

    @Test
    public void describe_skipsEmptyPartsAndKeepsPlannedLabelFirst() {
        long time = at(2026, 12, 17, 0, 0);
        assertEquals("Tiền mặt · Dự kiến", TransactionMetaText.describe("Tiền mặt", "  ", time, NOW, ZONE));
        assertEquals("Dự kiến", TransactionMetaText.describe(null, null, time, NOW, ZONE));
        assertEquals("Dự kiến · Vé xe", TransactionMetaText.describe(null, "Vé xe", time, NOW, ZONE));
    }

    @Test
    public void suffix_todayWithTime_showsTimeOnly() {
        assertEquals(" · 14:30", TransactionMetaText.suffix(at(2026, 12, 16, 14, 30), NOW, ZONE));
    }

    @Test
    public void suffix_pastWithTime_showsTimeOnly() {
        assertEquals(" · 09:05", TransactionMetaText.suffix(at(2026, 12, 10, 9, 5), NOW, ZONE));
    }

    @Test
    public void suffix_midnight_hasNoTime() {
        assertEquals("", TransactionMetaText.suffix(at(2026, 12, 16, 0, 0), NOW, ZONE));
    }

    @Test
    public void suffix_tomorrowWithTime_showsTimeAndPlanned() {
        assertEquals(" · 09:00 · Dự kiến", TransactionMetaText.suffix(at(2026, 12, 17, 9, 0), NOW, ZONE));
    }

    @Test
    public void suffix_tomorrowMidnight_showsPlannedOnly() {
        assertEquals(" · Dự kiến", TransactionMetaText.suffix(at(2026, 12, 17, 0, 0), NOW, ZONE));
    }

    @Test
    public void isPlanned_laterToday_isNotPlanned() {
        assertFalse(TransactionMetaText.isPlanned(at(2026, 12, 16, 23, 59), NOW, ZONE));
        assertTrue(TransactionMetaText.isPlanned(at(2026, 12, 17, 0, 0), NOW, ZONE));
    }
}
