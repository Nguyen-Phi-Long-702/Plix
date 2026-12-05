package com.longvuong.plix.presentation.transaction;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.longvuong.plix.R;
import com.longvuong.plix.domain.usecase.transaction.RecurringCandidate;
import com.longvuong.plix.presentation.common.EmptyStateView;
import com.longvuong.plix.presentation.common.ExpandableFabView;
import com.longvuong.plix.presentation.common.UiState;
import com.longvuong.plix.presentation.sync.SyncRefreshViewModel;

import java.text.NumberFormat;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class HomeFragment extends Fragment {
    private static final long REFRESH_TIMEOUT_MS = 8_000L;
    private SwipeRefreshLayout swipeRefresh;
    private Runnable refreshTimeoutRunnable;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        HomeViewModel viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        setupSwipeRefresh(view);
        setupRecurringSuggestion(view);

        ExpandableFabView expandableFab = view.findViewById(R.id.expandableFab);
        expandableFab.setOnAddTransactionClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.action_homeFragment_to_addEditTransactionFragment));
        expandableFab.setOnQuickAddClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.action_homeFragment_to_quickAddNlFragment));
        //nav_graph.xml chưa có action từ Home sang Quét hoá đơn nên đi thẳng tới màn đích theo id; mục này hiện cả khi offline
        expandableFab.setOnScanReceiptClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.receiptScanFragment));
        viewModel.getQuickAddVisible().observe(getViewLifecycleOwner(), visible ->
                expandableFab.setQuickAddVisible(visible));

        EmptyStateView emptyHome = view.findViewById(R.id.emptyHome);
        emptyHome.setOnActionClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.action_homeFragment_to_addEditTransactionFragment));

        view.findViewById(R.id.textViewAllTransactions).setOnClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.action_homeFragment_to_transactionListFragment));

        view.findViewById(R.id.textViewAllBudgets).setOnClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.action_homeFragment_to_budgetGoalGraph));

        RecentTransactionAdapter recentAdapter = new RecentTransactionAdapter();
        RecyclerView recyclerRecent = view.findViewById(R.id.recyclerRecentTransactions);
        recyclerRecent.setAdapter(recentAdapter);

        View layoutLoading = view.findViewById(R.id.layoutHomeLoading);
        View scrollHome = view.findViewById(R.id.scrollHome);
        viewModel.getHomeState().observe(getViewLifecycleOwner(), state -> {
            layoutLoading.setVisibility(state instanceof UiState.Loading ? View.VISIBLE : View.GONE);
            emptyHome.setVisibility(state instanceof UiState.Empty ? View.VISIBLE : View.GONE);
            scrollHome.setVisibility(state instanceof UiState.Success ? View.VISIBLE : View.GONE);
            swipeRefresh.setEnabled(state instanceof UiState.Success);
            if (state instanceof UiState.Success) {
                bindHome(view, ((UiState.Success<HomeUiModel>) state).data, recentAdapter);
            }
        });
    }

    private void setupSwipeRefresh(View view) {
        SyncRefreshViewModel syncRefreshViewModel = new ViewModelProvider(this).get(SyncRefreshViewModel.class);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.primary);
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
    //Thẻ gợi ý giao dịch định kỳ (FIN-18, FIN-19): Fragment chỉ hiển thị; việc tính ứng viên nằm ở RecurringSuggestionViewModel, không gọi mạng
    private void setupRecurringSuggestion(View view) {
        RecurringSuggestionViewModel suggestionViewModel =
                new ViewModelProvider(this).get(RecurringSuggestionViewModel.class);
        View cardRecurringSuggestion = view.findViewById(R.id.cardRecurringSuggestion);
        TextView textDetail = view.findViewById(R.id.textRecurringSuggestionDetail);

        //chỉ Success mới hiện thẻ; Loading, Empty (không có ứng viên hoặc vừa bấm Bỏ qua) và Error đều ẩn thẻ
        suggestionViewModel.getSuggestion().observe(getViewLifecycleOwner(), state -> {
            boolean hasCandidate = state instanceof UiState.Success;
            cardRecurringSuggestion.setVisibility(hasCandidate ? View.VISIBLE : View.GONE);
            if (hasCandidate) {
                RecurringCandidate candidate = ((UiState.Success<RecurringCandidate>) state).data;
                textDetail.setText(buildRecurringSuggestionDetail(candidate));
            }
        });

        view.findViewById(R.id.buttonCreateRecurring).setOnClickListener(v -> {
            RecurringPrefill prefill = suggestionViewModel.accept();
            if (prefill == null) {
                return;
            }
            //chưa tạo mẫu nào ở đây: chỉ khi người dùng bấm Lưu giao dịch trên form thì mẫu định kỳ mới được tạo
            Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_addEditTransactionFragment,
                    TransactionPrefillArgs.toBundle(prefill.amount, prefill.type, prefill.occurredAt, prefill.note,
                            prefill.categoryId, prefill.recurringDay));
        });
        view.findViewById(R.id.buttonDismissRecurring).setOnClickListener(v -> suggestionViewModel.dismiss());
    }

    //Ví dụ: "Netflix: 3 tháng liên tiếp, khoảng 260.000đ vào ngày 5"; không có ghi chú thì dùng "Khoản chi" hoặc "Khoản thu" theo loại
    private String buildRecurringSuggestionDetail(RecurringCandidate candidate) {
        boolean hasNote = candidate.note != null && !candidate.note.trim().isEmpty();
        String label = hasNote ? candidate.note.trim() : ("income".equals(candidate.type) ? "Khoản thu" : "Khoản chi");
        return label + ": " + candidate.consecutiveMonths + " tháng liên tiếp, khoảng "
                + formatCurrency(candidate.amount) + " vào ngày " + candidate.dayOfMonth;
    }
    
    @Override
    public void onDestroyView() {
        swipeRefresh.removeCallbacks(refreshTimeoutRunnable);
        super.onDestroyView();
    }

    private void bindHome(View view, HomeUiModel model, RecentTransactionAdapter recentAdapter) {
        setText(view, R.id.textMonthLabel, "Tổng quan " + model.monthLabel);
        setText(view, R.id.textNetBalance, formatCurrency(model.netBalance));
        setText(view, R.id.textIncome, formatCurrency(model.totalIncome));
        setText(view, R.id.textExpense, formatCurrency(model.totalExpense));
        bindOverallBudgetRemaining(view, model.overallBudgetRemaining);

        recentAdapter.submit(model.recentTransactions, model.categoryNamesById);

        HomeUiModel.BudgetSummary budget = model.budget;
        view.findViewById(R.id.layoutHomeBudget).setVisibility(budget != null ? View.VISIBLE : View.GONE);
        if (budget == null) {
            return;
        }
        setText(view, R.id.textBudgetName, budget.name);
        setText(view, R.id.textBudgetPercent, budget.percent + "%");
        setText(view, R.id.textBudgetSpent, "Đã chi " + formatCurrency(budget.spentAmount));
        setText(view, R.id.textBudgetLimit, "Hạn mức " + formatCurrency(budget.limitAmount));
        LinearProgressIndicator progressBudget = view.findViewById(R.id.progressBudget);
        progressBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), budgetColorRes(budget.level)));
        progressBudget.setProgressCompat(Math.min(budget.percent, 100), false);
    }

    //null = tháng này chưa có ngân sách tổng -> "—"; âm = đã chi vượt hạn mức -> số âm màu đỏ nhạt (dùng được trên nền xanh đậm)
    private void bindOverallBudgetRemaining(View view, @Nullable Long remaining) {
        TextView textRemaining = view.findViewById(R.id.textOverallBudgetRemaining);
        if (remaining == null) {
            textRemaining.setText("—");
            textRemaining.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            textRemaining.setContentDescription("Còn lại ngân sách tổng: chưa đặt ngân sách tổng");
            return;
        }
        textRemaining.setText(formatCurrency(remaining));
        int colorRes = remaining < 0 ? R.color.expense_on_dark : R.color.white;
        textRemaining.setTextColor(ContextCompat.getColor(requireContext(), colorRes));
        textRemaining.setContentDescription(null);
    }

    private void setText(View root, int viewId, String text) {
        ((TextView) root.findViewById(viewId)).setText(text);
    }

    private int budgetColorRes(HomeUiModel.BudgetLevel level) {
        switch (level) {
            case DANGER:
                return R.color.budget_progress_danger;
            case WARNING:
                return R.color.budget_progress_warning;
            default:
                return R.color.budget_progress_normal;
        }
    }

    private String formatCurrency(long amount) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        return formatter.format(amount) + "đ";
    }
}