package com.longvuong.plix.presentation.budget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.error.RepositoryCallback;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.TransactionRepository;
import com.longvuong.plix.domain.usecase.budget.BudgetLimitSuggestion;
import com.longvuong.plix.domain.usecase.budget.SuggestBudgetLimitUseCase;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class BudgetLimitSuggestionViewModelTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String USER_A = "user-A";
    private static final String CAT_FOOD = "cat-food"; //Ăn uống
    private static final String CAT_ENT = "cat-ent"; //Giải trí

    private FakeTransactionRepository fakeTransactionRepository;
    private BudgetLimitSuggestionViewModel viewModel;

    @Before
    public void setUp() {
        fakeTransactionRepository = new FakeTransactionRepository();
        viewModel = new BudgetLimitSuggestionViewModel(fakeTransactionRepository, new FakeAuthManagerWithUser(USER_A),
                new SuggestBudgetLimitUseCase(), Runnable::run, ZONE); //executor chạy tại chỗ nên kết quả có ngay
        viewModel.getSuggestion().observeForever(suggestion -> { }); //MediatorLiveData chỉ cập nhật khi có người quan sát
    }

    //Giao dịch chi của user-A, chưa xoá, giữa trưa ngày 15 của tháng month theo ZONE
    private static TransactionEntity expense(String id, YearMonth month, String categoryId, long amount) {
        TransactionEntity entity = new TransactionEntity();
        entity.id = id;
        entity.userId = USER_A;
        entity.type = "expense";
        entity.categoryId = categoryId;
        entity.amount = amount;
        entity.occurredAt = LocalDate.of(month.getYear(), month.getMonthValue(), 15)
                .atTime(12, 0).atZone(ZONE).toInstant().toEpochMilli();
        return entity;
    }

    //Tổng chi mỗi tháng: 08/2026 3.000.000; 09/2026 4.000.000; 10/2026 5.000.000 (khớp TN4-U10).
    //Riêng cat-food: 08/2026 100.000; 09/2026 200.000; 10/2026 600.000
    private static List<TransactionEntity> dataThreeMonths() {
        List<TransactionEntity> all = new ArrayList<>();
        all.add(expense("t-1", YearMonth.of(2026, 8), CAT_ENT, 2_900_000L));
        all.add(expense("t-2", YearMonth.of(2026, 8), CAT_FOOD, 100_000L));
        all.add(expense("t-3", YearMonth.of(2026, 9), CAT_ENT, 3_800_000L));
        all.add(expense("t-4", YearMonth.of(2026, 9), CAT_FOOD, 200_000L));
        all.add(expense("t-5", YearMonth.of(2026, 10), CAT_ENT, 4_400_000L));
        all.add(expense("t-6", YearMonth.of(2026, 10), CAT_FOOD, 600_000L));
        return all;
    }

    /**
     * TN4-U16
     * FakeTransactionRepository có dữ liệu 3 tháng 08, 09, 10/2026. Kỳ 2026-11, ngân sách tổng: 4.000.000 (3 tháng).
     * Đổi phạm vi sang 'cat-food': 300.000 (3 tháng). Đổi kỳ sang 2026-12: 400.000 (2 tháng, chỉ còn 09 và 10).
     * Đổi phạm vi về tổng: 4.500.000 (2 tháng). Đổi kỳ sang 2027-02 (3 tháng liền trước không có chi nào): null.
     */
    @Test
    public void setScopeAndSetPeriod_recomputeSuggestionForNewScopeAndPeriod() {
        fakeTransactionRepository.allTransactions.setValue(dataThreeMonths());

        viewModel.setScope(null);
        viewModel.setPeriod(YearMonth.of(2026, 11));
        assertSuggestion(4_000_000L, 3);

        viewModel.setScope(CAT_FOOD);
        assertSuggestion(300_000L, 3);

        viewModel.setPeriod(YearMonth.of(2026, 12));
        assertSuggestion(400_000L, 2);

        viewModel.setScope(null);
        assertSuggestion(4_500_000L, 2);

        viewModel.setPeriod(YearMonth.of(2027, 2));
        assertNull(viewModel.getSuggestion().getValue());
    }

    private void assertSuggestion(long expectedAmount, int expectedMonthsUsed) {
        BudgetLimitSuggestion suggestion = viewModel.getSuggestion().getValue();
        assertNotNull(suggestion);
        assertEquals(expectedAmount, suggestion.suggestedAmount);
        assertEquals(expectedMonthsUsed, suggestion.monthsUsed);
    }

    //AuthManager giả: không có phiên đăng nhập thật, chỉ trả userId do test đặt
    private static class FakeAuthManagerWithUser extends AuthManager {
        private final String userId;

        FakeAuthManagerWithUser(String userId) {
            super(null);
            this.userId = userId;
        }

        @Override
        public String getCurrentUserId() {
            return userId;
        }
    }

    //TransactionRepository giả: chỉ getAll() được dùng (Room chưa trả dữ liệu thì chưa có giá trị); các hàm còn lại không dùng trong test này
    private static class FakeTransactionRepository implements TransactionRepository {
        final MutableLiveData<List<TransactionEntity>> allTransactions = new MutableLiveData<>();

        @Override
        public LiveData<List<TransactionEntity>> getAll() {
            return allTransactions;
        }

        @Override
        public LiveData<List<TransactionEntity>> searchByNote(String query) {
            return null;
        }

        @Override
        public void insert(TransactionEntity entity, RepositoryCallback<Void> callback) {
        }

        @Override
        public void update(TransactionEntity entity, RepositoryCallback<Void> callback) {
        }

        @Override
        public void getById(String id, RepositoryCallback<TransactionEntity> callback) {
        }

        @Override
        public void getAllOnce(RepositoryCallback<List<TransactionEntity>> callback) {
        }

        @Override
        public void countPendingByCategory(String userId, String categoryId, String excludeTransactionId, RepositoryCallback<Integer> callback) {
        }

        @Override
        public void findSimilar(long amount, String categoryId, long dayStart, long dayEnd, RepositoryCallback<TransactionEntity> callback) {
        }
    }
}