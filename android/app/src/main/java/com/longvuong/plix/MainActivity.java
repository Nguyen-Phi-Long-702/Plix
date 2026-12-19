package com.longvuong.plix;

import android.os.Bundle;
import android.view.View;
import android.Manifest;
import android.os.Build;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.graphics.Insets;
import androidx.lifecycle.ViewModelProvider;
import androidx.core.splashscreen.SplashScreen;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.notification.NotificationHelper;
import com.longvuong.plix.presentation.sync.SyncIndicatorMenuProvider;
import com.longvuong.plix.presentation.sync.SyncStatusViewModel;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {
    @Inject
    AuthManager authManager;

    @Inject
    NotificationHelper notificationHelper;

    private ActivityResultLauncher<String> requestNotificationPermissionLauncher;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this); //phải gọi trước super.onCreate để đổi từ theme khởi động sang Theme.Plix
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Android 10 có thể giữ màu biểu tượng của splash sau khi đổi sang Theme.Plix.
        new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        View root = findViewById(R.id.rootLayout);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();

        //4 màn gốc (4 tab; tab Ngân sách & Mục tiêu có 2 màn con) và màn Đăng nhập: không hiện nút quay lại
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.loginFragment,
                R.id.homeFragment,
                R.id.budgetGoalFragment,
                R.id.goalListFragment,
                R.id.analyticsFragment,
                R.id.settingsFragment).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        NavigationUI.setupWithNavController(bottomNavigationView, navController);

        // NavController đổi đích trước khi FragmentManager thay view của màn đăng nhập.
        // Chỉ hiện các thanh khi view mới đã sẵn sàng, kể cả khi khôi phục back stack.
        navHostFragment.getChildFragmentManager().registerFragmentLifecycleCallbacks(
                new FragmentManager.FragmentLifecycleCallbacks() {
                    @Override
                    public void onFragmentStarted(FragmentManager manager, Fragment fragment) {
                        if (fragment == manager.getPrimaryNavigationFragment()) {
                            updateNavigation(navController.getCurrentDestination());
                        }
                    }
                }, false);
        updateNavigation(navController.getCurrentDestination());

        SyncStatusViewModel syncStatusViewModel = new ViewModelProvider(this).get(SyncStatusViewModel.class);
        addMenuProvider(new SyncIndicatorMenuProvider(this, syncStatusViewModel, navController));

        //Sau khi kéo dữ liệu về, nếu có danh mục bị xoá trên thiết bị khác mà giao dịch vẫn dùng: hiện 1 lần rồi đánh dấu đã xử lý
        syncStatusViewModel.getDeletedCategoryNotice().observe(this, shouldShow -> {
            if (Boolean.TRUE.equals(shouldShow)) {
                Snackbar.make(findViewById(android.R.id.content),
                        "Một số giao dịch đã được chuyển sang \"Danh mục không xác định\" do danh mục gốc đã bị xoá trên thiết bị khác",
                        Snackbar.LENGTH_LONG).show();
                syncStatusViewModel.onDeletedCategoryNoticeHandled();
            }
        });
        authManager.getSessionExpiredLiveData().observe(this, expired -> {
            if (Boolean.TRUE.equals(expired)) {
                navController.navigate(
                        R.id.authGraph,
                        null,
                        new NavOptions.Builder().setPopUpTo(0, true).build());
                authManager.onSessionExpiredHandled();
            }
        });

        //Mở lại app khi đã có phiên đăng nhập lưu sẵn: vào thẳng màn hình chính, không bắt đăng nhập lại (AUTH-08)
        //savedInstanceState != null nghĩa là hệ thống đang khôi phục màn hình (xoay máy...): NavController tự giữ vị trí cũ, không điều hướng lại
        if (savedInstanceState == null && authManager.isLoggedIn()) {
            navController.navigate(
                    R.id.mainGraph,
                    null,
                    new NavOptions.Builder().setPopUpTo(R.id.authGraph, true).build());
        }
        requestNotificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> notificationHelper.onPermissionRequestHandled());

        notificationHelper.getPermissionRequestNeededLiveData().observe(this, needed -> {
            if (Boolean.TRUE.equals(needed) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }

    private void updateNavigation(NavDestination destination) {
        if (destination == null) {
            return;
        }
        int id = destination.getId();
        boolean tab = id == R.id.homeFragment || id == R.id.budgetGoalFragment
                || id == R.id.goalListFragment || id == R.id.analyticsFragment
                || id == R.id.settingsFragment;
        bottomNavigationView.setVisibility(tab ? View.VISIBLE : View.GONE);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            if (id == R.id.loginFragment) {
                actionBar.hide();
            } else {
                actionBar.show();
            }
        }
    }
}
