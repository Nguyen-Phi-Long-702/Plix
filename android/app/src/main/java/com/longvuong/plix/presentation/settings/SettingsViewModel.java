package com.longvuong.plix.presentation.settings;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.core.executor.AppExecutors;
import com.longvuong.plix.data.repository.AiRepository;
import com.longvuong.plix.data.repository.CategoryRepository;
import com.longvuong.plix.domain.usecase.auth.LogoutOutcome;
import com.longvuong.plix.domain.usecase.auth.LogoutUseCase;
import com.longvuong.plix.presentation.common.UiState;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class SettingsViewModel extends ViewModel {
    private static final int NEW_CORRECTIONS_BADGE_THRESHOLD = 10;
    private static final String LOGOUT_ERROR_MESSAGE = "Không thể đăng xuất, vui lòng thử lại";

    private final AiRepository aiRepository;
    private final LogoutUseCase logoutUseCase;
    private final AppExecutors appExecutors;
    private final AuthManager authManager;
    private final MediatorLiveData<String> categorySummary = new MediatorLiveData<>();
    private final MutableLiveData<UiState<Void>> retrainState = new MutableLiveData<>();
    //Empty = chưa làm gì, Loading = đang kiểm tra/đồng bộ lần cuối/xoá, Success = đã đăng xuất hoặc cần xác nhận, Error = lỗi bất ngờ
    private final MutableLiveData<UiState<LogoutOutcome>> logoutState = new MutableLiveData<>(new UiState.Empty<>());

    @Inject
    public SettingsViewModel(AiRepository aiRepository, LogoutUseCase logoutUseCase, AppExecutors appExecutors,
                             AuthManager authManager, CategoryRepository categoryRepository) {
        this.aiRepository = aiRepository;
        this.logoutUseCase = logoutUseCase;
        this.appExecutors = appExecutors;
        this.authManager = authManager;
        categorySummary.addSource(categoryRepository.getActiveCategories(),
                categories -> categorySummary.setValue(CategorySummaryText.of(categories)));
    }

    //Email hiển thị ở dòng tài khoản đầu màn Cài đặt
    @Nullable
    public String getCurrentUserEmail() {
        return authManager.getCurrentUserEmail();
    }

    //Dòng phụ của "Quản lý danh mục", vd "12 hệ thống · 2 của bạn"
    public LiveData<String> getCategorySummary() {
        return categorySummary;
    }

    public LiveData<UiState<Void>> getRetrainState() {
        return retrainState;
    }

    public LiveData<UiState<LogoutOutcome>> getLogoutState() {
        return logoutState;
    }

    public LiveData<Boolean> getQuickAddEnabled() {
        return aiRepository.observeQuickAddEnabled();
    }

    public LiveData<Boolean> getGeminiFallbackEnabled() {
        return aiRepository.observeGeminiFallbackEnabled();
    }

    public void setQuickAddEnabled(boolean enabled) {
        aiRepository.setQuickAddEnabled(enabled);
    }

    public void setGeminiFallbackEnabled(boolean enabled) {
        aiRepository.setGeminiFallbackEnabled(enabled);
    }

    public void retrain() {
        retrainState.setValue(new UiState.Loading<>());
        aiRepository.retrain(result -> retrainState.setValue(toUiState(result)));
    }

    public boolean shouldShowNewCorrectionsBadge() {
        return aiRepository.getPendingCorrectionCount() >= NEW_CORRECTIONS_BADGE_THRESHOLD;
    }

    //Số lần sửa gợi ý mới, hiển thị trên huy hiệu "N mới"
    public int getPendingCorrectionCount() {
        return aiRepository.getPendingCorrectionCount();
    }

    //Người dùng nhấn "Đăng xuất": kiểm tra pending -> huỷ/chờ SyncWorker -> đồng bộ lần cuối (tối đa 10 giây)
    public void logout() {
        if (logoutState.getValue() instanceof UiState.Loading) {
            return; //đang xử lý, bỏ qua lần nhấn thứ hai
        }
        logoutState.setValue(new UiState.Loading<>());
        appExecutors.networkIO().execute(() -> {
            try {
                logoutState.postValue(new UiState.Success<>(logoutUseCase.start()));
            } catch (Exception e) {
                logoutState.postValue(new UiState.Error<>(LOGOUT_ERROR_MESSAGE));
            }
        });
    }

    public void confirmLogout(LogoutOutcome shown) {
        UiState<LogoutOutcome> state = logoutState.getValue();
        if (!(state instanceof UiState.Success) || ((UiState.Success<LogoutOutcome>) state).data != shown
                || shown.isLoggedOut) {
            return;
        }
        logoutState.setValue(new UiState.Loading<>());
        appExecutors.networkIO().execute(() -> {
            try {
                logoutState.postValue(new UiState.Success<>(logoutUseCase.confirm(shown.pendingCount)));
            } catch (Exception e) {
                logoutState.postValue(new UiState.Error<>(LOGOUT_ERROR_MESSAGE));
            }
        });
    }

    //Người dùng chọn "Huỷ, để tôi thử lại sau": không đăng xuất, không xoá gì
    public void cancelLogout() {
        logoutState.setValue(new UiState.Empty<>());
        appExecutors.networkIO().execute(logoutUseCase::cancelLogout);
    }

    private UiState<Void> toUiState(Result<Void> result) {
        if (result instanceof Result.Success) {
            return new UiState.Success<>(null);
        }
        Result.Error<Void> error = (Result.Error<Void>) result;
        return new UiState.Error<>(error.message);
    }
}
