package com.longvuong.plix.domain.usecase.transaction;

import androidx.lifecycle.LiveData;

import com.longvuong.plix.core.error.RepositoryCallback;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.core.error.ErrorType;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class FakeTransactionRepository implements TransactionRepository {
    boolean insertCalled;
    int insertCount;
    final List<String> insertedIds = new ArrayList<>();
    final Map<String, TransactionEntity> stored = new HashMap<>();
    int failInsertAtCall; //0 = không giả lập lỗi; n = lần gọi insert thứ n trả lỗi
    boolean updateCalled;
    TransactionEntity lastInserted;
    TransactionEntity lastUpdated;
    Result<Integer> countPendingResult = new Result.Success<>(0);
    boolean countPendingCalled;
    String lastExcludedTransactionId;
    Result<TransactionEntity> findSimilarResult = new Result.Success<>(null);
    boolean findSimilarCalled;
    long lastSimilarAmount;
    String lastSimilarCategoryId;
    long lastSimilarDayStart;
    long lastSimilarDayEnd;

    @Override
    public LiveData<List<TransactionEntity>> getAll() {
        return null;
    }

    @Override
    public LiveData<List<TransactionEntity>> searchByNote(String query) {
        return null;
    }

    @Override
    public void insert(TransactionEntity entity, RepositoryCallback<Void> callback) {
        insertCalled = true;
        insertCount++;
        lastInserted = entity;
        insertedIds.add(entity.id);
        if (failInsertAtCall == insertCount) {
            callback.onResult(new Result.Error<>(ErrorType.UNKNOWN, "Lỗi lưu giả lập", null));
            return;
        }
        stored.put(entity.id, entity);
        callback.onResult(new Result.Success<>(null));
    }

    @Override
    public void update(TransactionEntity entity, RepositoryCallback<Void> callback) {
        updateCalled = true;
        lastUpdated = entity;
        callback.onResult(new Result.Success<>(null));
    }

    @Override
    public void getById(String id, RepositoryCallback<TransactionEntity> callback) {
        callback.onResult(new Result.Success<>(stored.get(id)));
    }

    @Override
    public void getAllOnce(RepositoryCallback<List<TransactionEntity>> callback) {
        callback.onResult(new Result.Success<>(new ArrayList<>()));
    }

    @Override
    public void countPendingByCategory(String userId, String categoryId, String excludeTransactionId, RepositoryCallback<Integer> callback) {
        countPendingCalled = true;
        lastExcludedTransactionId = excludeTransactionId;
        callback.onResult(countPendingResult);
    }
    @Override
    public void findSimilar(long amount, String categoryId, long dayStart, long dayEnd, RepositoryCallback<TransactionEntity> callback) {
        findSimilarCalled = true;
        lastSimilarAmount = amount;
        lastSimilarCategoryId = categoryId;
        lastSimilarDayStart = dayStart;
        lastSimilarDayEnd = dayEnd;
        callback.onResult(findSimilarResult);
    }
}