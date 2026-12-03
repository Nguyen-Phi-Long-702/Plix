package com.longvuong.plix.presentation.budget;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.executor.AppExecutors;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.TransactionRepository;
import com.longvuong.plix.domain.usecase.budget.BudgetLimitSuggestion;
import com.longvuong.plix.domain.usecase.budget.SuggestBudgetLimitUseCase;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

//Gợi ý hạn mức khi tạo ngân sách bằng trung bình chi tiêu của tối đa 3 tháng liền trước kỳ ngân sách (FIN-16).
//Tính theo phạm vi (toàn bộ hoặc một danh mục) và kỳ đang chỉnh trong form; chỉ tính trên máy từ Room, không gọi mạng, không log số tiền
@HiltViewModel
public class BudgetLimitSuggestionViewModel extends ViewModel {
    private final AuthManager authManager;
    private final SuggestBudgetLimitUseCase suggestBudgetLimitUseCase;
    private final Executor diskExecutor;
    private final ZoneId zone;

    //Có giá trị = có gợi ý để hiện; null = không có dữ liệu để gợi ý (hoặc chưa biết kỳ) nên form ẩn gợi ý
    private final MediatorLiveData<BudgetLimitSuggestion> suggestion = new MediatorLiveData<>();

    //Ba biến allTransactions, categoryId, period chỉ được đọc và ghi trên luồng chính (Room phát dữ liệu và Fragment gọi setter đều trên luồng chính)
    private List<TransactionEntity> allTransactions = new ArrayList<>();
    @Nullable
    private String categoryId; //null = ngân sách tổng
    @Nullable
    private YearMonth period; //null = form chưa báo kỳ nên chưa tính

    @Inject
    public BudgetLimitSuggestionViewModel(TransactionRepository transactionRepository,
                                          AuthManager authManager,
                                          SuggestBudgetLimitUseCase suggestBudgetLimitUseCase,
                                          AppExecutors appExecutors) {
        this(transactionRepository, authManager, suggestBudgetLimitUseCase, appExecutors.diskIO(), ZoneId.systemDefault());
    }

    //Chỉ để test cùng package dùng: đặt sẵn executor chạy tại chỗ (AppExecutors cần Looper của Android nên không tạo được
    //trong unit test) và múi giờ cố định
    BudgetLimitSuggestionViewModel(TransactionRepository transactionRepository,
                                   AuthManager authManager,
                                   SuggestBudgetLimitUseCase suggestBudgetLimitUseCase,
                                   Executor diskExecutor,
                                   ZoneId zone) {
        this.authManager = authManager;
        this.suggestBudgetLimitUseCase = suggestBudgetLimitUseCase;
        this.diskExecutor = diskExecutor;
        this.zone = zone;

        suggestion.addSource(transactionRepository.getAll(), transactions -> {
            allTransactions = transactions != null ? transactions : new ArrayList<>();
            recompute();
        });
    }

    public LiveData<BudgetLimitSuggestion> getSuggestion() {
        return suggestion;
    }

    //categoryIdOrNull = null: ngân sách tổng; khác null: ngân sách của danh mục đó
    public void setScope(@Nullable String categoryIdOrNull) {
        this.categoryId = categoryIdOrNull;
        recompute();
    }

    public void setPeriod(YearMonth period) {
        this.period = period;
        recompute();
    }

    //Tính lại trên diskIO rồi đưa kết quả về LiveData. diskIO chạy lần lượt từng việc nên kết quả của lần đổi cuối luôn đến sau cùng
    private void recompute() {
        if (period == null) {
            return;
        }
        List<TransactionEntity> snapshot = allTransactions;
        String userId = authManager.getCurrentUserId(); //userId null (chưa đăng nhập) thì use case không khớp giao dịch nào và trả null
        String scopeCategoryId = categoryId;
        YearMonth targetPeriod = period;
        diskExecutor.execute(() -> suggestion.postValue(
                suggestBudgetLimitUseCase.execute(snapshot, userId, scopeCategoryId, targetPeriod, zone)));
    }
}