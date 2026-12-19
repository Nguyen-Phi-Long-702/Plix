package com.longvuong.plix.domain.usecase.auth;

// Chỉ đánh dấu đã đăng xuất sau khi người dùng xác nhận.
public final class LogoutOutcome {
    public final boolean isLoggedOut;
    public final int pendingCount;

    private LogoutOutcome(boolean isLoggedOut, int pendingCount) {
        this.isLoggedOut = isLoggedOut;
        this.pendingCount = pendingCount;
    }

    public static LogoutOutcome loggedOut() {
        return new LogoutOutcome(true, 0);
    }

    public static LogoutOutcome needsConfirmation(int pendingCount) {
        return new LogoutOutcome(false, pendingCount);
    }
}
