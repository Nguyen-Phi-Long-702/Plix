package com.longvuong.plix.presentation.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.domain.validation.FormValidator;
import com.longvuong.plix.presentation.common.UiState;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class AuthViewModelTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private AuthViewModel viewModel;

    @Before
    public void setUp() {
        //Các test dưới đây đều dừng ngay ở bước kiểm tra nhập lại mật khẩu, không chạm tới mạng hay đồng bộ nên SyncRepository để null
        viewModel = new AuthViewModel(new AuthManager(null), null, new FormValidator());
    }

    @Test
    public void editingClearsThePreviousFieldError() {
        viewModel.login(" ", "password");
        assertEquals(AuthField.EMAIL, viewModel.getErrorField());
        viewModel.clearError();
        assertTrue(viewModel.getAuthState().getValue() instanceof UiState.Empty);
        assertEquals(null, viewModel.getErrorField());
        viewModel.register("a@b.com", " password ", "password");
        assertEquals(AuthField.CONFIRM, viewModel.getErrorField());
    }

    @Test
    public void register_confirmPasswordDiffers_emitsMismatchError() {
        viewModel.register("long@gmail.com", "12345678", "12345679");

        assertMismatchError(viewModel.getAuthState().getValue());
    }

    @Test
    public void register_confirmPasswordDiffersByCase_emitsMismatchError() {
        viewModel.register("long@gmail.com", "Matkhau123", "matkhau123");

        assertMismatchError(viewModel.getAuthState().getValue());
    }

    @Test
    public void register_confirmPasswordEmpty_emitsMismatchError() {
        viewModel.register("long@gmail.com", "12345678", "");

        assertMismatchError(viewModel.getAuthState().getValue());
    }

    private void assertMismatchError(UiState<Void> state) {
        assertTrue(state instanceof UiState.Error);
        assertEquals("Mật khẩu nhập lại không khớp", ((UiState.Error<Void>) state).message);
    }

    @Test
    public void login_emptyEmail_emitsMissingEmailErrorWithoutLoading() {
        viewModel.login("", "12345678");

        UiState<Void> state = viewModel.getAuthState().getValue();
        assertTrue(state instanceof UiState.Error);
        assertEquals("Vui lòng nhập email", ((UiState.Error<Void>) state).message);
    }

    @Test
    public void login_emptyPassword_emitsMissingPasswordError() {
        viewModel.login("long@gmail.com", "");

        UiState<Void> state = viewModel.getAuthState().getValue();
        assertTrue(state instanceof UiState.Error);
        assertEquals("Vui lòng nhập mật khẩu", ((UiState.Error<Void>) state).message);
    }

    @Test
    public void register_emptyEmail_emitsMissingEmailError() {
        viewModel.register("   ", "12345678", "12345678");

        UiState<Void> state = viewModel.getAuthState().getValue();
        assertTrue(state instanceof UiState.Error);
        assertEquals("Vui lòng nhập email", ((UiState.Error<Void>) state).message);
    }

    @Test
    public void register_emptyPassword_emitsMissingPasswordError() {
        viewModel.register("long@gmail.com", "", "");

        UiState<Void> state = viewModel.getAuthState().getValue();
        assertTrue(state instanceof UiState.Error);
        assertEquals("Vui lòng nhập mật khẩu", ((UiState.Error<Void>) state).message);
    }
}
