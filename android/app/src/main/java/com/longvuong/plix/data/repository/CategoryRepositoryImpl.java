package com.longvuong.plix.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.longvuong.plix.core.error.ErrorMapper;
import com.longvuong.plix.core.error.RepositoryCallback;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.core.executor.AppExecutors;
import com.longvuong.plix.data.local.dao.CategoryDao;
import com.longvuong.plix.data.local.entity.CategoryEntity;
import com.longvuong.plix.data.sync.SyncScheduler;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class CategoryRepositoryImpl implements CategoryRepository {
    private final CategoryDao categoryDao;
    private final AppExecutors appExecutors;
    private final ErrorMapper errorMapper;
    private final SyncScheduler syncScheduler;

    @Inject
    public CategoryRepositoryImpl(CategoryDao categoryDao, AppExecutors appExecutors, ErrorMapper errorMapper, SyncScheduler syncScheduler) {
        this.categoryDao = categoryDao;
        this.appExecutors = appExecutors;
        this.errorMapper = errorMapper;
        this.syncScheduler = syncScheduler;
    }

    @Override
    public LiveData<List<CategoryEntity>> getActiveCategories() {
        return Transformations.map(categoryDao.getActiveCategories(), CategoryRepositoryImpl::sortCategories);
    }

    static List<CategoryEntity> sortCategories(List<CategoryEntity> categories) {
        // SQLite ORDER BY name không áp dụng bảng chữ cái tiếng Việt.
        Collator vietnamese = Collator.getInstance(new Locale("vi", "VN"));
        List<CategoryEntity> sorted = new ArrayList<>(categories);
        sorted.sort(Comparator.comparing((CategoryEntity c) -> c.type)
                .thenComparing(c -> c.name, vietnamese));
        return sorted;
    }

    @Override
    public void insert(CategoryEntity entity, RepositoryCallback<Void> callback) {
        appExecutors.diskIO().execute(() -> {
            try {
                categoryDao.insert(entity);
                syncScheduler.requestSync();
                notifySuccess(callback);
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    @Override
    public void update(CategoryEntity entity, RepositoryCallback<Void> callback) {
        appExecutors.diskIO().execute(() -> {
            try {
                categoryDao.update(entity);
                syncScheduler.requestSync();
                notifySuccess(callback);
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    @Override
    public void findSystemCategoryByNameAndType(String name, String type, RepositoryCallback<CategoryEntity> callback) {
        appExecutors.diskIO().execute(() -> {
            try {
                CategoryEntity found = categoryDao.findSystemCategoryByNameAndType(name, type);
                appExecutors.mainThread().execute(() -> callback.onResult(new Result.Success<>(found)));
            } catch (Exception e) {
                Result<CategoryEntity> error = errorMapper.mapThrowable(e);
                appExecutors.mainThread().execute(() -> callback.onResult(error));
            }
        });
    }

    private void notifySuccess(RepositoryCallback<Void> callback) {
        appExecutors.mainThread().execute(() -> callback.onResult(new Result.Success<>(null)));
    }

    private void notifyError(RepositoryCallback<Void> callback, Exception e) {
        Result<Void> error = errorMapper.mapThrowable(e);
        appExecutors.mainThread().execute(() -> callback.onResult(error));
    }


}
