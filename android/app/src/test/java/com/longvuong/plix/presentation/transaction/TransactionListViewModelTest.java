package com.longvuong.plix.presentation.transaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.domain.usecase.transaction.DeleteTransactionUseCase;
import com.longvuong.plix.domain.usecase.transaction.FilterTransactionsUseCase;
import com.longvuong.plix.presentation.common.UiState;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TransactionListViewModelTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private final MutableLiveData<List<TransactionEntity>> allTransactions = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<TransactionEntity>> searchResults = new MutableLiveData<>(new ArrayList<>());
    private FakeAiRepository fakeAiRepository;
    private TransactionListViewModel viewModel;

    @Before
    public void setUp() {
        FakeTransactionRepository fakeTransactionRepository = new FakeTransactionRepository() {
            @Override
            public LiveData<List<TransactionEntity>> getAll() {
                return TransactionListViewModelTest.this.allTransactions;
            }

            @Override
            public LiveData<List<TransactionEntity>> searchByNote(String query) {
                return TransactionListViewModelTest.this.searchResults;
            }
        };
        fakeAiRepository = new FakeAiRepository();
        viewModel = new TransactionListViewModel(
                fakeTransactionRepository,
                new FakeCategoryRepository(new ArrayList<>()),
                fakeAiRepository,
                new FilterTransactionsUseCase(),
                new DeleteTransactionUseCase(fakeTransactionRepository));
        viewModel.getTransactionListState().observeForever(state -> { }); //MediatorLiveData chỉ cập nhật khi có người quan sát
        viewModel.getQuickAddVisible().observeForever(visible -> { });
    }

    private TransactionEntity transactionOn(String id, LocalDate date) {
        TransactionEntity entity = new TransactionEntity();
        entity.id = id;
        entity.userId = "user-1";
        entity.amount = 50_000;
        entity.type = "expense";
        entity.occurredAt = date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        entity.updatedAt = entity.occurredAt;
        entity.syncStatus = "synced";
        entity.isDeleted = false;
        return entity;
    }

    @Test
    public void transactionListState_whenNoTransactions_isEmpty() {
        assertTrue(viewModel.getTransactionListState().getValue() instanceof UiState.Empty);
    }

    @Test
    public void transactionListState_whenTransactionsExist_isSuccessWithDateHeadersAndRows() {
        LocalDate today = LocalDate.now();
        allTransactions.setValue(Arrays.asList(
                transactionOn("tx-1", today),
                transactionOn("tx-2", today),
                transactionOn("tx-3", today.minusDays(1))));

        UiState<List<TransactionListItem>> state = viewModel.getTransactionListState().getValue();

        assertTrue(state instanceof UiState.Success);
        List<TransactionListItem> items = ((UiState.Success<List<TransactionListItem>>) state).data;
        assertEquals(5, items.size());
        assertEquals("Hôm nay", ((TransactionListItem.Header) items.get(0)).title);
        assertTrue(items.get(1) instanceof TransactionListItem.Row);
        assertTrue(items.get(2) instanceof TransactionListItem.Row);
        assertEquals("Hôm qua", ((TransactionListItem.Header) items.get(3)).title);
        assertTrue(items.get(4) instanceof TransactionListItem.Row);
    }

    @Test
    public void quickAddVisible_whenEnabledAndOnline_isTrue() {
        assertEquals(Boolean.TRUE, viewModel.getQuickAddVisible().getValue());
    }

    @Test
    public void quickAddVisible_whenDisabledInSettings_isFalse() {
        fakeAiRepository.setQuickAddEnabled(false);

        assertEquals(Boolean.FALSE, viewModel.getQuickAddVisible().getValue());
    }

    @Test
    public void quickAddVisible_whenOffline_isFalse() {
        fakeAiRepository.setConnected(false);

        assertEquals(Boolean.FALSE, viewModel.getQuickAddVisible().getValue());
    }

    @Test
    public void quickAddVisible_returnsWhenBackOnline() {
        fakeAiRepository.setConnected(false);
        fakeAiRepository.setConnected(true);

        assertEquals(Boolean.TRUE, viewModel.getQuickAddVisible().getValue());
    }

    private TransactionEntity transactionIn(String id, String categoryId, LocalDate date) {
        TransactionEntity entity = transactionOn(id, date);
        entity.categoryId = categoryId;
        entity.note = "QA1612Grab";
        return entity;
    }

    private int rowCount() {
        List<TransactionListItem> items =
                ((UiState.Success<List<TransactionListItem>>) viewModel.getTransactionListState().getValue()).data;
        int rows = 0;
        for (TransactionListItem item : items) {
            if (item instanceof TransactionListItem.Row) {
                rows++;
            }
        }
        return rows;
    }

    @Test
    public void typeFilterCombinesWithSearchCategoryAndDateAndClears() {
        LocalDate today = LocalDate.now();
        TransactionEntity expense = transactionIn("tx-1", "food", today);
        TransactionEntity income = transactionIn("tx-2", "other", today);
        income.type = "income";
        allTransactions.setValue(Arrays.asList(expense, income));
        viewModel.setSearchQuery("Grab");
        searchResults.setValue(Arrays.asList(expense, income));
        viewModel.setDateRange(0L, Long.MAX_VALUE);
        viewModel.setSelectedType("income");
        assertEquals(1, rowCount());
        assertEquals("income", viewModel.getFilterState().getValue().type);
        viewModel.setSelectedCategory("food");
        assertTrue(viewModel.getTransactionListState().getValue() instanceof UiState.Empty);
        viewModel.setSelectedType("expense");
        assertEquals(1, rowCount());
        viewModel.clearFilters();
        assertTrue(!viewModel.getFilterState().getValue().isActive());
        assertEquals(2, rowCount());
    }

    //GD01: từ khoá + danh mục phải có hiệu lực cùng lúc
    @Test
    public void search_thenSelectCategory_keepsOnlyMatchingCategory() {
        TransactionEntity move = transactionIn("tx-1", "cat-move", LocalDate.now());
        TransactionEntity food = transactionIn("tx-2", "cat-food", LocalDate.now());
        allTransactions.setValue(Arrays.asList(move, food));

        viewModel.setSearchQuery("QA1612Grab");
        searchResults.setValue(Arrays.asList(move, food)); //cả hai đều khớp ghi chú
        assertEquals(2, rowCount());

        viewModel.setSelectedCategory("cat-food");

        assertEquals(1, rowCount());
    }

    //GD01: từ khoá + khoảng ngày
    @Test
    public void search_thenSetDateRange_keepsOnlyRowsInRange() {
        TransactionEntity today = transactionIn("tx-1", "cat-food", LocalDate.now());
        TransactionEntity old = transactionIn("tx-2", "cat-food", LocalDate.now().minusDays(10));
        allTransactions.setValue(Arrays.asList(today, old));
        viewModel.setSearchQuery("QA1612Grab");
        searchResults.setValue(Arrays.asList(today, old));

        long start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        long end = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1;
        viewModel.setDateRange(start, end);

        assertEquals(1, rowCount());
    }

    //GD01: đã chọn danh mục rồi mới gõ từ khoá thì kết quả tìm kiếm vẫn bị lọc theo danh mục
    @Test
    public void selectCategory_thenSearch_resultsAreFilteredByCategory() {
        TransactionEntity move = transactionIn("tx-1", "cat-move", LocalDate.now());
        TransactionEntity food = transactionIn("tx-2", "cat-food", LocalDate.now());
        allTransactions.setValue(Arrays.asList(move, food));
        viewModel.setSelectedCategory("cat-food");

        viewModel.setSearchQuery("QA1612Grab");
        searchResults.setValue(Arrays.asList(move, food));

        assertEquals(1, rowCount());
    }

    //GD06/GD08: ViewModel công bố đúng trạng thái bộ lọc và xoá được cả ba điều kiện
    @Test
    public void filterState_reflectsConditionsAndClearFiltersResetsAll() {
        allTransactions.setValue(Arrays.asList(transactionIn("tx-1", "cat-food", LocalDate.now())));
        assertTrue(!viewModel.getFilterState().getValue().isActive());

        viewModel.setSelectedCategory("cat-food");
        viewModel.setDateRange(1L, 2L);
        viewModel.setSearchQuery("  abc ");

        TransactionFilterState active = viewModel.getFilterState().getValue();
        assertTrue(active.isActive());
        assertEquals("cat-food", active.categoryId);
        assertTrue(active.hasDateRange());
        assertEquals("abc", active.query);

        viewModel.clearFilters();

        assertTrue(!viewModel.getFilterState().getValue().isActive());
        assertEquals(1, rowCount()); //bỏ hết điều kiện thì thấy lại đủ giao dịch
    }
}
