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
import androidx.navigation.Navigation;
import androidx.navigation.NavOptions;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.longvuong.plix.R;
import com.longvuong.plix.presentation.common.UiState;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class RegisterFragment extends Fragment {

    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        EditText editEmail = view.findViewById(R.id.editEmail);
        EditText editPassword = view.findViewById(R.id.editPassword);
        EditText editConfirmPassword = view.findViewById(R.id.editConfirmPassword);
        TextView textError = view.findViewById(R.id.textError);
        Button buttonRegister = view.findViewById(R.id.buttonRegister);
        CircularProgressIndicator progressRegister = view.findViewById(R.id.progressRegister);
        TextView textGoLogin = view.findViewById(R.id.textGoLogin);
        CharSequence registerLabel = buttonRegister.getText();

        buttonRegister.setOnClickListener(v -> {
            String email = editEmail.getText().toString().trim();
            String password = editPassword.getText().toString();
            String confirmPassword = editConfirmPassword.getText().toString();
            viewModel.register(email, password, confirmPassword);
        });

        textGoLogin.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_register_to_login));

        AuthErrors errors = new AuthErrors(textError, viewModel::clearError);
        errors.bind(AuthField.EMAIL, view.findViewById(R.id.inputEmail));
        errors.bind(AuthField.PASSWORD, view.findViewById(R.id.inputPassword));
        errors.bind(AuthField.CONFIRM, view.findViewById(R.id.inputConfirmPassword));
        viewModel.getAuthState().observe(getViewLifecycleOwner(), state -> {
            boolean loading = state instanceof UiState.Loading;
            textGoLogin.setEnabled(!loading);
            editEmail.setEnabled(!loading);
            editPassword.setEnabled(!loading);
            editConfirmPassword.setEnabled(!loading);
            buttonRegister.setEnabled(!loading);
            buttonRegister.setText(loading ? "" : registerLabel); //đang xử lý: nút bị vô hiệu, chữ nhường chỗ cho vòng xoay
            progressRegister.setVisibility(loading ? View.VISIBLE : View.GONE);

            errors.render(state, viewModel.getErrorField());

            if (state instanceof UiState.Success) {
                Navigation.findNavController(view).navigate(
                        R.id.mainGraph,
                        null,
                        new NavOptions.Builder().setPopUpTo(R.id.authGraph, true).build());
            }
        });
    }
}
