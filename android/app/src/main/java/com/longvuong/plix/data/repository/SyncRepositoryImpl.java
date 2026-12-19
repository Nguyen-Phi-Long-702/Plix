package com.longvuong.plix.data.repository;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.longvuong.plix.data.sync.DeletedCategoryNotice;
import com.longvuong.plix.data.sync.SyncPreferences;
import com.longvuong.plix.data.sync.SyncStatus;
import com.longvuong.plix.data.sync.SyncTables;
import com.longvuong.plix.data.sync.SyncWorker;
import com.longvuong.plix.data.sync.SyncScheduler;
import com.longvuong.plix.data.sync.SyncableEntity;
import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.network.NetworkObserver;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class SyncRepositoryImpl implements SyncRepository {
    private final SyncPreferences syncPreferences;
    private final SyncScheduler syncScheduler;
    private final DeletedCategoryNotice deletedCategoryNotice;
    private final NetworkObserver networkObserver;
    private final AuthManager authManager;
    private final SyncTables syncTables;
    private final LiveData<SyncStatus> syncStatus;

    @Inject
    public SyncRepositoryImpl(@ApplicationContext Context context, SyncPreferences syncPreferences, SyncScheduler syncScheduler, DeletedCategoryNotice deletedCategoryNotice, NetworkObserver networkObserver, AuthManager authManager, SyncTables syncTables) {
        this.syncPreferences = syncPreferences;
        this.syncScheduler = syncScheduler;
        this.deletedCategoryNotice = deletedCategoryNotice;
        this.networkObserver = networkObserver;
        this.authManager = authManager;
        this.syncTables = syncTables;
        LiveData<List<WorkInfo>> workInfos = WorkManager.getInstance(context).getWorkInfosByTagLiveData(SyncWorker.TAG);
        this.syncStatus = Transformations.map(workInfos, infos -> toSyncStatus(infos));
    }

    @Override
    public LiveData<SyncStatus> getSyncStatus() {
        return syncStatus;
    }

    @Nullable
    @Override
    public String getLastSyncError() {
        return syncPreferences.getLastError();
    }

    public void requestSync() {
        syncScheduler.requestSync();
    }

    @Override
    public void requestSyncNow() {
        syncScheduler.requestSyncNow();
    }

    @Override
    public long getLastSuccessAt() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) {
            return 0L; //chưa có người dùng thì coi như chưa có lần đồng bộ nào
        }
        return syncPreferences.getLastSuccessAt(userId);
    }

    @Override
    public boolean isOnline() {
        //Chưa có giá trị thì coi như không có mạng, giống LogoutRepositoryImpl.isOnline
        return Boolean.TRUE.equals(networkObserver.getIsConnected().getValue());
    }

    @Override
    public int countPendingChanges() {
        String userId = authManager.getCurrentUserId();
        if (userId == null) {
            return 0;
        }
        int total = 0;
        for (SyncableEntity<?, ?> table : syncTables.inSyncOrder()) {
            total += table.getPendingSync(userId).size();
        }
        return total;
    }

    @Override
    public LiveData<Boolean> getDeletedCategoryNotice() {
        return deletedCategoryNotice.getShouldShow();
    }

    @Override
    public void onDeletedCategoryNoticeHandled() {
        deletedCategoryNotice.markHandled();
    }

    private SyncStatus toSyncStatus(@Nullable List<WorkInfo> workInfos) {
        if (workInfos == null) {
            return SyncStatus.IDLE;
        }
        boolean hasErrorState = false;
        for (WorkInfo info : workInfos) {
            WorkInfo.State state = info.getState();
            if (state == WorkInfo.State.RUNNING) {
                return SyncStatus.SYNCING;
            }
            if (state == WorkInfo.State.FAILED || (state == WorkInfo.State.ENQUEUED && info.getRunAttemptCount() > 0)) {
                hasErrorState = true;
            }
        }
        return (hasErrorState && syncPreferences.getLastError() != null) ? SyncStatus.ERROR : SyncStatus.IDLE;
    }
}