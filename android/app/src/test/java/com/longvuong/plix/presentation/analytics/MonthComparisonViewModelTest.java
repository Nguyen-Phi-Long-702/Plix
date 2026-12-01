package com.longvuong.plix.presentation.analytics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.domain.usecase.analytics.AggregateAnalyticsUseCase;
import com.longvuong.plix.domain.usecase.analytics.CompareMonthlyExpenseUseCase;
import com.longvuong.plix.domain.usecase.analytics.MonthComparison;
import com.longvuong.plix.presentation.common.UiState;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class MonthComparisonViewModelTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 8);
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String USER_A = "user-A";
    private static final String CAT_FOOD = "cat-food"; //Ăn uống
    private static final String CAT_COMMUTE = "cat-commute"; //Di chuyển

    private FakeTransactionRepository fakeTransactionRepository;
    private MonthComparisonViewModel viewModel;

    @Before
    public void setUp() {
        fakeTransactionRepository = new FakeTransactionRepository();
        Clock clock = Clock.fixed(TODAY.atTime(12, 0).atZone(ZONE).toInstant(), ZONE); //hôm nay cố định = 2026-11-08
        viewModel = new MonthComparisonViewModel(fakeTransactionRepository, new FakeCategoryRepository(),
                new FakeAuthManagerWithUser(USER_A), new CompareMonthlyExpenseUseCase(new AggregateAnalyticsUseCase()),
                Runnable::run, clock); //executor chạy tại chỗ nên kết quả có ngay sau khi Room phát dữ liệu
        viewModel.getComparisonState().observeForever(state -> { }); //MediatorLiveData chỉ cập nhật khi có người quan sát
    }

    //Giao dịch chi của user-A, chưa xoá, giữa trưa theo ZONE
    private static TransactionEntity expense(String id, LocalDate date, String categoryId, long amount) {
        TransactionEntity entity = new TransactionEntity();
        entity.id = id;
        entity.userId = USER_A;
        entity.type = "expense";
        entity.categoryId = categoryId;
        entity.amount = amount;
        entity.occurredAt = date.atTime(12, 0).atZone(ZONE).toInstant().toEpochMilli();
        return entity;
    }

    //Bộ T4-1 (DP_02 mục 5.5), today = 2026-11-08
    private static List<TransactionEntity> dataT41() {
        List<TransactionEntity> all = new ArrayList<>();
        all.add(expense("t-1", LocalDate.of(2026, 11, 3), CAT_FOOD, 300_000L));
        all.add(expense("t-2", LocalDate.of(2026, 11, 5), CAT_FOOD, 200_000L));
        all.add(expense("t-3", LocalDate.of(2026, 11, 6), CAT_COMMUTE, 100_000L));
        all.add(expense("t-4", LocalDate.of(2026, 11, 9), CAT_FOOD, 50_000L)); //sau hôm nay: bị loại
        all.add(expense("t-5", LocalDate.of(2026, 10, 2), CAT_FOOD, 400_000L));
        all.add(expense("t-6", LocalDate.of(2026, 10, 7), CAT_COMMUTE, 150_000L));
        all.add(expense("t-7", LocalDate.of(2026, 10, 20), CAT_FOOD, 999_999L)); //sau ngày 8 của tháng trước: bị loại
        return all;
    }

    /**
     * TN4-U14
     * FakeTransactionRepository: (a) không có chi nào thì state Empty; (b) bộ T4-1 (today 2026-11-08) thì state Success với 2 dòng và tổng +50.000 (+9%).
     */
    @Test
    public void getComparisonState_noExpenseThenDataT41_emitsEmptyThenSuccess() {
        fakeTransactionRepository.allTransactions.setValue(new ArrayList<TransactionEntity>());
        assertTrue(viewModel.getComparisonState().getValue() instanceof UiState.Empty);

        fakeTransactionRepository.allTransactions.setValue(dataT41());

        UiState<MonthComparison> state = viewModel.getComparisonState().getValue();
        assertTrue(state instanceof UiState.Success);
        MonthComparison comparison = ((UiState.Success<MonthComparison>) state).data;
        assertEquals(2, comparison.categories.size());
        assertEquals(50_000L, comparison.deltaTotal);
        assertEquals(Integer.valueOf(9), comparison.percentTotal);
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
}