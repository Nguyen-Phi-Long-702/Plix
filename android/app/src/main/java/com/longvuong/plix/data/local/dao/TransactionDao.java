package com.longvuong.plix.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.longvuong.plix.data.local.entity.TransactionEntity;

import java.util.List;

@Dao
public interface TransactionDao {
    @Insert
    void insert(TransactionEntity entity);

    @Update
    void update(TransactionEntity entity);

    @Query("SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY occurred_at DESC")
    LiveData<List<TransactionEntity>> getAll();

    @Query("SELECT * FROM transactions WHERE id = :id")
    TransactionEntity getById(String id);

    default LiveData<List<TransactionEntity>> searchByNote(String query) {
        // Người dùng có thể tìm ghi chú như "giảm 5%" hoặc "chuyến_1".
        String literal = query.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return searchByNoteOrCategoryPattern("%" + literal + "%");
    }

    @Query("SELECT * FROM transactions WHERE is_deleted = 0 AND (note LIKE :pattern ESCAPE '!' "
            + "OR category_id IN (SELECT id FROM categories WHERE is_deleted = 0 "
            + "AND name LIKE :pattern ESCAPE '!')) ORDER BY occurred_at DESC")
    LiveData<List<TransactionEntity>> searchByNoteOrCategoryPattern(String pattern);

    @Query("SELECT * FROM transactions WHERE is_recurring = 1 AND recurrence_parent_id IS NULL AND is_deleted = 0")
    List<TransactionEntity> getActiveRecurringTemplates();

    @Query("SELECT * FROM transactions WHERE recurrence_parent_id = :templateId AND is_deleted = 0")
    List<TransactionEntity> getInstancesByRecurrenceParentId(String templateId);

    @Query("SELECT * FROM transactions WHERE recurrence_parent_id = :templateId")
    List<TransactionEntity> getAllInstancesByRecurrenceParentId(String templateId);

    @Query("SELECT * FROM transactions WHERE is_deleted = 0")
    List<TransactionEntity> getAllOnce();

    @Query("SELECT * FROM transactions WHERE sync_status = 'pending' AND user_id = :userId ORDER BY updated_at ASC")
    List<TransactionEntity> getPendingSync(String userId);

    @Query("UPDATE transactions SET sync_status = 'synced' WHERE id = :id AND updated_at = :updatedAt")
    void markSynced(String id, long updatedAt);

    @Query("SELECT COUNT(*) FROM transactions WHERE is_deleted = 0 AND category_id IN (:categoryIds)")
    int countActiveByCategoryIds(List<String> categoryIds);

    @Query("SELECT COUNT(*) FROM transactions WHERE user_id = :userId AND category_id = :categoryId "
            + "AND id != :excludeTransactionId AND sync_status = 'pending' AND is_deleted = 0")
    int countPendingByCategory(String userId, String categoryId, String excludeTransactionId);

    @Query("SELECT * FROM transactions WHERE is_deleted = 0 AND amount = :amount AND category_id = :categoryId "
            + "AND occurred_at >= :dayStart AND occurred_at < :dayEnd ORDER BY occurred_at DESC LIMIT 1")
    TransactionEntity findSimilar(long amount, String categoryId, long dayStart, long dayEnd);
    @Query("DELETE FROM transactions WHERE user_id = :userId")
    void deleteAllByUserId(String userId);
}
