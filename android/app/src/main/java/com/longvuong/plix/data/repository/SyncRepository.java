package com.longvuong.plix.data.repository;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.longvuong.plix.data.sync.SyncStatus;

public interface SyncRepository {
    LiveData<SyncStatus> getSyncStatus();

    @Nullable
    String getLastSyncError();

    void requestSync();

    void requestSyncNow();

    long getLastSuccessAt();

    boolean isOnline();

    LiveData<Boolean> getDeletedCategoryNotice();

    void onDeletedCategoryNoticeHandled();

    //Số bản ghi trên máy đang chờ gửi lên máy chủ (cả 5 bảng); đọc Room nên chỉ gọi ở luồng nền. 0 khi chưa có người dùng
    int countPendingChanges();
}