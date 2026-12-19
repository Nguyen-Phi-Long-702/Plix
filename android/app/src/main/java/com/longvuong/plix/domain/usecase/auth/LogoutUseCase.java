package com.longvuong.plix.domain.usecase.auth;

import com.longvuong.plix.data.repository.LogoutRepository;

import javax.inject.Inject;

//Logout Flow. Các method chạy đồng bộ, ViewModel gọi trên luồng nền
public class LogoutUseCase {
    static final long FINAL_SYNC_TIMEOUT_MILLIS = 10_000L;

    private final LogoutRepository logoutRepository;

    @Inject
    public LogoutUseCase(LogoutRepository logoutRepository) {
        this.logoutRepository = logoutRepository;
    }

    //Bước 2-3: kiểm tra pending (5 bảng) -> huỷ/chờ SyncWorker -> thử đồng bộ lần cuối (bỏ qua nếu mất mạng)
    public LogoutOutcome start() {
        if (logoutRepository.countPendingChanges() == 0) {
            return LogoutOutcome.needsConfirmation(0);
        }
        logoutRepository.cancelRunningSync();
        if (logoutRepository.isOnline()) {
            logoutRepository.pushAllPending(FINAL_SYNC_TIMEOUT_MILLIS);
        }
        return LogoutOutcome.needsConfirmation(logoutRepository.countPendingChanges());
    }

    //Bước 4: người dùng chọn "Vẫn đăng xuất (mất thay đổi chưa đồng bộ)"
    public void confirmLogoutAnyway() {
        logoutRepository.clearLocalSession();
    }

    //Bước 4: người dùng chọn "Huỷ, để tôi thử lại sau" -> không đăng xuất, không xoá gì, bật lại đồng bộ nền
    public void cancelLogout() {
        logoutRepository.resumeSync();
    }
}
