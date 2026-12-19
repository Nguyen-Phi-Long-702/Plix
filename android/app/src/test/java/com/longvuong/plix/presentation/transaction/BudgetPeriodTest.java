package com.longvuong.plix.presentation.transaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.longvuong.plix.data.local.entity.BudgetEntity;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.domain.usecase.budget.CalculateBudgetProgressUseCase;
import com.longvuong.plix.presentation.budget.BudgetListViewModel;
import com.longvuong.plix.presentation.common.UiState;

import org.junit.Rule;
import org.junit.Test;

import java.time.YearMonth;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BudgetPeriodTest {
    @Rule public InstantTaskExecutorRule executor = new InstantTaskExecutorRule();

    @Test
    public void changingMonthWaitsForNewBudgetsEvenIfTransactionsChange() {
        FakeTransactionRepository transactions = new FakeTransactionRepository();
        FakeBudgetRepository budgets = new FakeBudgetRepository() {
            @Override
            public LiveData<List<BudgetEntity>> getActiveByPeriod(String period) {
                return new MutableLiveData<>();
            }
        };
        BudgetListViewModel model = new BudgetListViewModel(budgets, transactions, null,
                new CalculateBudgetProgressUseCase(), null, null);
        model.getBudgetListState().observeForever(state -> {});
        model.shiftMonth(-1);
        transactions.allTransactions.setValue(Collections.emptyList());
        assertTrue(model.getBudgetListState().getValue() instanceof UiState.Loading);
    }

    @Test
    public void waitsForTransactionsInsteadOfShowingFullLimitAsRemaining() {
        FakeTransactionRepository transactions = new FakeTransactionRepository();
        FakeBudgetRepository budgets = new FakeBudgetRepository();
        BudgetEntity budget = new BudgetEntity();
        budget.id = "budget";
        budget.userId = "user";
        budget.limitAmount = 100000;
        budgets.activeBudgets.setValue(Collections.singletonList(budget));
        BudgetListViewModel model = new BudgetListViewModel(budgets, transactions, null,
                new CalculateBudgetProgressUseCase(), null, null);
        model.getBudgetListState().observeForever(state -> {});
        assertTrue(model.getBudgetListState().getValue() instanceof UiState.Loading);
        transactions.allTransactions.setValue(Collections.singletonList(expense(YearMonth.parse(model.getPeriod()), 25000)));
        assertEquals(25, model.getProgressByBudgetId().getValue().get("budget").percent);
    }

    @Test
    public void changingMonthUsesOnlyThatPeriodsBudgetAndExpenses() {
        FakeTransactionRepository transactions = new FakeTransactionRepository();
        FakeBudgetRepository budgets = new FakeBudgetRepository() {
            @Override
            public LiveData<List<BudgetEntity>> getActiveByPeriod(String period) {
                BudgetEntity budget = new BudgetEntity();
                budget.id = "budget-" + period;
                budget.period = period;
                budget.userId = "user";
                budget.limitAmount = 100000;
                return new MutableLiveData<>(Collections.singletonList(budget));
            }
        };
        BudgetListViewModel model = new BudgetListViewModel(budgets, transactions, null,
                new CalculateBudgetProgressUseCase(), null, null);
        YearMonth current = YearMonth.parse(model.getPeriod());
        YearMonth previous = current.minusMonths(1);
        transactions.allTransactions.setValue(Arrays.asList(expense(previous, 10000), expense(current, 45000)));
        model.getBudgetListState().observeForever(state -> {});

        assertEquals(45, model.getProgressByBudgetId().getValue().get("budget-" + current).percent);
        model.shiftMonth(-1);
        assertEquals(previous.toString(), model.getPeriod());
        assertFalse(model.getProgressByBudgetId().getValue().containsKey("budget-" + current));
        assertEquals(10, model.getProgressByBudgetId().getValue().get("budget-" + previous).percent);
        model.shiftMonth(1);
        assertEquals(45, model.getProgressByBudgetId().getValue().get("budget-" + current).percent);
        model.shiftMonth(1);
        assertEquals(0, model.getProgressByBudgetId().getValue().get("budget-" + current.plusMonths(1)).percent);
    }

    private static TransactionEntity expense(YearMonth period, long amount) {
        TransactionEntity expense = new TransactionEntity();
        expense.userId = "user";
        expense.type = "expense";
        expense.amount = amount;
        expense.occurredAt = CalculateBudgetProgressUseCase.periodStartAtMillis(period.toString());
        return expense;
    }
}
