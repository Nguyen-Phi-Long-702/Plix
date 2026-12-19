package com.longvuong.plix.presentation.transaction;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

//Nhãn của chip khoảng thời gian: "16/12" (một ngày), "01/12 - 16/12", thêm năm khi khác năm hiện tại (GD03)
public final class DateRangeLabelFormatter {
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter WITH_YEAR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DateRangeLabelFormatter() {
    }

    public static String format(LocalDate start, LocalDate end, LocalDate today) {
        boolean showYear = start.getYear() != today.getYear() || end.getYear() != today.getYear();
        DateTimeFormatter formatter = showYear ? WITH_YEAR : SHORT;
        if (start.equals(end)) {
            return start.format(formatter);
        }
        return start.format(formatter) + " - " + end.format(formatter);
    }
}
