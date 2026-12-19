package com.longvuong.plix.presentation.budget;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.longvuong.plix.R;
import com.longvuong.plix.data.local.entity.BudgetEntity;
import com.longvuong.plix.domain.usecase.budget.BudgetProgress;
import com.longvuong.plix.presentation.common.EmptyStateView;
import com.longvuong.plix.presentation.common.UiState;
import com.longvuong.plix.presentation.sync.SyncRefreshViewModel;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class BudgetListFragment extends Fragment {
    private static final long REFRESH_TIMEOUT_MS = 8_000L;
    private SwipeRefreshLayout swipeRefresh;
    private Runnable refreshTimeoutRunnable;
    private BudgetListViewModel viewModel;
    private BudgetProjectionViewModel projectionViewModel;
    private BudgetAdapter adapter;
    private RecyclerView recyclerBudgets;
    private View layoutStateLoading;
    private EmptyStateView viewEmptyState;
    private TextView textBudgetPeriod;
    private FloatingActionButton fabAddBudget;
    private MaterialButton btnTabBudget;
    private MaterialButton btnTabGoal;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_budget_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BudgetListViewModel.class);
        projectionViewModel = new ViewModelProvider(this).get(BudgetProjectionViewModel.class);
        bindViews(view);
        setupTabToggle();
        setupRecyclerView();
        setupSwipeRefresh(view);
        fabAddBudget.setOnClickListener(v -> navigateToAddBudget());
        viewEmptyState.setOnActionClickListener(v -> navigateToAddBudget());
        textBudgetPeriod.setText(viewModel.getPeriodLabel());
        view.findViewById(R.id.buttonPreviousMonth).setOnClickListener(v -> changeMonth(-1));
        view.findViewById(R.id.buttonNextMonth).setOnClickListener(v -> changeMonth(1));
        viewModel.getBudgetListState().observe(getViewLifecycleOwner(), this::renderState);
        viewModel.getProgressByBudgetId().observe(getViewLifecycleOwner(), adapter::submitProgress);
        viewModel.getProgressByBudgetId().observe(getViewLifecycleOwner(), progress -> refreshProjection());
        projectionViewModel.getProjectionByBudgetId().observe(getViewLifecycleOwner(), adapter::submitProjection);
        viewModel.getActiveCategories().observe(getViewLifecycleOwner(), adapter::submitCategories);
        viewModel.getDeleteState().observe(getViewLifecycleOwner(), this::renderDeleteState);
    }

    private void bindViews(View view) {
        recyclerBudgets = view.findViewById(R.id.recyclerBudgets);
        layoutStateLoading = view.findViewById(R.id.layoutStateLoading);
        viewEmptyState = view.findViewById(R.id.viewEmptyState);
        textBudgetPeriod = view.findViewById(R.id.textBudgetPeriod);
        fabAddBudget = view.findViewById(R.id.fabAddBudget);
        btnTabBudget = view.findViewById(R.id.btnTabBudget);
        btnTabGoal = view.findViewById(R.id.btnTabGoal);
    }

    private void setupTabToggle() {
        btnTabBudget.setSelected(true);
        btnTabGoal.setOnClickListener(v -> {
            NavOptions options = new NavOptions.Builder()
                    .setPopUpTo(R.id.budgetGoalFragment, true)
                    .build();
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_budgetGoalFragment_to_goalListFragment, null, options);
        });
    }

    private void setupSwipeRefresh(View view) {
        SyncRefreshViewModel syncRefreshViewModel = new ViewModelProvider(this).get(SyncRefreshViewModel.class);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.primary);
        //chỉ cho kéo khi danh sách đang ở đầu; recycler đang ẩn (Loading/Empty) coi như ở đầu nên danh sách trống vẫn kéo được
        swipeRefresh.setOnChildScrollUpCallback((parent, child) ->
                recyclerBudgets.getVisibility() == View.VISIBLE && recyclerBudgets.canScrollVertically(-1));
        refreshTimeoutRunnable = syncRefreshViewModel::onRefreshTimeout;
        swipeRefresh.setOnRefreshListener(() -> {
            syncRefreshViewModel.requestRefresh();
            //offline: ViewModel không bật refreshing nên vòng quay do thao tác kéo phải được tắt tại đây
            swipeRefresh.setRefreshing(Boolean.TRUE.equals(syncRefreshViewModel.getRefreshing().getValue()));
            swipeRefresh.postDelayed(refreshTimeoutRunnable, REFRESH_TIMEOUT_MS);
        });
        syncRefreshViewModel.getRefreshing().observe(getViewLifecycleOwner(), refreshing ->
                swipeRefresh.setRefreshing(Boolean.TRUE.equals(refreshing)));
        syncRefreshViewModel.getEvent().observe(getViewLifecycleOwner(), event -> {
            if (event == null) {
                return;
            }
            Snackbar.make(requireActivity().findViewById(android.R.id.content), event.message, Snackbar.LENGTH_SHORT).show();
            syncRefreshViewModel.onEventHandled();
        });
    }

    @Override
    public void onDestroyView() {
        swipeRefresh.removeCallbacks(refreshTimeoutRunnable);
        super.onDestroyView();
    }

    private void setupRecyclerView() {
        adapter = new BudgetAdapter(new BudgetAdapter.OnBudgetActionListener() {
            @Override
            public void onBudgetClick(BudgetEntity budget) {
                navigateToEditBudget(budget);
            }

            @Override
            public void onDeleteBudget(BudgetEntity budget, String displayName) {
                showDeleteConfirmationDialog(budget, displayName);
            }
        });
        recyclerBudgets.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerBudgets.setAdapter(adapter);
    }

    private void changeMonth(int offset) {
        viewModel.shiftMonth(offset);
        textBudgetPeriod.setText(viewModel.getPeriodLabel());
    }

    private void navigateToAddBudget() {
        Bundle args = new Bundle();
        args.putString(AddEditBudgetViewModel.ARG_PERIOD, viewModel.getPeriod());
        Navigation.findNavController(requireView()).navigate(R.id.action_budgetGoalFragment_to_addEditBudgetFragment, args);
    }

    private void navigateToEditBudget(BudgetEntity budget) {
        Bundle args = new Bundle();
        args.putString(AddEditBudgetViewModel.ARG_BUDGET_ID, budget.id);
        Navigation.findNavController(requireView()).navigate(R.id.action_budgetGoalFragment_to_addEditBudgetFragment, args);
    }

    private void showDeleteConfirmationDialog(BudgetEntity budget, String displayName) {
        YearMonth period = YearMonth.parse(budget.period);
        String message = "Ngân sách kỳ Tháng " + period.getMonthValue() + " / " + period.getYear()
                + " với hạn mức " + formatCurrency(budget.limitAmount)
                + " sẽ bị xoá. Các giao dịch liên quan không bị ảnh hưởng. Hành động này không thể hoàn tác.";
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xoá ngân sách \"" + displayName + "\"?")
                .setMessage(message)
                .setNegativeButton("Huỷ", null)
                .setPositiveButton("Xoá", (d, which) -> viewModel.deleteBudget(budget))
                .show();
    }

    private void renderDeleteState(UiState<Void> state) {
        if (state instanceof UiState.Success) {
            Snackbar.make(requireActivity().findViewById(android.R.id.content), "Đã xoá ngân sách", Snackbar.LENGTH_SHORT).show();
            viewModel.onDeleteStateHandled();
        } else if (state instanceof UiState.Error) {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    ((UiState.Error<Void>) state).message, Snackbar.LENGTH_LONG).show();
            viewModel.onDeleteStateHandled();
        }
    }

    private String formatCurrency(long amount) {
        return NumberFormat.getInstance(new Locale("vi", "VN")).format(amount) + "đ";
    }

    private void renderState(UiState<List<BudgetEntity>> state) {
        layoutStateLoading.setVisibility(state instanceof UiState.Loading ? View.VISIBLE : View.GONE);
        viewEmptyState.setVisibility(state instanceof UiState.Empty ? View.VISIBLE : View.GONE);
        boolean hasData = state instanceof UiState.Success;
        recyclerBudgets.setVisibility(hasData ? View.VISIBLE : View.GONE);
        requireView().findViewById(R.id.textBudgetScope).setVisibility(hasData ? View.VISIBLE : View.GONE);
        if (hasData) {
            adapter.submitList(((UiState.Success<List<BudgetEntity>>) state).data);
        }
        refreshProjection();
    }

    //Nối hai ViewModel: dự báo cần cả danh sách ngân sách lẫn tiến độ chi tiêu, mà BudgetListViewModel phát hai thứ này ở hai LiveData riêng
    //(tiến độ được phát trước danh sách) nên phải tính lại khi một trong hai đổi
    private void refreshProjection() {
        UiState<List<BudgetEntity>> state = viewModel.getBudgetListState().getValue();
        List<BudgetEntity> budgets = state instanceof UiState.Success
                ? ((UiState.Success<List<BudgetEntity>>) state).data : new ArrayList<>();
        Map<String, BudgetProgress> progress = viewModel.getProgressByBudgetId().getValue();
        projectionViewModel.project(budgets, progress != null ? progress : new HashMap<>(), LocalDate.now());
    }
}
