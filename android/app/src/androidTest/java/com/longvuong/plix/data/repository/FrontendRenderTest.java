package com.longvuong.plix.data.repository;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import android.app.Instrumentation;
import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.longvuong.plix.MainActivity;
import com.longvuong.plix.R;
import com.longvuong.plix.data.local.entity.BudgetEntity;
import com.longvuong.plix.data.local.entity.CategoryEntity;
import com.longvuong.plix.data.local.entity.GoalEntity;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.ocr.ReceiptImageStore;
import com.longvuong.plix.domain.usecase.budget.BudgetProgress;
import com.longvuong.plix.domain.usecase.goal.GoalProgress;
import com.longvuong.plix.domain.usecase.goal.GoalRequiredMonthly;
import com.longvuong.plix.domain.usecase.goal.GoalStatus;
import com.longvuong.plix.presentation.budget.BudgetAdapter;
import com.longvuong.plix.presentation.category.CategoryAdapter;
import com.longvuong.plix.presentation.category.CategoryGrouper;
import com.longvuong.plix.presentation.common.ExpandableFabView;
import com.longvuong.plix.presentation.goal.GoalAdapter;
import com.longvuong.plix.presentation.settings.LogoutConfirmationDialog;
import com.longvuong.plix.presentation.transaction.RecentTransactionAdapter;
import com.longvuong.plix.presentation.transaction.SuggestedTransactionAdapter;
import com.longvuong.plix.presentation.transaction.SuggestionItemUiModel;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;

// Kiểm tra giao diện bằng dữ liệu mẫu, không ghi Room và không cần đăng nhập.
@RunWith(AndroidJUnit4.class)
public class FrontendRenderTest {
    private final Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();

    @Test
    public void backClosesFabAndRemovesWindowShades() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                ExpandableFabView fab = new ExpandableFabView(activity);
                activity.addContentView(fab, new ViewGroup.LayoutParams(-1, -1));
                fab.setId(View.generateViewId());
                fab.setTag("review-fab");
            });
            instrumentation.waitForIdleSync();
            scenario.onActivity(activity -> {
                ViewGroup window = (ViewGroup) activity.getWindow().getDecorView();
                ExpandableFabView fab = window.findViewWithTag("review-fab");
                int originalChildren = window.getChildCount();
                View main = fab.findViewById(R.id.fabMain);
                main.performClick();
                assertTrue(fab.isExpanded());
                assertEquals("Đóng", main.getContentDescription());
                assertTrue(window.getChildCount() > originalChildren);
                activity.getOnBackPressedDispatcher().onBackPressed();
                assertFalse(fab.isExpanded());
                assertEquals("Thêm", main.getContentDescription());
                assertEquals(originalChildren, window.getChildCount());
                assertFalse(activity.isFinishing());
            });
        }
    }

    @Test
    public void receiptPreviewSurvivesRemovalOfItsTemporaryFile() throws IOException {
        ReceiptImageStore store = new ReceiptImageStore(instrumentation.getTargetContext());
        File file = store.newCaptureFile();
        Bitmap sample = Bitmap.createBitmap(1280, 800, Bitmap.Config.ARGB_8888);
        try {
            try (FileOutputStream out = new FileOutputStream(file)) {
                assertTrue(sample.compress(Bitmap.CompressFormat.JPEG, 85, out));
            }
            Bitmap preview = store.thumbnail(store.uriFor(file).toString());
            assertNotNull(preview);
            store.delete(file);
            assertFalse(file.exists());
            assertFalse(preview.isRecycled());
            assertTrue(preview.getWidth() > 0 && preview.getWidth() <= 640);
            assertTrue(preview.getHeight() > 0 && preview.getHeight() <= 640);
            preview.recycle();
        } finally {
            sample.recycle();
            if (file.exists()) store.delete(file);
        }
    }

    @Test
    public void logoutCanBeCancelledWithOrWithoutPendingChanges() throws IOException {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            for (int count : new int[] {0, 3}) {
                AtomicBoolean cancelled = new AtomicBoolean();
                scenario.onActivity(activity -> LogoutConfirmationDialog.show(activity, count,
                        () -> cancelled.set(true), () -> { throw new AssertionError(); }));
                String message = count > 0
                        ? instrumentation.getTargetContext().getString(R.string.logout_warning, count)
                        : instrumentation.getTargetContext().getString(R.string.logout_question);
                onView(withText(message)).check(matches(isDisplayed()));
                capture("logout-" + count);
                onView(withText(R.string.cancel)).perform(click());
                assertTrue(cancelled.get());
            }
        }
    }

    @Test
    public void budgetFooterAndCurrencyAreVisibleAtScrollEnd() throws IOException {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                View form = activity.getLayoutInflater().inflate(R.layout.fragment_add_edit_budget, null);
                form.setBackgroundColor(activity.getColor(R.color.background));
                activity.addContentView(form, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                ScrollView scroll = (ScrollView) ((ViewGroup) form).getChildAt(0);
                scroll.post(() -> scroll.scrollTo(0, scroll.getChildAt(0).getHeight()));
            });
            capture("budget-form");
            scenario.onActivity(activity -> {
                View footer = activity.findViewById(R.id.textBudgetHint);
                assertTrue(footer.isShown());
                android.graphics.Rect visible = new android.graphics.Rect();
                assertTrue(footer.getGlobalVisibleRect(visible));
                assertEquals(footer.getHeight(), visible.height());
                assertTrue(activity.findViewById(R.id.inputLayoutLimitAmount)
                        .findViewById(com.google.android.material.R.id.textinput_suffix_text).isShown());
            });
        }
    }

    @Test
    public void sampleRowsShowNotesPlannedExpensesAndProgress() throws IOException {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                LinearLayout rows = new LinearLayout(activity);
                rows.setOrientation(LinearLayout.VERTICAL);
                rows.setBackgroundColor(activity.getColor(R.color.background));
                int inset = activity.getResources().getDimensionPixelSize(R.dimen.spacing_16);
                rows.setPadding(inset, inset, inset, inset);
                activity.addContentView(rows, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                SuggestedTransactionAdapter suggestions = new SuggestedTransactionAdapter(null);
                suggestions.submitList(Arrays.asList(suggestion("Ăn sáng 30k"), suggestion("")));
                addList(rows, suggestions);

                TransactionEntity expense = new TransactionEntity();
                expense.categoryId = "food";
                expense.type = "expense";
                expense.amount = 50000;
                expense.occurredAt = LocalDate.now().plusDays(2).atStartOfDay(ZoneId.systemDefault())
                        .toInstant().toEpochMilli();
                RecentTransactionAdapter recent = new RecentTransactionAdapter();
                recent.submit(Collections.singletonList(expense), Collections.singletonMap("food", "Ăn uống"));
                addList(rows, recent);

                BudgetEntity budget = new BudgetEntity();
                budget.id = "budget";
                budget.thresholdPercent = 80;
                budget.limitAmount = 10000000;
                BudgetAdapter budgets = new BudgetAdapter(null);
                budgets.submitList(Collections.singletonList(budget));
                budgets.submitProgress(Collections.singletonMap(budget.id, new BudgetProgress(100000, 1)));
                addList(rows, budgets);

                GoalEntity goal = new GoalEntity();
                goal.name = "Mua laptop mới";
                goal.id = "goal";
                goal.targetAmount = 20000000;
                goal.currentAmount = 5000000;
                goal.deadline = expense.occurredAt;
                GoalAdapter goals = new GoalAdapter(null);
                goals.submitList(Collections.singletonList(goal));
                goals.submitProgress(Collections.singletonMap(goal.id, new GoalProgress(25, GoalStatus.ACTIVE,
                        new GoalRequiredMonthly(GoalRequiredMonthly.Case.NORMAL, 1000000))));
                addList(rows, goals);
            });
            capture("rows");
            scenario.onActivity(activity -> {
                assertEquals("Ăn sáng 30k", ((TextView) activity.findViewById(R.id.textSuggestionNote)).getText().toString());
                assertTrue(((TextView) activity.findViewById(R.id.textNoteAndDate)).getText().toString().contains("Dự kiến"));
                assertEquals(1, ((android.widget.ProgressBar) activity.findViewById(R.id.progressBudget)).getProgress());
                assertTrue(activity.findViewById(R.id.textGoalStatusBadge).isShown());
            });
        }
    }

    @Test
    public void vietnameseCategoryOrderAndChartPalette() throws IOException {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                LinearLayout rows = new LinearLayout(activity);
                rows.setOrientation(LinearLayout.VERTICAL);
                rows.setBackgroundColor(activity.getColor(R.color.surface));
                activity.addContentView(rows, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                CategoryAdapter categories = new CategoryAdapter(null);
                categories.submitList(CategoryGrouper.group(CategoryRepositoryImpl.sortCategories(Arrays.asList(
                        category("travel", "Di chuyển"), category("health", "Sức khoẻ"), category("food", "Ăn uống")))), null);
                addList(rows, categories);
                PieChart pie = new PieChart(activity);
                PieDataSet data = new PieDataSet(Arrays.asList(new PieEntry(69), new PieEntry(31)), "");
                int first = activity.getColor(R.color.chart_category_1);
                int second = activity.getColor(R.color.chart_category_2);
                assertTrue(first != second);
                data.setColors(first, second);
                pie.getDescription().setEnabled(false);
                pie.getLegend().setEnabled(false);
                pie.setData(new PieData(data));
                rows.addView(pie, new LinearLayout.LayoutParams(-1, 0, 1));
            });
            capture("categories-chart");
            scenario.onActivity(activity -> assertEquals("Ăn uống",
                    ((TextView) activity.findViewById(R.id.textCategoryName)).getText().toString()));
        }
    }

    private static CategoryEntity category(String id, String name) {
        CategoryEntity category = new CategoryEntity();
        category.id = id;
        category.type = "expense";
        category.name = name;
        return category;
    }

    private static SuggestionItemUiModel suggestion(String note) {
        return new SuggestionItemUiModel("sample", note, 30000, "food", "Ăn uống", "",
                "-30.000đ", false, true, false, false);
    }

    private static void addList(LinearLayout parent, RecyclerView.Adapter<?> adapter) {
        RecyclerView list = new RecyclerView(parent.getContext());
        list.setLayoutManager(new LinearLayoutManager(parent.getContext()));
        list.setAdapter(adapter);
        parent.addView(list, new LinearLayout.LayoutParams(-1, -2));
    }

    private void capture(String name) throws IOException {
        instrumentation.waitForIdleSync();
        if ("true".equals(InstrumentationRegistry.getArguments().getString("capturePlix"))) {
            // Đợi hiệu ứng cửa sổ kết thúc trước khi lấy ảnh trên máy ảo chậm.
            android.os.SystemClock.sleep(1800);
        }
        instrumentation.waitForIdleSync();
        if (!"true".equals(InstrumentationRegistry.getArguments().getString("capturePlix"))) {
            return;
        }
        Bitmap screenshot = instrumentation.getUiAutomation().takeScreenshot();
        File file = new File(instrumentation.getTargetContext().getCacheDir(), "plix-" + name + ".png");
        try (FileOutputStream out = new FileOutputStream(file)) {
            screenshot.compress(Bitmap.CompressFormat.PNG, 100, out);
        } finally {
            screenshot.recycle();
        }
    }
}
