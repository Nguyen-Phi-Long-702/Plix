package com.longvuong.plix.presentation.budget;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BudgetScopeHintTest {
    @Test
    public void textFor_overall_keepsDesignSentence() {
        assertEquals("Chỉ được tạo 1 ngân sách tổng cho mỗi tháng (kiểm tra trước khi lưu).", BudgetScopeHint.textFor(true));
    }

    @Test
    public void textFor_category_mentionsCategoryLimit() {
        assertEquals("Chỉ được tạo 1 ngân sách cho mỗi danh mục trong mỗi tháng (kiểm tra trước khi lưu).", BudgetScopeHint.textFor(false));
    }
}
