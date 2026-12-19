package com.longvuong.plix.domain.usecase.transaction;

import com.longvuong.plix.core.error.RepositoryCallback;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.TransactionRepository;
import com.longvuong.plix.domain.usecase.budget.CheckBudgetThresholdUseCase;
import com.longvuong.plix.domain.validation.FormValidator;

import javax.inject.Inject;

public class AddTransactionUseCase {
    private final TransactionRepository transactionRepository;
    private final FormValidator formValidator;
    private final CheckBudgetThresholdUseCase checkBudgetThresholdUseCase;

    @Inject
    public AddTransactionUseCase(TransactionRepository transactionRepository, FormValidator formValidator, CheckBudgetThresholdUseCase checkBudgetThresholdUseCase) {
        this.transactionRepository = transactionRepository;
        this.formValidator = formValidator;
        this.checkBudgetThresholdUseCase = checkBudgetThresholdUseCase;
    }

    public void execute(TransactionEntity entity, RepositoryCallback<Void> callback) {
        Result<Void> validation = formValidator.validateTransaction(entity.amount, entity.note, entity.occurredAt);
        if (validation instanceof Result.Error) {
            callback.onResult(validation);
            return;
        }
        transactionRepository.insert(entity, result -> {
            callback.onResult(result);
            if (result instanceof Result.Success) {
                checkBudgetThresholdUseCase.checkAfterAdd(entity);
            }
        });
    }

    //Lưu nếu id này chưa có trong cơ sở dữ liệu. Id đã có = lần lưu trước đã ghi dòng này rồi -> coi là thành công, không ghi lại (tránh trùng khi thử lại)
    public void executeIfAbsent(TransactionEntity entity, RepositoryCallback<Void> callback) {
        transactionRepository.getById(entity.id, existing -> {
            if (existing instanceof Result.Success && ((Result.Success<TransactionEntity>) existing).data != null) {
                callback.onResult(new Result.Success<>(null));
                return;
            }
            execute(entity, callback);
        });
    }
}