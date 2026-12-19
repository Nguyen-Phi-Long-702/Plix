package com.longvuong.plix.presentation.transaction;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.data.local.entity.CategoryEntity;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.AiRepository;
import com.longvuong.plix.data.repository.CategoryRepository;
import com.longvuong.plix.data.repository.TransactionRepository;
import com.longvuong.plix.domain.usecase.transaction.DeleteTransactionUseCase;
import com.longvuong.plix.domain.usecase.transaction.FilterTransactionsUseCase;
import com.longvuong.plix.presentation.common.UiState;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class TransactionListViewModel extends ViewModel {
    private final CategoryRepository categoryRepository;
    private final AiRepository aiRepository;
    private final FilterTransactionsUseCase filterTransactionsUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;
    private final MediatorLiveData<UiState<List<TransactionListItem>>> transactionListState = new MediatorLiveData<>();
    //true = hiện mục Nhập nhanh trong FAB; false = ẩn (đã tắt trong Cài đặt hoặc đang mất mạng) - cùng quy tắc với HomeViewModel
    private final MediatorLiveData<Boolean> quickAddVisible = new MediatorLiveData<>();
    private final MutableLiveData<String> searchQueryTrigger = new MutableLiveData<>("");
    private final MutableLiveData<UiState<Void>> deleteState = new MutableLiveData<>();
    private List<TransactionEntity> latestRawTransactions = new ArrayList<>();
    private String selectedCategoryId;
    private String selectedType;
    private Long selectedStartDate;
    private Long selectedEndDate;
    private String currentSearchQuery = "";
    private List<TransactionEntity> latestSearchResults = new ArrayList<>(); //kết quả tìm theo ghi chú hoặc danh mục gần nhất (chưa lọc danh mục/ngày)
    private final MutableLiveData<TransactionFilterState> filterState = new MutableLiveData<>(TransactionFilterState.NONE);

    @Inject
    public TransactionListViewModel(TransactionRepository transactionRepository,
                                    CategoryRepository categoryRepository,
                                    AiRepository aiRepository,
                                    FilterTransactionsUseCase filterTransactionsUseCase,
                                    DeleteTransactionUseCase deleteTransactionUseCase) {
        this.categoryRepository = categoryRepository;
        this.aiRepository = aiRepository;
        this.filterTransactionsUseCase = filterTransactionsUseCase;
        this.deleteTransactionUseCase = deleteTransactionUseCase;

        transactionListState.setValue(new UiState.Loading<>());

        transactionListState.addSource(transactionRepository.getAll(), transactions -> {
            latestRawTransactions = transactions != null ? transactions : new ArrayList<>();
            if (currentSearchQuery.isEmpty()) {
                publishFilteredResult();
            }
        });

        LiveData<List<TransactionEntity>> searchResultsSource = Transformations.switchMap(
                searchQueryTrigger,
                query -> {
                    if (query == null || query.trim().isEmpty()) {
                        return new MutableLiveData<List<TransactionEntity>>(new ArrayList<>());
                    }
                    return transactionRepository.searchByNote(query.trim());
                });

        transactionListState.addSource(searchResultsSource, results -> {
            latestSearchResults = results != null ? results : new ArrayList<>();
            if (!currentSearchQuery.isEmpty()) {
                publishFilteredResult(); //kết quả tìm kiếm vẫn phải lọc tiếp theo danh mục và ngày đang chọn (GD01)
            }
        });

        quickAddVisible.addSource(aiRepository.observeQuickAddEnabled(), enabled -> updateQuickAddVisible());
        quickAddVisible.addSource(aiRepository.observeConnectivity(), isConnected -> updateQuickAddVisible());
    }

    public LiveData<UiState<List<TransactionListItem>>> getTransactionListState() {
        return transactionListState;
    }

    public LiveData<Boolean> getQuickAddVisible() {
        return quickAddVisible;
    }

    private void updateQuickAddVisible() {
        boolean enabled = Boolean.TRUE.equals(aiRepository.observeQuickAddEnabled().getValue());
        boolean offline = Boolean.FALSE.equals(aiRepository.observeConnectivity().getValue());
        quickAddVisible.setValue(enabled && !offline);
    }

    public LiveData<List<CategoryEntity>> getActiveCategories() {
        return categoryRepository.getActiveCategories();
    }

    public LiveData<TransactionFilterState> getFilterState() {
        return filterState;
    }

    public void setSelectedType(@Nullable String type) {
        selectedType = type;
        onFilterChanged();
    }

    public void setSelectedCategory(@Nullable String categoryId) {
        this.selectedCategoryId = categoryId;
        onFilterChanged();
    }

    public void setDateRange(@Nullable Long startDate, @Nullable Long endDate) {
        this.selectedStartDate = startDate;
        this.selectedEndDate = endDate;
        onFilterChanged();
    }

    public void setSearchQuery(@Nullable String query) {
        currentSearchQuery = query != null ? query.trim() : "";
        searchQueryTrigger.setValue(currentSearchQuery);
        publishFilterState();
        if (currentSearchQuery.isEmpty()) {
            publishFilteredResult();
        } //có từ khoá: chờ kết quả tìm kiếm của Room rồi mới vẽ lại
    }

    // Xoá toàn bộ điều kiện lọc.
    public void clearFilters() {
        selectedCategoryId = null;
        selectedType = null;
        selectedStartDate = null;
        selectedEndDate = null;
        currentSearchQuery = "";
        searchQueryTrigger.setValue("");
        onFilterChanged();
    }

    private void onFilterChanged() {
        publishFilterState();
        publishFilteredResult();
    }

    private void publishFilterState() {
        filterState.setValue(new TransactionFilterState(
                selectedCategoryId, selectedStartDate, selectedEndDate, currentSearchQuery, selectedType));
    }

    //Nguồn = toàn bộ giao dịch (không tìm kiếm) hoặc kết quả tìm theo ghi chú hoặc danh mục (có từ khoá); luôn lọc tiếp theo danh mục và ngày
    private void publishFilteredResult() {
        List<TransactionEntity> source = currentSearchQuery.isEmpty() ? latestRawTransactions : latestSearchResults;
        publish(filterTransactionsUseCase.execute(source, selectedCategoryId, selectedStartDate, selectedEndDate, selectedType));
    }

    private void publish(List<TransactionEntity> list) {
        if (list == null || list.isEmpty()) {
            transactionListState.setValue(new UiState.Empty<>());
        } else {
            transactionListState.setValue(new UiState.Success<>(TransactionGrouper.group(list, LocalDate.now())));
        }
    }

    public LiveData<UiState<Void>> getDeleteState() {
        return deleteState;
    }

    public void deleteTransaction(TransactionEntity transaction) {
        deleteTransactionUseCase.execute(transaction, result -> {
            if (result instanceof Result.Success) {
                deleteState.setValue(new UiState.Success<>(null));
            } else {
                Result.Error<Void> error = (Result.Error<Void>) result;
                deleteState.setValue(new UiState.Error<>(error.message));
            }
        });
    }
}
