package com.longvuong.plix.presentation.transaction;

import androidx.annotation.Nullable;

//Trạng thái bộ lọc của màn danh sách giao dịch (từ khoá + danh mục + khoảng ngày). Bất biến, ViewModel công bố để Fragment dựng lại giao diện
public final class TransactionFilterState {
    public static final TransactionFilterState NONE = new TransactionFilterState(null, null, null, "");

    @Nullable
    public final String categoryId;
    @Nullable
    public final String type;
    @Nullable
    public final Long startDate; //mili giây, đầu ngày
    @Nullable
    public final Long endDate;   //mili giây, cuối ngày
    public final String query;   //đã cắt khoảng trắng, "" = không tìm kiếm

    public TransactionFilterState(@Nullable String categoryId, @Nullable Long startDate, @Nullable Long endDate, String query) {
        this(categoryId, startDate, endDate, query, null);
    }

    public TransactionFilterState(@Nullable String categoryId, @Nullable Long startDate,
                                  @Nullable Long endDate, String query, @Nullable String type) {
        this.type = type;
        this.categoryId = categoryId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.query = query;
    }

    public boolean hasDateRange() {
        return startDate != null && endDate != null;
    }

    //true = có ít nhất một điều kiện lọc đang bật
    public boolean isActive() {
        return type != null || categoryId != null || startDate != null || endDate != null || !query.isEmpty();
    }
}
