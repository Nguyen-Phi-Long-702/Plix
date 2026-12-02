package com.longvuong.plix.presentation.budget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.longvuong.plix.data.local.entity.BudgetEntity;
import com.longvuong.plix.domain.usecase.budget.BudgetProgress;
import com.longvuong.plix.domain.usecase.budget.BudgetProjection;
import com.longvuong.plix.domain.usecase.budget.ProjectBudgetExhaustionUseCase;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BudgetProjectionViewModelTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 10); //hôm nay là ngày 10 của kỳ 2026-11

    private BudgetProjectionViewModel viewModel;

    @Before
    public void setUp() {
        viewModel = new BudgetProjectionViewModel(new ProjectBudgetExhaustionUseCase());
    }

    //Ngân sách tổng (categoryId null) của kỳ 2026-11
    private static BudgetEntity overallBudget(String id, long limitAmount) {
        BudgetEntity entity = new BudgetEntity();
        entity.id = id;
        entity.userId = "user-1";
        entity.period = "2026-11";
        entity.categoryId = null;
        entity.limitAmount = limitAmount;
        entity.thresholdPercent = 80;
        entity.updatedAt = 0L;
        entity.syncStatus = "synced";
        entity.isDeleted = false;
        return entity;
    }

    /**
     * TN4-U15
     * Ngân sách tổng 3.000.000 kỳ 2026-11, today ngày 10, đã chi 2.000.000: map chứa đúng ngày 15 (2026-11-15) cho ngân sách đó;
     * ngân sách đã vượt hạn mức (hạn mức 1.000.000, đã chi 1.200.000) không có mục trong map.
     */
    @Test
    public void project_onTrackBudgetGetsDay15_exceededBudgetHasNoEntry() {
        BudgetEntity onTrack = overallBudget("budget-on-track", 3_000_000L);
        BudgetEntity exceeded = overallBudget("budget-exceeded", 1_000_000L);
        List<BudgetEntity> budgets = new ArrayList<>();
        budgets.add(onTrack);
        budgets.add(exceeded);
        Map<String, BudgetProgress> progressByBudgetId = new HashMap<>();
        progressByBudgetId.put(onTrack.id, new BudgetProgress(2_000_000L, 67));
        progressByBudgetId.put(exceeded.id, new BudgetProgress(1_200_000L, 120));

        viewModel.project(budgets, progressByBudgetId, TODAY);

        Map<String, BudgetProjection> result = viewModel.getProjectionByBudgetId().getValue();
        assertNotNull(result);
        assertEquals(1, result.size());
        BudgetProjection projection = result.get(onTrack.id);
        assertNotNull(projection);
        assertEquals(15, projection.exhaustionDay);
        assertEquals(LocalDate.of(2026, 11, 15), projection.exhaustionDate);
        assertFalse(result.containsKey(exceeded.id));
    }
}