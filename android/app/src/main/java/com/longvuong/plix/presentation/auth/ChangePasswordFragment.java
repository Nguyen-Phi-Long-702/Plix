package com.longvuong.plix.presentation.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.longvuong.plix.R;
import com.longvuong.plix.presentation.common.SnackbarHelper;
import com.longvuong.plix.presentation.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

//Màn Đổi mật khẩu (AUTH-15, AUTH-16): chỉ hiển thị, gắn view, quan sát LiveData và điều hướng; mọi xử lý nằm ở ChangePasswordViewModel
@AndroidEntryPoint
public class ChangePasswordFragment extends Fragment {

    private ChangePasswordViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_change_password, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ChangePasswordViewModel.class);

        EditText editCurrentPassword = view.findViewById(R.id.editCurrentPassword);
        EditText editNewPassword = view.findViewById(R.id.editNewPassword);
        EditText editConfirmNewPassword = view.findViewById(R.id.editConfirmNewPassword);
        TextView textChangePasswordError = view.findViewById(R.id.textChangePasswordError);
        Button buttonChangePassword = view.findViewById(R.id.buttonChangePassword);
        CircularProgressIndicator progressChangePassword = view.findViewById(R.id.progressChangePassword);
        CharSequence changeLabel = buttonChangePassword.getText();

        //Cắt khoảng trắng hai đầu như màn Đăng nhập và Đăng ký, để mật khẩu hiện tại được xác minh giống lúc đăng nhập
        buttonChangePassword.setOnClickListener(v -> viewModel.changePassword(
                editCurrentPassword.getText().toString().trim(),
                editNewPassword.getText().toString().trim(),
                editConfirmNewPassword.getText().toString().trim()));

        viewModel.getChangeState().observe(getViewLifecycleOwner(), state -> {
            //Đang xử lý: khoá các ô nhập và nút (nội dung các ô được giữ nguyên), chữ nút nhường chỗ cho vòng xoay
            boolean loading = state instanceof UiState.Loading;
            editCurrentPassword.setEnabled(!loading);
            editNewPassword.setEnabled(!loading);
            editConfirmNewPassword.setEnabled(!loading);
            buttonChangePassword.setEnabled(!loading);
            buttonChangePassword.setText(loading ? "" : changeLabel);
            progressChangePassword.setVisibility(loading ? View.VISIBLE : View.GONE);

            boolean hasError = state instanceof UiState.Error;
            textChangePasswordError.setVisibility(hasError ? View.VISIBLE : View.GONE);
            if (hasError) {
                textChangePasswordError.setText(((UiState.Error<Void>) state).message);
            }

            if (state instanceof UiState.Success) {
                SnackbarHelper.showSuccess(this, "Đã đổi mật khẩu");
                NavHostFragment.findNavController(this).popBackStack();
            }
        });
    }
}