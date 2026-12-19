package com.longvuong.plix.presentation.settings;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.longvuong.plix.R;

// Luôn xác nhận trước khi xoá phiên, kể cả khi đồng bộ lần cuối thành công.
public final class LogoutConfirmationDialog {

    private LogoutConfirmationDialog() {
    }

    public static AlertDialog show(Context context, int pendingCount, Runnable onCancel, Runnable onConfirm) {
        boolean pending = pendingCount > 0;
        AlertDialog dialog = new MaterialAlertDialogBuilder(context, R.style.ThemeOverlay_Plix_MaterialAlertDialog)
                .setTitle(pending ? R.string.logout_pending : R.string.logout)
                .setMessage(pending ? context.getString(R.string.logout_warning, pendingCount)
                        : context.getString(R.string.logout_question))
                .setCancelable(false)
                .setNegativeButton(R.string.cancel, (d, which) -> onCancel.run())
                .setPositiveButton(pending ? R.string.logout_anyway : R.string.logout,
                        (d, which) -> onConfirm.run())
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(context, R.color.budget_progress_danger));
        return dialog;
    }
}
