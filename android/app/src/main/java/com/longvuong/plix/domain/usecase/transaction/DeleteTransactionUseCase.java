package com.longvuong.plix.domain.usecase.transaction;

import com.longvuong.plix.core.error.RepositoryCallback;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.TransactionRepository;

import javax.inject.Inject;

public class DeleteTransactionUseCase {

    private final TransactionRepository transactionRepository;

    @Inject
    public DeleteTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void execute(TransactionEntity entity, RepositoryCallback<Void> callback) {
        boolean wasDeleted = entity.isDeleted;
        long previousUpdate = entity.updatedAt;
        String previousStatus = entity.syncStatus;
        entity.isDeleted = true;
        entity.updatedAt = System.currentTimeMillis();
        entity.syncStatus = "pending";
        transactionRepository.update(entity, result -> {
            // Danh sách và màn sửa còn giữ cùng bản ghi khi Room báo lỗi.
            if (result instanceof Result.Error) {
                entity.isDeleted = wasDeleted;
                entity.updatedAt = previousUpdate;
                entity.syncStatus = previousStatus;
            }
            callback.onResult(result);
        });
    }
}
