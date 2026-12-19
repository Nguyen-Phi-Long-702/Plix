package com.longvuong.plix.presentation.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.data.remote.dto.AuthResponseDto;
import com.longvuong.plix.data.repository.SyncRepository;
import com.longvuong.plix.domain.validation.FormValidator;
import com.longvuong.plix.presentation.common.UiState;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AuthViewModel extends ViewModel {
    private static final String PASSWORD_MISMATCH_MESSAGE = "Mật khẩu nhập lại không khớp";

    private final AuthManager authManager;
    private final SyncRepository syncRepository;
    private final FormValidator formValidator;
    private final MutableLiveData<UiState<Void>> authState = new MutableLiveData<>();

    private AuthField errorField;

    AuthField getErrorField() {
        return errorField;
    }

    void clearError() {
        if (authState.getValue() instanceof UiState.Error) {
            errorField = null;
            authState.setValue(new UiState.Empty<>());
        }
    }

    @Inject
    public AuthViewModel(AuthManager authManager, SyncRepository syncRepository, FormValidator formValidator) {
        this.authManager = authManager;
        this.syncRepository = syncRepository;
        this.formValidator = formValidator;
    }

    public LiveData<UiState<Void>> getAuthState() {
        return authState;
    }

    public void login(String email, String password) {
        if (!validateRequired(email, password)) {
            return;
        }
        errorField = null;
        authState.setValue(new UiState.Loading<>());
        authManager.login(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(AuthResponseDto response) {
                syncRepository.requestSync(); //đăng nhập xong kéo dữ liệu của tài khoản về (máy mới/cài lại app)
                authState.postValue(new UiState.Success<>(null));
            }

            @Override
            public void onError(String message) {
                authState.postValue(new UiState.Error<>(message));
            }
        });
    }

    public void register(String email, String password, String confirmPassword) {
        if (!validateRequired(email, password)) {
            return;
        }
        if (!password.equals(confirmPassword)) {
            errorField = AuthField.CONFIRM;
            authState.setValue(new UiState.Error<>(PASSWORD_MISMATCH_MESSAGE));
            return;
        }
        errorField = null;
        authState.setValue(new UiState.Loading<>());
        authManager.register(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(AuthResponseDto response) {
                authState.postValue(new UiState.Success<>(null));
            }

            @Override
            public void onError(String message) {
                authState.postValue(new UiState.Error<>(message));
            }
        });
    }

    //Báo ô thiếu đầu tiên (email trước, mật khẩu sau) và dừng, không gọi mạng; trả true khi cả hai ô đã có nội dung
    private boolean validateRequired(String email, String password) {
        Result<Void> emailResult = formValidator.validateAuthEmail(email);
        if (emailResult instanceof Result.Error) {
            errorField = AuthField.EMAIL;
            authState.setValue(new UiState.Error<>(((Result.Error<Void>) emailResult).message));
            return false;
        }
        Result<Void> passwordResult = formValidator.validateAuthPassword(password);
        if (passwordResult instanceof Result.Error) {
            errorField = AuthField.PASSWORD;
            authState.setValue(new UiState.Error<>(((Result.Error<Void>) passwordResult).message));
            return false;
        }
        return true;
    }
}
