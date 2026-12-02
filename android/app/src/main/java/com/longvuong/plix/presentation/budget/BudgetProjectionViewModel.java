package com.longvuong.plix.presentation.budget;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.data.local.entity.BudgetEntity;
import com.longvuong.plix.domain.usecase.budget.BudgetProgress;
import com.longvuong.plix.domain.usecase.budget.BudgetProjection;
import com.longvuong.plix.domain.usecase.budget.ProjectBudgetExhaustionUseCase;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

//Dự báo ngày chạm hạn mức cho từng ngân sách của tháng hiện tại trong danh sách Ngân sách (FIN-15).
//Chi tiêu lấy từ BudgetProgress.spentAmount mà BudgetListViewModel đã tính, không tính lại; chỉ tính trên máy, không gọi mạng, không log số tiền
@HiltViewModel
public class BudgetProjectionViewModel extends ViewModel {
    private final ProjectBudgetExhaustionUseCase projectBudgetExhaustionUseCase;

    //budgetId -> dự báo; ngân sách không đủ điều kiện dự báo thì không có mục trong map
    private final MutableLiveData<Map<String, BudgetProjection>> projectionByBudgetId = new MutableLiveData<>(new HashMap<>());

    @Inject
    public BudgetProjectionViewModel(ProjectBudgetExhaustionUseCase projectBudgetExhaustionUseCase) {
        this.projectBudgetExhaustionUseCase = projectBudgetExhaustionUseCase;
    }

    public LiveData<Map<String, BudgetProjection>> getProjectionByBudgetId() {
        return projectionByBudgetId;
    }

    //Fragment gọi mỗi khi danh sách ngân sách hoặc tiến độ chi tiêu thay đổi; today do Fragment truyền vào
    public void project(List<BudgetEntity> budgets, Map<String, BudgetProgress> progressByBudgetId, LocalDate today) {
        Map<String, BudgetProjection> result = new HashMap<>();
        for (BudgetEntity budget : budgets) {
            BudgetProgress progress = progressByBudgetId.get(budget.id);
            if (progress == null) {
                continue; //chưa có tiến độ cho ngân sách này
            }
            BudgetProjection projection = projectBudgetExhaustionUseCase.execute(
                    budget.limitAmount, progress.spentAmount, today, YearMonth.parse(budget.period));
            if (projection != null) {
                result.put(budget.id, projection);
            }
        }
        projectionByBudgetId.setValue(result);
    }
}