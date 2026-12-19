package com.longvuong.plix.presentation.transaction;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.longvuong.plix.R;
import com.longvuong.plix.data.local.entity.CategoryEntity;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.presentation.common.CategoryIconMapper;
import com.longvuong.plix.presentation.common.ExpandableFabView;
import com.longvuong.plix.presentation.common.UiState;
import com.longvuong.plix.presentation.sync.SyncRefreshViewModel;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class TransactionListFragment extends Fragment {
    private static final long REFRESH_TIMEOUT_MS = 8_000L;
    private SwipeRefreshLayout swipeRefresh;
    private Runnable refreshTimeoutRunnable;
    private TransactionListViewModel viewModel;
    private TransactionAdapter adapter;
    private RecyclerView recyclerTransactions;
    private View layoutStateLoading;
    private final Runnable showLoading = () -> layoutStateLoading.setVisibility(View.VISIBLE);
    private View viewEmptyState;
    private View layoutFilterEmpty;
    private ExpandableFabView fabExpandable;
    private ChipGroup chipGroupCategory;
    private ChipGroup chipGroupType;
    private Chip chipCategoryAll;
    private Chip chipDateRange;
    private TextInputEditText editSearch;

    private final Map<Integer, String> chipIdToCategoryId = new HashMap<>();
    private TransactionFilterState currentFilter = TransactionFilterState.NONE; //bản sao trạng thái bộ lọc của ViewModel, dùng để vẽ giao diện
    private boolean syncingFilterUi = false; //true khi đang đưa trạng thái từ ViewModel lên giao diện: bỏ qua sự kiện do chính việc đó sinh ra

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(TransactionListViewModel.class);
        bindViews(view);
        setupRecyclerView();
        setupCategoryChips();
        chipGroupType = view.findViewById(R.id.chipGroupType);
        chipGroupType.setOnCheckedStateChangeListener((group, ids) -> {
            if (!syncingFilterUi && !ids.isEmpty()) {
                int id = ids.get(0);
                viewModel.setSelectedType(id == R.id.chipExpense ? "expense"
                        : id == R.id.chipIncome ? "income" : null);
            }
        });
        setupDateRangeChip();
        setupSearchField();
        setupFab();
        setupSwipeRefresh(view);

        // Khôi phục bộ lọc trước khi chọn giữa "chưa có giao dịch" và "không có kết quả".
        viewModel.getFilterState().observe(getViewLifecycleOwner(), this::renderFilterState);
        viewModel.getTransactionListState().observe(getViewLifecycleOwner(), this::renderState);
        viewModel.getActiveCategories().observe(getViewLifecycleOwner(), categories -> {
            adapter.submitCategories(categories);
            buildCategoryChips(categories);
        });
        viewModel.getDeleteState().observe(getViewLifecycleOwner(), this::renderDeleteState);
    }

    private void bindViews(View view) {
        recyclerTransactions = view.findViewById(R.id.recyclerTransactions);
        layoutStateLoading = view.findViewById(R.id.layoutStateLoading);
        viewEmptyState = view.findViewById(R.id.viewEmptyState);
        layoutFilterEmpty = view.findViewById(R.id.layoutFilterEmpty);
        view.findViewById(R.id.buttonClearFilters).setOnClickListener(v -> viewModel.clearFilters());
        fabExpandable = view.findViewById(R.id.fabExpandable);
        chipGroupCategory = view.findViewById(R.id.chipGroupCategory);
        chipCategoryAll = view.findViewById(R.id.chipCategoryAll);
        chipDateRange = view.findViewById(R.id.chipDateRange);
        editSearch = view.findViewById(R.id.editSearch);
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(new TransactionAdapter.OnTransactionActionListener() {
            @Override
            public void onEditTransaction(TransactionEntity transaction) {
                navigateToEdit(transaction);
            }

            @Override
            public void onDeleteTransaction(TransactionEntity transaction) {
                showDeleteConfirmationDialog(transaction);
            }
        });
        recyclerTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerTransactions.setAdapter(adapter);
    }

    private void setupFab() {
        fabExpandable.setOnAddTransactionClickListener(v ->
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_transactionListFragment_to_addEditTransactionFragment));
        //nav_graph.xml chưa có action từ danh sách sang Nhập nhanh (file này chỉ Long sửa) nên đi thẳng tới màn đích theo id
        fabExpandable.setOnQuickAddClickListener(v ->
                Navigation.findNavController(requireView()).navigate(R.id.quickAddNlFragment));
        //Giống Nhập nhanh: nav_graph.xml không có action từ danh sách sang Quét hoá đơn nên đi thẳng tới màn đích theo id; mục này hiện cả khi offline
        fabExpandable.setOnScanReceiptClickListener(v ->
                Navigation.findNavController(requireView()).navigate(R.id.receiptScanFragment));
        viewModel.getQuickAddVisible().observe(getViewLifecycleOwner(), visible ->
                fabExpandable.setQuickAddVisible(Boolean.TRUE.equals(visible)));
    }

    private void navigateToEdit(TransactionEntity transaction) {
        Bundle args = new Bundle();
        args.putString(AddEditTransactionViewModel.ARG_TRANSACTION_ID, transaction.id);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_transactionListFragment_to_addEditTransactionFragment, args);
    }

    private void showDeleteConfirmationDialog(TransactionEntity transaction) {
        String label = transaction.note != null && !transaction.note.isEmpty()
                ? transaction.note : "giao dịch này";
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xoá giao dịch?")
                .setMessage("Giao dịch \"" + label + "\" sẽ bị xoá. Hành động này không thể hoàn tác.")
                .setNegativeButton("Huỷ", null)
                .setPositiveButton("Xoá", (dialog, which) -> viewModel.deleteTransaction(transaction))
                .show();
    }

    private void renderDeleteState(UiState<Void> state) {
        if (state instanceof UiState.Success) {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    "Đã xoá giao dịch", Snackbar.LENGTH_SHORT).show();
        } else if (state instanceof UiState.Error) {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    ((UiState.Error<Void>) state).message, Snackbar.LENGTH_LONG).show();
        }
    }

    private void setupCategoryChips() {
        chipIdToCategoryId.clear();
        chipIdToCategoryId.put(chipCategoryAll.getId(), null);
        chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (syncingFilterUi || checkedIds.isEmpty()) {
                return;
            }
            viewModel.setSelectedCategory(chipIdToCategoryId.get(checkedIds.get(0)));
        });
    }

    //Dựng lại dãy chip từ đầu mỗi khi danh mục đổi hoặc view được tạo mới: xoá chip cũ (trừ "Tất cả") rồi thêm lại (GD07)
    private void buildCategoryChips(List<CategoryEntity> categories) {
        if (categories == null) {
            return;
        }
        syncingFilterUi = true;
        for (int i = chipGroupCategory.getChildCount() - 1; i >= 0; i--) {
            View child = chipGroupCategory.getChildAt(i);
            if (child.getId() != chipCategoryAll.getId()) {
                chipIdToCategoryId.remove(child.getId());
                chipGroupCategory.removeViewAt(i);
            }
        }
        for (CategoryEntity category : categories) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_filter_category, chipGroupCategory, false);
            chip.setId(View.generateViewId());
            chip.setText(category.name);
            chip.setChipIcon(ContextCompat.getDrawable(requireContext(), CategoryIconMapper.iconFor(category.id)));
            chipGroupCategory.addView(chip);
            chipIdToCategoryId.put(chip.getId(), category.id);
        }
        syncingFilterUi = false;

        if (currentFilter.categoryId != null && !chipIdToCategoryId.containsValue(currentFilter.categoryId)) {
            viewModel.setSelectedCategory(null); //danh mục đang lọc không còn (đã xoá): bỏ điều kiện này để không ẩn giao dịch mà giao diện không thể hiện
            return;
        }
        syncCategoryChip();
    }

    //Tick đúng chip theo danh mục đang lọc trong ViewModel
    private void syncCategoryChip() {
        int chipId = chipCategoryAll.getId();
        if (currentFilter.categoryId != null) {
            for (Map.Entry<Integer, String> entry : chipIdToCategoryId.entrySet()) {
                if (currentFilter.categoryId.equals(entry.getValue())) {
                    chipId = entry.getKey();
                    break;
                }
            }
        }
        syncingFilterUi = true;
        chipGroupCategory.check(chipId);
        syncingFilterUi = false;
    }

    //Vẽ lại ô tìm, chip danh mục và chip khoảng ngày từ trạng thái của ViewModel (GD06)
    private void renderFilterState(TransactionFilterState filter) {
        currentFilter = filter;
        syncingFilterUi = true;
        chipGroupType.check("expense".equals(filter.type) ? R.id.chipExpense
                : "income".equals(filter.type) ? R.id.chipIncome : R.id.chipAllTypes);
        syncingFilterUi = false;

        String typed = editSearch.getText() != null ? editSearch.getText().toString().trim() : "";
        if (!typed.equals(filter.query)) {
            syncingFilterUi = true;
            editSearch.setText(filter.query);
            syncingFilterUi = false;
        }

        if (filter.hasDateRange()) {
            chipDateRange.setText(DateRangeLabelFormatter.format(
                    toLocalDate(filter.startDate), toLocalDate(filter.endDate), LocalDate.now()));
            chipDateRange.setCloseIconVisible(true);
        } else {
            chipDateRange.setText("Khoảng thời gian");
            chipDateRange.setCloseIconVisible(false);
        }
        syncCategoryChip();
    }

    private void setupDateRangeChip() {
        chipDateRange.setOnClickListener(v -> openStartDatePicker());
        chipDateRange.setOnCloseIconClickListener(v -> viewModel.setDateRange(null, null));
    }

    //Hai hộp chọn ngày có tiêu đề riêng để người dùng biết đang chọn ngày nào (GD03)
    private void openStartDatePicker() {
        LocalDate initial = currentFilter.startDate != null ? toLocalDate(currentFilter.startDate) : LocalDate.now();

        DatePickerDialog dialog = new DatePickerDialog(requireContext(), R.style.Theme_Plix_DatePicker,
                (picker, year, month, dayOfMonth) -> openEndDatePicker(LocalDate.of(year, month + 1, dayOfMonth)),
                initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth());
        dialog.setTitle("Từ ngày");
        dialog.show();
    }

    private void openEndDatePicker(LocalDate startDate) {
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), R.style.Theme_Plix_DatePicker,
                (picker, year, month, dayOfMonth) -> applyDateRange(startDate, LocalDate.of(year, month + 1, dayOfMonth)),
                startDate.getYear(), startDate.getMonthValue() - 1, startDate.getDayOfMonth());
        dialog.setTitle("Đến ngày");
        dialog.show();
    }

    private void applyDateRange(LocalDate startDate, LocalDate endDate) {
        LocalDate actualStart = startDate.isAfter(endDate) ? endDate : startDate;
        LocalDate actualEnd = startDate.isAfter(endDate) ? startDate : endDate;
        ZoneId zone = ZoneId.systemDefault();
        viewModel.setDateRange(
                actualStart.atStartOfDay(zone).toInstant().toEpochMilli(),
                actualEnd.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli());
    }

    private LocalDate toLocalDate(long epochMs) {
        return Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void setupSearchField() {
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            @Override
            public void afterTextChanged(Editable s) {
                if (syncingFilterUi) {
                    return;
                }
                viewModel.setSearchQuery(s.toString());
            }
        });
    }

    private void setupSwipeRefresh(View view) {
        SyncRefreshViewModel syncRefreshViewModel = new ViewModelProvider(this).get(SyncRefreshViewModel.class);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.primary);
        //chỉ cho kéo khi danh sách đang ở đầu; recycler đang ẩn (Loading/Empty) coi như ở đầu nên danh sách trống vẫn kéo được
        swipeRefresh.setOnChildScrollUpCallback((parent, child) ->
                recyclerTransactions.getVisibility() == View.VISIBLE && recyclerTransactions.canScrollVertically(-1));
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
        layoutStateLoading.removeCallbacks(showLoading);
        swipeRefresh.removeCallbacks(refreshTimeoutRunnable);
        super.onDestroyView();
    }

    private void renderState(UiState<List<TransactionListItem>> state) {
        boolean empty = state instanceof UiState.Empty;
        boolean filtering = currentFilter.isActive(); //rỗng do bộ lọc khác với tài khoản chưa có giao dịch (GD08)
        layoutStateLoading.removeCallbacks(showLoading);
        if (state instanceof UiState.Loading) {
            layoutStateLoading.postDelayed(showLoading, 180L);
        } else {
            layoutStateLoading.setVisibility(View.GONE);
        }
        viewEmptyState.setVisibility(empty && !filtering ? View.VISIBLE : View.GONE);
        layoutFilterEmpty.setVisibility(empty && filtering ? View.VISIBLE : View.GONE);
        recyclerTransactions.setVisibility(state instanceof UiState.Success ? View.VISIBLE : View.GONE);

        if (state instanceof UiState.Success) {
            adapter.submitList(((UiState.Success<List<TransactionListItem>>) state).data);
        }
    }
}
