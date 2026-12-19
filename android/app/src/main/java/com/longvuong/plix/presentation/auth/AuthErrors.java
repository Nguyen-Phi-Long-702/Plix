package com.longvuong.plix.presentation.auth;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;
import com.longvuong.plix.presentation.common.UiState;

import java.util.EnumMap;
import java.util.Map;

final class AuthErrors {
    private final TextView message;
    private final Map<AuthField, TextInputLayout> inputs = new EnumMap<>(AuthField.class);
    private final TextWatcher watcher;

    AuthErrors(TextView message, Runnable clearError) {
        this.message = message;
        watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { clearError.run(); }
        };
    }

    void bind(AuthField field, TextInputLayout input) {
        inputs.put(field, input);
        input.getEditText().addTextChangedListener(watcher);
    }

    void render(UiState<Void> state, AuthField field) {
        TextInputLayout target = field == null ? null : inputs.get(field);
        String error = state instanceof UiState.Error ? ((UiState.Error<Void>) state).message : null;
        for (TextInputLayout input : inputs.values()) {
            input.setError(input == target ? error : null);
        }
        message.setText(target == null ? error : null);
        message.setVisibility(error != null && target == null ? View.VISIBLE : View.GONE);
    }
}
