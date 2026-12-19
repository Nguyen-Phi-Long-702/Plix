package com.longvuong.plix.presentation.transaction;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

//Phần đuôi của dòng phụ giao dịch: giờ ("· 14:30") để phân biệt các giao dịch cùng ngày (UI06) và nhãn "Dự kiến" cho ngày ở tương lai (GD04)
public final class TransactionMetaText {
    public static final String PLANNED_LABEL = "Dự kiến";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private TransactionMetaText() {
    }

    //Ngày của giao dịch từ ngày mai trở đi (theo múi giờ máy) là "dự kiến"
    public static boolean isPlanned(long occurredAt, long nowMillis, ZoneId zone) {
        long startOfTomorrow = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
                .plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
        return occurredAt >= startOfTomorrow;
    }

    //"" | " · 14:30" | " · 14:30 · Dự kiến" | " · Dự kiến"; giờ 00:00 coi là không có giờ nên bỏ qua
    public static String suffix(long occurredAt, long nowMillis, ZoneId zone) {
        StringBuilder builder = new StringBuilder();
        ZonedDateTime dateTime = Instant.ofEpochMilli(occurredAt).atZone(zone);
        if (!dateTime.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            builder.append(" · ").append(dateTime.format(TIME_FORMATTER));
        }
        if (isPlanned(occurredAt, nowMillis, zone)) {
            builder.append(" · ").append(PLANNED_LABEL);
        }
        return builder.toString();
    }
}
