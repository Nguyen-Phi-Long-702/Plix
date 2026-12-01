package com.longvuong.plix.presentation.analytics;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.executor.AppExecutors;
import com.longvuong.plix.data.local.entity.CategoryEntity;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.CategoryRepository;
import com.longvuong.plix.data.repository.TransactionRepository;
import com.longvuong.plix.domain.usecase.analytics.CompareMonthlyExpenseUseCase;
import com.longvuong.plix.domain.usecase.analytics.MonthComparison;
import com.longvuong.plix.presentation.common.UiState;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

//Thẻ so sánh chi tiêu tháng này (từ ngày 1 đến hôm nay) với cùng kỳ tháng trước trong màn Phân tích (FIN-14).
//Chỉ tính trên máy từ Room, không gọi mạng, không log số tiền
@HiltViewModel
public class MonthComparisonViewModel extends ViewModel {
    private final AuthManager authManager;
    private final CompareMonthlyExpenseUseCase compareMonthlyExpenseUseCase;
    private final Executor diskExecutor;
    private final Clock clock;

    //Loading = chờ Room trả giao dịch lần đầu; Success = kết quả so sánh;
    //Empty = cả hai cửa sổ không có chi tiêu nào của người dùng hiện tại
    private final MediatorLiveData<UiState<MonthComparison>> comparisonState = new MediatorLiveData<>();
    //categoryId -> tên danh mục đang dùng; chưa có giá trị = Room chưa trả danh mục lần đầu
    private final LiveData<Map<String, String>> categoryNamesById;

    @Inject
    public MonthComparisonViewModel(TransactionRepository transactionRepository,
                                    CategoryRepository categoryRepository,
                                    AuthManager authManager,
                                    CompareMonthlyExpenseUseCase compareMonthlyExpenseUseCase,
                                    AppExecutors appExecutors) {
        this(transactionRepository, categoryRepository, authManager, compareMonthlyExpenseUseCase,
                appExecutors.diskIO(), Clock.systemDefaultZone());
    }

    //Chỉ để test cùng package dùng: đặt sẵn executor chạy tại chỗ (AppExecutors cần Looper của Android nên không tạo được
    //trong unit test) và đồng hồ cố định để "hôm nay" là 2026-11-08 như bộ T4-1
    MonthComparisonViewModel(TransactionRepository transactionRepository,
                             CategoryRepository categoryRepository,
                             AuthManager authManager,
                             CompareMonthlyExpenseUseCase compareMonthlyExpenseUseCase,
                             Executor diskExecutor,
                             Clock clock) {
        this.authManager = authManager;
        this.compareMonthlyExpenseUseCase = compareMonthlyExpenseUseCase;
        this.diskExecutor = diskExecutor;
        this.clock = clock;

        comparisonState.setValue(new UiState.Loading<>());
        comparisonState.addSource(transactionRepository.getAll(), this::computeComparison);
        categoryNamesById = Transformations.map(categoryRepository.getActiveCategories(), categories -> {
            Map<String, String> names = new HashMap<>();
            if (categories != null) {
                for (CategoryEntity category : categories) {
                    names.put(category.id, category.name);
                }
            }
            return names;
        });
    }

    public LiveData<UiState<MonthComparison>> getComparisonState() {
        return comparisonState;
    }

    public LiveData<Map<String, String>> getCategoryNamesById() {
        return categoryNamesById;
    }

    //Mỗi lần Room phát danh sách giao dịch mới thì tính lại trên diskIO rồi đưa kết quả về LiveData
    private void computeComparison(List<TransactionEntity> transactions) {
        List<TransactionEntity> all = transactions != null ? transactions : new ArrayList<>();
        String userId = authManager.getCurrentUserId();
        diskExecutor.execute(() -> {
            MonthComparison comparison = compareMonthlyExpenseUseCase.execute(all, userId, LocalDate.now(clock), clock.getZone());
            //categories gồm danh mục của cả hai cửa sổ, nên rỗng nghĩa là cả hai cửa sổ không có chi tiêu
            comparisonState.postValue(comparison.categories.isEmpty()
                    ? new UiState.Empty<>()
                    : new UiState.Success<>(comparison));
        });
    }
}