package com.longvuong.plix.domain.validation;

import com.longvuong.plix.core.error.ErrorType;
import com.longvuong.plix.core.error.Result;

import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class FormValidator {
    public static final long MAX_AMOUNT = 999_999_999_999L; //999 tỷ vnd, chặn tràn số
    public static final int MAX_NOTE_LENGTH = 500;
    public static final int MAX_CATEGORY_NAME_LENGTH = 50;
    public static final int MAX_GOAL_NAME_LENGTH = 50;
    public static final int MAX_PAST_YEARS = 5;

    @Inject
    public FormValidator() {
    }

    public Result<Void> validateAmount(long amount) {
        if (amount <= 0) {
            return new Result.Error<>(ErrorType.VALIDATION, "Số tiền phải lớn hơn 0", null);
        }
        if (amount > MAX_AMOUNT) {
            return new Result.Error<>(ErrorType.VALIDATION, "Số tiền vượt quá giới hạn cho phép", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateNote(String note) {
        if (note != null && note.length() > MAX_NOTE_LENGTH) {
            return new Result.Error<>(ErrorType.VALIDATION,
                    "Ghi chú không được vượt quá " + MAX_NOTE_LENGTH + " ký tự", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateOccurredAt(long occurredAtEpochMs) {
        ZoneId zone = ZoneId.systemDefault();

        long maxFutureEpochMs = Year.now(zone).atMonth(12).atEndOfMonth()
                .atTime(23, 59, 59)
                .atZone(zone)
                .toInstant()
                .toEpochMilli();

        long minPastEpochMs = LocalDate.now(zone).minusYears(MAX_PAST_YEARS)
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli();

        if (occurredAtEpochMs > maxFutureEpochMs) {
            return new Result.Error<>(ErrorType.VALIDATION,
                    "Ngày giao dịch không được chọn quá xa trong tương lai", null);
        }
        if (occurredAtEpochMs < minPastEpochMs) {
            return new Result.Error<>(ErrorType.VALIDATION,
                    "Ngày giao dịch không được chọn quá xa trong quá khứ", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateTransaction(long amount, String note, long occurredAtEpochMs) {
        Result<Void> amountResult = validateAmount(amount);
        if (amountResult instanceof Result.Error) {
            return amountResult;
        }
        Result<Void> noteResult = validateNote(note);
        if (noteResult instanceof Result.Error) {
            return noteResult;
        }
        return validateOccurredAt(occurredAtEpochMs);
    }

    public Result<Void> validateCategoryName(String name) {
        String trimmed = name != null ? name.trim() : "";
        if (trimmed.isEmpty()) {
            return new Result.Error<>(ErrorType.VALIDATION, "Tên danh mục không được để trống", null);
        }
        if (trimmed.length() > MAX_CATEGORY_NAME_LENGTH) {
            return new Result.Error<>(ErrorType.VALIDATION,
                    "Tên danh mục không được vượt quá " + MAX_CATEGORY_NAME_LENGTH + " ký tự", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validatePeriod(String period) {
        if (period == null) {
            return new Result.Error<>(ErrorType.VALIDATION, "Vui lòng chọn tháng cho ngân sách", null);
        }
        try {
            YearMonth.parse(period);
        } catch (DateTimeParseException e) {
            return new Result.Error<>(ErrorType.VALIDATION, "Kỳ ngân sách không hợp lệ", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateGoalName(String name) {
        String trimmed = name != null ? name.trim() : "";
        if (trimmed.isEmpty()) {
            return new Result.Error<>(ErrorType.VALIDATION, "Tên mục tiêu không được để trống", null);
        }
        if (trimmed.length() > MAX_GOAL_NAME_LENGTH) {
            return new Result.Error<>(ErrorType.VALIDATION, "Tên mục tiêu không được vượt quá " + MAX_GOAL_NAME_LENGTH + " ký tự", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateGoalCurrentAmount(long amount) {
        if (amount < 0) {
            return new Result.Error<>(ErrorType.VALIDATION, "Số tiền đã tiết kiệm không được nhỏ hơn 0", null);
        }
        if (amount > MAX_AMOUNT) {
            return new Result.Error<>(ErrorType.VALIDATION, "Số tiền đã tiết kiệm vượt quá giới hạn cho phép", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateGoalDeadline(long deadlineEpochMs) {
        long startOfTodayEpochMs = LocalDate.now(ZoneId.systemDefault())
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
        if (deadlineEpochMs < startOfTodayEpochMs) {
            return new Result.Error<>(ErrorType.VALIDATION, "Hạn chót không được chọn trong quá khứ", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateNewPassword(String password, String confirm) {
        if (password == null || password.isEmpty()) {
            return new Result.Error<>(ErrorType.VALIDATION, "Vui lòng nhập mật khẩu mới", null);
        }
        if (!password.equals(confirm)) {
            return new Result.Error<>(ErrorType.VALIDATION, "Mật khẩu nhập lại không khớp", null);
        }
        return new Result.Success<>(null);
    }

    //Đăng nhập/đăng ký: ô bắt buộc không được để trống, chặn trước khi gọi mạng (TK01)
    public Result<Void> validateAuthEmail(String email) {
        String trimmed = email != null ? email.trim() : "";
        if (trimmed.isEmpty()) {
            return new Result.Error<>(ErrorType.VALIDATION, "Vui lòng nhập email", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateAuthPassword(String password) {
        if (password == null || password.isEmpty()) {
            return new Result.Error<>(ErrorType.VALIDATION, "Vui lòng nhập mật khẩu", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateRecoveryEmail(String email) {
        String trimmed = email != null ? email.trim() : "";
        if (trimmed.isEmpty()) {
            return new Result.Error<>(ErrorType.VALIDATION, "Vui lòng nhập email", null);
        }
        return new Result.Success<>(null);
    }

    public Result<Void> validateRecoveryCode(String code) {
        String trimmed = code != null ? code.trim() : "";
        if (!trimmed.matches("\\d{6}")) {
            return new Result.Error<>(ErrorType.VALIDATION, "Mã gồm 6 chữ số", null);
        }
        return new Result.Success<>(null);
    }
}