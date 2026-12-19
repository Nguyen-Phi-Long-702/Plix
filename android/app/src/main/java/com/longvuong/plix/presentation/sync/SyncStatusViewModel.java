package com.longvuong.plix.presentation.sync;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.core.executor.AppExecutors;
import com.longvuong.plix.data.repository.SyncRepository;
import com.longvuong.plix.data.sync.SyncStatus;

import java.util.function.Consumer;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class SyncStatusViewModel extends ViewModel {
    private final SyncRepository syncRepository;
    private final AppExecutors appExecutors;

    @Inject
    public SyncStatusViewModel(SyncRepository syncRepository, AppExecutors appExecutors) {
        this.syncRepository = syncRepository;
        this.appExecutors = appExecutors;
    }

    public LiveData<SyncStatus> getSyncStatus() {
        return syncRepository.getSyncStatus();
    }

    @Nullable
    public String getLastSyncError() {
        return syncRepository.getLastSyncError();
    }

    public long getLastSuccessAt() {
        return syncRepository.getLastSuccessAt();
    }

    //Đếm thay đổi còn chờ ở luồng nền rồi trả kết quả về luồng chính (TK04)
    public void loadPendingCount(Consumer<Integer> onLoaded) {
        appExecutors.diskIO().execute(() -> {
            int count = syncRepository.countPendingChanges();
            appExecutors.mainThread().execute(() -> onLoaded.accept(count));
        });
    }

    public LiveData<Boolean> getDeletedCategoryNotice() {
        return syncRepository.getDeletedCategoryNotice();
    }

    public void onDeletedCategoryNoticeHandled() {
        syncRepository.onDeletedCategoryNoticeHandled();
    }
}