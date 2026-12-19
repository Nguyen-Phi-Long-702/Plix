package com.longvuong.plix.presentation.budget;

//Lời nhắc giới hạn dưới nút chọn phạm vi ngân sách: ngân sách tổng và ngân sách theo danh mục có giới hạn khác nhau (NS02)
public final class BudgetScopeHint {
    private BudgetScopeHint() {
    }

    public static String textFor(boolean overall) {
        return overall
                ? "Chỉ được tạo 1 ngân sách tổng cho mỗi tháng (kiểm tra trước khi lưu)."
                : "Chỉ được tạo 1 ngân sách cho mỗi danh mục trong mỗi tháng (kiểm tra trước khi lưu).";
    }
}
