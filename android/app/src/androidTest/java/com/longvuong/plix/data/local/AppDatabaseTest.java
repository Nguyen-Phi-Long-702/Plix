package com.longvuong.plix.data.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.longvuong.plix.data.local.entity.BudgetEntity;
import com.longvuong.plix.data.local.entity.CategoryEntity;
import com.longvuong.plix.data.local.entity.CorrectionEntity;
import com.longvuong.plix.data.local.entity.GoalEntity;
import com.longvuong.plix.data.local.entity.TransactionEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class AppDatabaseTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private AppDatabase database;

    @Before
    public void createDatabase() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase.class).addCallback(AppDatabase.SEED_CATEGORIES_CALLBACK).allowMainThreadQueries().build();
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    @Test
    public void seedCategories_insertsExactly12RowsOnCreate() {
        assertEquals(12, database.categoryDao().countAll());
    }

    @Test
    public void transaction_insertAndGetById_returnsSameData() {
        TransactionEntity entity = new TransactionEntity();
        entity.id = "tx-1";
        entity.userId = "user-1";
        entity.amount = 50000;
        entity.type = "expense";
        entity.occurredAt = 1735500000000L;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;

        database.transactionDao().insert(entity);
        TransactionEntity loaded = database.transactionDao().getById("tx-1");

        assertNotNull(loaded);
        assertEquals("user-1", loaded.userId);
        assertEquals(50000, loaded.amount);
    }

    @Test
    public void budget_insertAndGetById_returnsSameData() {
        BudgetEntity entity = new BudgetEntity();
        entity.id = "budget-1";
        entity.userId = "user-1";
        entity.period = "2026-09";
        entity.limitAmount = 5000000;
        entity.thresholdPercent = 80;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;

        database.budgetDao().insert(entity);
        BudgetEntity loaded = database.budgetDao().getById("budget-1");

        assertNotNull(loaded);
        assertEquals("2026-09", loaded.period);
    }

    @Test
    public void goal_insertAndGetById_returnsSameData() {
        GoalEntity entity = new GoalEntity();
        entity.id = "goal-1";
        entity.userId = "user-1";
        entity.name = "Mua xe";
        entity.targetAmount = 100000000;
        entity.currentAmount = 0;
        entity.deadline = 1767225600000L;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;

        database.goalDao().insert(entity);
        GoalEntity loaded = database.goalDao().getById("goal-1");

        assertNotNull(loaded);
        assertEquals("Mua xe", loaded.name);
    }

    @Test
    public void correction_insertAndGetById_returnsSameData() {
        CorrectionEntity entity = new CorrectionEntity();
        entity.id = "corr-1";
        entity.userId = "user-1";
        entity.transactionId = "tx-1";
        entity.correctedCategoryId = "sys_an_uong";
        entity.createdAt = 1735500000000L;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;

        database.correctionDao().insert(entity);
        CorrectionEntity loaded = database.correctionDao().getById("corr-1");

        assertNotNull(loaded);
        assertEquals("sys_an_uong", loaded.correctedCategoryId);
    }

    @Test
    public void category_sameNameDifferentType_bothInsertSuccessfully() {
        CategoryEntity expenseCategory = new CategoryEntity();
        expenseCategory.id = "cat-gift-expense";
        expenseCategory.userId = "user-1";
        expenseCategory.name = "Quà tặng";
        expenseCategory.type = "expense";
        expenseCategory.updatedAt = 1735500000000L;
        expenseCategory.syncStatus = "pending";
        expenseCategory.isDeleted = false;

        CategoryEntity incomeCategory = new CategoryEntity();
        incomeCategory.id = "cat-gift-income";
        incomeCategory.userId = "user-1";
        incomeCategory.name = "Quà tặng";
        incomeCategory.type = "income";
        incomeCategory.updatedAt = 1735500000000L;
        incomeCategory.syncStatus = "pending";
        incomeCategory.isDeleted = false;

        database.categoryDao().insert(expenseCategory);
        database.categoryDao().insert(incomeCategory);

        assertNotNull(database.categoryDao().getById("cat-gift-expense"));
        assertNotNull(database.categoryDao().getById("cat-gift-income"));
    }

    @Test(expected = SQLiteConstraintException.class)
    public void category_exactDuplicateNameAndType_throwsConstraintException() {
        CategoryEntity first = new CategoryEntity();
        first.id = "cat-dup-1";
        first.userId = "user-1";
        first.name = "Trùng tên";
        first.type = "expense";
        first.updatedAt = 1735500000000L;
        first.syncStatus = "pending";
        first.isDeleted = false;

        CategoryEntity duplicate = new CategoryEntity();
        duplicate.id = "cat-dup-2";
        duplicate.userId = "user-1";
        duplicate.name = "Trùng tên";
        duplicate.type = "expense";
        duplicate.updatedAt = 1735500000000L;
        duplicate.syncStatus = "pending";
        duplicate.isDeleted = false;

        database.categoryDao().insert(first);
        database.categoryDao().insert(duplicate);
    }

    @Test
    public void transaction_softDeletedAfterUpdate_excludedFromGetAllOnceButStillRetrievableById() {
        TransactionEntity entity = new TransactionEntity();
        entity.id = "tx-soft-delete";
        entity.userId = "user-1";
        entity.amount = 20000;
        entity.type = "expense";
        entity.occurredAt = 1735500000000L;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;
        database.transactionDao().insert(entity);

        assertEquals(1, database.transactionDao().getAllOnce().size());

        entity.isDeleted = true;
        entity.updatedAt = 1735500100000L;
        database.transactionDao().update(entity);

        assertEquals(0, database.transactionDao().getAllOnce().size());
        TransactionEntity stillThere = database.transactionDao().getById("tx-soft-delete");
        assertNotNull(stillThere);
        assertTrue(stillThere.isDeleted);
    }

    @Test
    public void category_softDeletedAfterUpdate_excludedFromActiveCategoriesButStillRetrievableById() throws InterruptedException {
        CategoryEntity entity = new CategoryEntity();
        entity.id = "cat-soft-delete";
        entity.userId = "user-1";
        entity.name = "Danh mục sẽ xoá";
        entity.type = "expense";
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;
        database.categoryDao().insert(entity);

        List<CategoryEntity> beforeDelete = getOrAwaitValue(database.categoryDao().getActiveCategories());
        assertEquals(13, beforeDelete.size());

        entity.isDeleted = true;
        entity.updatedAt = 1735500100000L;
        database.categoryDao().update(entity);

        List<CategoryEntity> afterDelete = getOrAwaitValue(database.categoryDao().getActiveCategories());
        assertEquals(12, afterDelete.size());
        assertEquals(13, database.categoryDao().countAll());
        assertNotNull(database.categoryDao().getById("cat-soft-delete"));
    }

    @Test
    public void budget_softDeletedAfterUpdate_excludedFromActiveByPeriodButStillRetrievableById() throws InterruptedException {
        BudgetEntity entity = new BudgetEntity();
        entity.id = "budget-soft-delete";
        entity.userId = "user-1";
        entity.period = "2026-09";
        entity.limitAmount = 3000000;
        entity.thresholdPercent = 80;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;
        database.budgetDao().insert(entity);

        List<BudgetEntity> beforeDelete = getOrAwaitValue(database.budgetDao().getActiveByPeriod("user-1", "2026-09"));
        assertEquals(1, beforeDelete.size());

        entity.isDeleted = true;
        entity.updatedAt = 1735500100000L;
        database.budgetDao().update(entity);

        List<BudgetEntity> afterDelete = getOrAwaitValue(database.budgetDao().getActiveByPeriod("user-1", "2026-09"));
        assertEquals(0, afterDelete.size());
        assertNotNull(database.budgetDao().getById("budget-soft-delete"));
    }

    @Test
    public void budget_activeByPeriod_returnsOnlyBudgetsOfGivenUser() throws InterruptedException {
        BudgetEntity budgetOfUser1 = new BudgetEntity();
        budgetOfUser1.id = "budget-user-1";
        budgetOfUser1.userId = "user-1";
        budgetOfUser1.period = "2026-11";
        budgetOfUser1.limitAmount = 3000000;
        budgetOfUser1.thresholdPercent = 80;
        budgetOfUser1.updatedAt = 1735500000000L;
        budgetOfUser1.syncStatus = "pending";
        budgetOfUser1.isDeleted = false;
        database.budgetDao().insert(budgetOfUser1);

        BudgetEntity budgetOfUser2 = new BudgetEntity();
        budgetOfUser2.id = "budget-user-2";
        budgetOfUser2.userId = "user-2";
        budgetOfUser2.period = "2026-11";
        budgetOfUser2.limitAmount = 300000;
        budgetOfUser2.thresholdPercent = 80;
        budgetOfUser2.updatedAt = 1735500000000L;
        budgetOfUser2.syncStatus = "pending";
        budgetOfUser2.isDeleted = false;
        database.budgetDao().insert(budgetOfUser2);

        List<BudgetEntity> ofUser2 = getOrAwaitValue(database.budgetDao().getActiveByPeriod("user-2", "2026-11"));
        assertEquals(1, ofUser2.size());
        assertEquals("budget-user-2", ofUser2.get(0).id);
        assertTrue(getOrAwaitValue(database.budgetDao().getActiveByPeriod("user-3", "2026-11")).isEmpty());
    }

    @Test
    public void goal_softDeletedAfterUpdate_excludedFromActiveGoalsButStillRetrievableById() throws InterruptedException {
        GoalEntity entity = new GoalEntity();
        entity.id = "goal-soft-delete";
        entity.userId = "user-1";
        entity.name = "Mục tiêu sẽ xoá";
        entity.targetAmount = 50000000;
        entity.currentAmount = 0;
        entity.deadline = 1767225600000L;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = false;
        database.goalDao().insert(entity);

        List<GoalEntity> beforeDelete = getOrAwaitValue(database.goalDao().getActiveGoals());
        assertEquals(1, beforeDelete.size());

        entity.isDeleted = true;
        entity.updatedAt = 1735500100000L;
        database.goalDao().update(entity);

        List<GoalEntity> afterDelete = getOrAwaitValue(database.goalDao().getActiveGoals());
        assertEquals(0, afterDelete.size());
        assertNotNull(database.goalDao().getById("goal-soft-delete"));
    }

    @Test
    public void budget_findDeletedCategoryBudget_returnsOnlySoftDeletedRowWithSameKey() {
        BudgetEntity entity = new BudgetEntity();
        entity.id = "budget-deleted";
        entity.userId = "user-1";
        entity.period = "2026-10";
        entity.categoryId = "sys_an_uong";
        entity.limitAmount = 3000000;
        entity.thresholdPercent = 80;
        entity.updatedAt = 1735500000000L;
        entity.syncStatus = "pending";
        entity.isDeleted = true;
        database.budgetDao().insert(entity);

        BudgetEntity found = database.budgetDao().findDeletedCategoryBudget("user-1", "2026-10", "sys_an_uong");
        assertNotNull(found);
        assertEquals("budget-deleted", found.id);
        assertNull(database.budgetDao().findCategoryBudgetByUserAndPeriod("user-1", "2026-10", "sys_an_uong"));
        assertNull(database.budgetDao().findDeletedCategoryBudget("user-1", "2026-11", "sys_an_uong"));
    }

    @Test
    public void allFiveTables_softDeletedPendingRecord_stillReturnedByGetPendingSync() {
        TransactionEntity transaction = new TransactionEntity();
        transaction.id = "tx-pending-deleted";
        transaction.userId = "user-1";
        transaction.amount = 20000;
        transaction.type = "expense";
        transaction.occurredAt = 1735500000000L;
        transaction.updatedAt = 1735500100000L;
        transaction.syncStatus = "pending";
        transaction.isDeleted = true;
        database.transactionDao().insert(transaction);

        CategoryEntity category = new CategoryEntity();
        category.id = "cat-pending-deleted";
        category.userId = "user-1";
        category.name = "Danh mục đã xoá";
        category.type = "expense";
        category.updatedAt = 1735500100000L;
        category.syncStatus = "pending";
        category.isDeleted = true;
        database.categoryDao().insert(category);

        BudgetEntity budget = new BudgetEntity();
        budget.id = "budget-pending-deleted";
        budget.userId = "user-1";
        budget.period = "2026-10";
        budget.limitAmount = 3000000;
        budget.thresholdPercent = 80;
        budget.updatedAt = 1735500100000L;
        budget.syncStatus = "pending";
        budget.isDeleted = true;
        database.budgetDao().insert(budget);

        GoalEntity goal = new GoalEntity();
        goal.id = "goal-pending-deleted";
        goal.userId = "user-1";
        goal.name = "Mục tiêu đã xoá";
        goal.targetAmount = 50000000;
        goal.deadline = 1767225600000L;
        goal.updatedAt = 1735500100000L;
        goal.syncStatus = "pending";
        goal.isDeleted = true;
        database.goalDao().insert(goal);

        CorrectionEntity correction = new CorrectionEntity();
        correction.id = "corr-pending-deleted";
        correction.userId = "user-1";
        correction.transactionId = "tx-pending-deleted";
        correction.correctedCategoryId = "sys_an_uong";
        correction.createdAt = 1735500000000L;
        correction.updatedAt = 1735500100000L;
        correction.syncStatus = "pending";
        correction.isDeleted = true;
        database.correctionDao().insert(correction);

        assertTrue(onlyElement(database.transactionDao().getPendingSync("user-1")).isDeleted);
        assertTrue(onlyElement(database.categoryDao().getPendingSync("user-1")).isDeleted);
        assertTrue(onlyElement(database.budgetDao().getPendingSync("user-1")).isDeleted);
        assertTrue(onlyElement(database.goalDao().getPendingSync("user-1")).isDeleted);
        assertTrue(onlyElement(database.correctionDao().getPendingSync("user-1")).isDeleted);
    }
    private static final long SIMILAR_DAY_START = 1_000_000L;
    private static final long SIMILAR_DAY_END = 2_000_000L; //đầu ngày kế tiếp, không thuộc khoảng

    @Test
    public void searchVietnameseIgnoresCaseAndTreatsWildcardsLiterally() throws InterruptedException {
        TransactionEntity food = similarCandidate("food", 45000, "sys_an_uong", 10L, false);
        food.note = "Bữa trưa [1] 5%!";
        database.transactionDao().insert(food);
        database.transactionDao().insert(similarCandidate("travel", 30000, "sys_di_chuyen", 11L, false));
        for (String query : new String[] {"ăn uống", "ĂN UỐNG", "BỮA", "5%", "[1]", "%", "%!", "!"}) {
            List<TransactionEntity> rows = getOrAwaitValue(database.transactionDao().searchByNote(query));
            assertEquals(query, 1, rows.size());
            assertEquals("food", rows.get(0).id);
        }
        for (String query : new String[] {"*", "?", "_"}) {
            assertTrue(query, getOrAwaitValue(database.transactionDao().searchByNote(query)).isEmpty());
        }
    }

    @Test
    public void searchMatchesActiveCategoryOrNoteWithoutDuplicates() throws InterruptedException {
        TransactionEntity food = similarCandidate("food", 45000, "sys_an_uong", 10L, false);
        food.note = "Bữa trưa";
        database.transactionDao().insert(food);
        database.transactionDao().insert(similarCandidate("old", 30000, "sys_an_uong", 11L, true));
        List<TransactionEntity> byName = getOrAwaitValue(database.transactionDao().searchByNote("Ăn uống"));
        assertEquals(1, byName.size());
        assertEquals("food", byName.get(0).id);
        assertEquals(1, getOrAwaitValue(database.transactionDao().searchByNote("trưa")).size());
    }

    private TransactionEntity similarCandidate(String id, long amount, String categoryId, long occurredAt, boolean isDeleted) {
        TransactionEntity entity = new TransactionEntity();
        entity.id = id;
        entity.userId = "user-1";
        entity.amount = amount;
        entity.type = "expense";
        entity.categoryId = categoryId;
        entity.occurredAt = occurredAt;
        entity.updatedAt = occurredAt;
        entity.syncStatus = "pending";
        entity.isDeleted = isDeleted;
        return entity;
    }

    @Test
    public void transaction_findSimilar_sameAmountCategoryAndDay_returnsThatTransaction() {
        database.transactionDao().insert(similarCandidate("tx-similar", 45000, "sys_an_uong", SIMILAR_DAY_START + 500_000L, false));

        TransactionEntity found = database.transactionDao().findSimilar(45000, "sys_an_uong", SIMILAR_DAY_START, SIMILAR_DAY_END);

        assertNotNull(found);
        assertEquals("tx-similar", found.id);
    }

    @Test
    public void transaction_findSimilar_differentAmountOrCategory_returnsNull() {
        database.transactionDao().insert(similarCandidate("tx-similar", 45000, "sys_an_uong", SIMILAR_DAY_START + 500_000L, false));

        assertNull(database.transactionDao().findSimilar(46000, "sys_an_uong", SIMILAR_DAY_START, SIMILAR_DAY_END));
        assertNull(database.transactionDao().findSimilar(45000, "sys_di_chuyen", SIMILAR_DAY_START, SIMILAR_DAY_END));
    }

    @Test
    public void transaction_findSimilar_dayRangeIncludesStartButExcludesEnd() {
        database.transactionDao().insert(similarCandidate("tx-at-start", 1000, "sys_an_uong", SIMILAR_DAY_START, false));
        database.transactionDao().insert(similarCandidate("tx-at-end", 2000, "sys_an_uong", SIMILAR_DAY_END, false));
        database.transactionDao().insert(similarCandidate("tx-before-start", 3000, "sys_an_uong", SIMILAR_DAY_START - 1, false));

        TransactionEntity atStart = database.transactionDao().findSimilar(1000, "sys_an_uong", SIMILAR_DAY_START, SIMILAR_DAY_END);
        assertNotNull(atStart);
        assertEquals("tx-at-start", atStart.id);
        assertNull(database.transactionDao().findSimilar(2000, "sys_an_uong", SIMILAR_DAY_START, SIMILAR_DAY_END));
        assertNull(database.transactionDao().findSimilar(3000, "sys_an_uong", SIMILAR_DAY_START, SIMILAR_DAY_END));
    }

    @Test
    public void transaction_findSimilar_softDeletedTransaction_isIgnored() {
        database.transactionDao().insert(similarCandidate("tx-deleted", 45000, "sys_an_uong", SIMILAR_DAY_START + 500_000L, true));

        assertNull(database.transactionDao().findSimilar(45000, "sys_an_uong", SIMILAR_DAY_START, SIMILAR_DAY_END));
    }

    @Test
    public void transaction_findSimilar_severalMatches_returnsLatestOne() {
        database.transactionDao().insert(similarCandidate("tx-early", 45000, "sys_an_uong", SIMILAR_DAY_START + 100_000L, false));
        database.transactionDao().insert(similarCandidate("tx-late", 45000, "sys_an_uong", SIMILAR_DAY_START + 900_000L, false));

        TransactionEntity found = database.transactionDao().findSimilar(45000, "sys_an_uong", SIMILAR_DAY_START, SIMILAR_DAY_END);

        assertNotNull(found);
        assertEquals("tx-late", found.id);
    }
    private <T> T onlyElement(List<T> list) {
        assertEquals(1, list.size());
        return list.get(0);
    }

    private <T> T getOrAwaitValue(LiveData<T> liveData) throws InterruptedException {
        final Object[] holder = new Object[1];
        final CountDownLatch latch = new CountDownLatch(1);
        Observer<T> observer = new Observer<T>() {
            @Override
            public void onChanged(T value) {
                holder[0] = value;
                latch.countDown();
                liveData.removeObserver(this);
            }
        };
        liveData.observeForever(observer);
        if (!latch.await(2, TimeUnit.SECONDS)) {
            throw new RuntimeException("LiveData khong tra ve gia tri nao trong 2 giay.");
        }
        @SuppressWarnings("unchecked")
        T result = (T) holder[0];
        return result;
    }
}
