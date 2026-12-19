package com.longvuong.plix.presentation.transaction;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import com.longvuong.plix.core.auth.AuthManager;
import com.longvuong.plix.core.error.RepositoryCallback;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.data.local.entity.CategoryEntity;
import com.longvuong.plix.data.local.entity.TransactionEntity;
import com.longvuong.plix.data.repository.AiRepository;
import com.longvuong.plix.data.repository.CategoryRepository;
import com.longvuong.plix.data.repository.CategorySuggestion;
import com.longvuong.plix.data.repository.TransactionRepository;
import com.longvuong.plix.data.repository.AnomalyResult;
import com.longvuong.plix.domain.usecase.transaction.AnomalyCheckOutcome;
import com.longvuong.plix.domain.usecase.transaction.CheckTransactionAnomalyUseCase;
import com.longvuong.plix.domain.usecase.transaction.AddTransactionUseCase;
import com.longvuong.plix.domain.usecase.transaction.UpdateTransactionUseCase;
import com.longvuong.plix.domain.usecase.transaction.DeleteTransactionUseCase;
import com.longvuong.plix.domain.validation.FormValidator;
import com.longvuong.plix.presentation.common.UiState;
import com.longvuong.plix.domain.usecase.transaction.FindSimilarTransactionUseCase;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AddEditTransactionViewModel extends ViewModel {
    public static final String ARG_TRANSACTION_ID = "transactionId";

    private static final String KEY_AMOUNT = "draft_amount";
    private static final String KEY_TYPE = "draft_type";
    private static final String KEY_CATEGORY_ID = "draft_category_id";
    private static final String KEY_OCCURRED_AT = "draft_occurred_at";
    private static final String KEY_PAYMENT_METHOD = "draft_payment_method";
    private static final String KEY_NOTE = "draft_note";
    private static final String KEY_LOADED = "draft_loaded";
    private static final String KEY_RECURRING = "draft_recurring";
    private static final String KEY_RECURRING_DAY = "draft_recurring_day";
    private static final String KEY_WARNING_DISMISSED = "draft_receipt_warning_dismissed";
    private static final String AMOUNT_UNCERTAIN_WARNING =
            "Số tiền đọc từ hoá đơn chưa chắc chắn. Hãy đối chiếu với tổng thực trả trên hoá đơn.";
    private static final String DATE_ESTIMATED_WARNING =
            "Hoá đơn không có ngày hợp lệ nên Plix điền ngày hôm nay. Hãy kiểm tra ngày.";
    private static final String RECURRENCE_RULE_PREFIX = "MONTHLY:";
    private static final long CATEGORIZE_DEBOUNCE_MS = 500;
    private static final float LOW_CONFIDENCE_THRESHOLD = 0.4f;
    private static final String ANOMALY_TITLE_HIGH = "Chi tiêu cao bất thường";
    private static final String ANOMALY_TITLE_LOW = "Chi tiêu thấp bất thường";
    private static final String ANOMALY_LOW_REMINDER = " Chỉ để bạn lưu ý, không phải lỗi.";
    private static final String ANOMALY_INSUFFICIENT_DATA_MESSAGE = "Plix cần ít nhất 5 giao dịch trong danh mục này để phát hiện khoản chi bất thường.";
    private static final String SIMILAR_WARNING_TITLE = "Giao dịch tương tự đã tồn tại";
    private static final String UNKNOWN_CATEGORY_NAME = "Danh mục không xác định";
    private final SavedStateHandle savedStateHandle;
    private final AddTransactionUseCase addTransactionUseCase;
    private final UpdateTransactionUseCase updateTransactionUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;
    private final FormValidator formValidator;
    private final AuthManager authManager;
    private final AiRepository aiRepository;
    private final CheckTransactionAnomalyUseCase checkTransactionAnomalyUseCase;
    private final TransactionRepository transactionRepository;
    private final FindSimilarTransactionUseCase findSimilarTransactionUseCase;

    private final ScheduledExecutorService categorizeDebounceExecutor =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "categorize-debounce");
                thread.setDaemon(true);
                return thread;
            });
    private ScheduledFuture<?> pendingCategorizeTask;
    private volatile String lastCategorizedNote;
    private volatile String suggestedCategoryId;
    private volatile boolean suggestedCategoryLowConfidence;
    private final MediatorLiveData<UiState<CategorySuggestionUiModel>> categorySuggestionState = new MediatorLiveData<>();
    private final MutableLiveData<UiState<AnomalyBannerUiModel>> anomalyBannerState = new MutableLiveData<>();
    //null = chưa có / không phải giao dịch tự tạo; "" = mẫu định kỳ không có ghi chú
    private final MutableLiveData<String> autoGeneratedSourceNote = new MutableLiveData<>();
    //Cảnh báo từ Quét hoá đơn (số tiền chưa chắc / ngày tự điền); null = không có hoặc đã được người dùng xác nhận
    private final MutableLiveData<String> receiptWarning = new MutableLiveData<>();
    private final MutableLiveData<UiState<SimilarWarningUiModel>> similarWarningState = new MutableLiveData<>();
    private int similarCheckSequence;
    private final MutableLiveData<Boolean> closeScreen = new MutableLiveData<>(false);

    private final String editingTransactionId;
    private TransactionEntity loadedEntity;

    private List<CategoryEntity> allCategories = new ArrayList<>();

    private final MutableLiveData<Boolean> formReady = new MutableLiveData<>(false);
    private final MutableLiveData<UiState<Void>> saveState = new MutableLiveData<>();
    private final MediatorLiveData<List<CategoryEntity>> filteredCategories = new MediatorLiveData<>();

    @Inject
    public AddEditTransactionViewModel(
            SavedStateHandle savedStateHandle,
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository,
            AddTransactionUseCase addTransactionUseCase,
            UpdateTransactionUseCase updateTransactionUseCase,
            FormValidator formValidator,
            AuthManager authManager,
            AiRepository aiRepository,
            CheckTransactionAnomalyUseCase checkTransactionAnomalyUseCase,
            FindSimilarTransactionUseCase findSimilarTransactionUseCase,
            DeleteTransactionUseCase deleteTransactionUseCase) {
        this.savedStateHandle = savedStateHandle;
        this.addTransactionUseCase = addTransactionUseCase;
        this.updateTransactionUseCase = updateTransactionUseCase;
        this.deleteTransactionUseCase = deleteTransactionUseCase;
        this.formValidator = formValidator;
        this.authManager = authManager;
        this.aiRepository = aiRepository;
        this.checkTransactionAnomalyUseCase = checkTransactionAnomalyUseCase;
        this.transactionRepository = transactionRepository;
        this.findSimilarTransactionUseCase = findSimilarTransactionUseCase;
        this.editingTransactionId = savedStateHandle.get(ARG_TRANSACTION_ID);

        Boolean alreadyLoaded = savedStateHandle.get(KEY_LOADED);
        if (Boolean.TRUE.equals(alreadyLoaded) && editingTransactionId == null) {
            formReady.setValue(true);
        } else if (editingTransactionId == null) {
            initDefaultsForAdd();
        } else {
            loadExistingTransaction(transactionRepository, editingTransactionId);
        }
        if (editingTransactionId == null) {
            initReceiptWarning();
        }

        filteredCategories.addSource(categoryRepository.getActiveCategories(), categories -> {
            allCategories = categories != null ? categories : new ArrayList<>();
            updateFilteredCategories();
        });
        categorySuggestionState.setValue(new UiState.Empty<>());
        anomalyBannerState.setValue(new UiState.Empty<>());
        similarWarningState.setValue(new UiState.Empty<>());
        categorySuggestionState.addSource(aiRepository.observeConnectivity(), isConnected -> {
            if (Boolean.FALSE.equals(isConnected)) {
                hideSuggestionDueToOffline(); //mất mạng -> ẩn hẳn khối gợi ý
            }
        });
    }

    private void initDefaultsForAdd() {
        savedStateHandle.set(KEY_AMOUNT, 0L);
        savedStateHandle.set(KEY_TYPE, "expense");
        savedStateHandle.set(KEY_CATEGORY_ID, (String) null);
        savedStateHandle.set(KEY_OCCURRED_AT, System.currentTimeMillis());
        savedStateHandle.set(KEY_PAYMENT_METHOD, "cash");
        savedStateHandle.set(KEY_NOTE, "");
        savedStateHandle.set(KEY_RECURRING, false);
        savedStateHandle.set(KEY_RECURRING_DAY, LocalDate.now().getDayOfMonth());
        applyPrefill();
        savedStateHandle.set(KEY_LOADED, true);
        formReady.setValue(true);
    }

    private void applyPrefill() {
        Long amount = savedStateHandle.get(TransactionPrefillArgs.KEY_AMOUNT);
        if (amount != null && amount > 0) {
            savedStateHandle.set(KEY_AMOUNT, amount);
        }
        String type = savedStateHandle.get(TransactionPrefillArgs.KEY_TYPE);
        if (type != null && !type.isEmpty()) {
            savedStateHandle.set(KEY_TYPE, type);
        }
        Long occurredAt = savedStateHandle.get(TransactionPrefillArgs.KEY_OCCURRED_AT);
        if (occurredAt != null && occurredAt > 0) {
            savedStateHandle.set(KEY_OCCURRED_AT, occurredAt);
        }
        String categoryId = savedStateHandle.get(TransactionPrefillArgs.KEY_CATEGORY_ID);
        if (categoryId != null && !categoryId.isEmpty()) {
            savedStateHandle.set(KEY_CATEGORY_ID, categoryId);
        }
        Integer recurringDay = savedStateHandle.get(TransactionPrefillArgs.KEY_RECURRING_DAY);
        if (recurringDay != null && recurringDay > 0) {
            savedStateHandle.set(KEY_RECURRING, true);
            savedStateHandle.set(KEY_RECURRING_DAY, recurringDay);
        }
        String note = savedStateHandle.get(TransactionPrefillArgs.KEY_NOTE);
        if (note != null && !note.isEmpty()) {
            setNote(note);
        }
    }

    private void loadExistingTransaction(TransactionRepository transactionRepository, String id) {
        transactionRepository.getById(id, result -> {
            if (result instanceof Result.Success) {
                TransactionEntity entity = ((Result.Success<TransactionEntity>) result).data;
                String userId = authManager.getCurrentUserId();
                if (entity == null || entity.isDeleted || userId == null || !userId.equals(entity.userId)) {
                    saveState.setValue(new UiState.Error<>("Không tìm thấy giao dịch cần sửa"));
                    return;
                }
                loadedEntity = entity;
                if (Boolean.TRUE.equals(savedStateHandle.get(KEY_LOADED))) {
                    // Sau khi tiến trình bị tạo lại, giữ nội dung đã sửa và nạp lại bản ghi gốc.
                    if (entity.recurrenceParentId != null) {
                        loadAutoGeneratedSourceNote(entity.recurrenceParentId);
                    }
                    formReady.setValue(true);
                    updateFilteredCategories();
                    return;
                }
                savedStateHandle.set(KEY_AMOUNT, entity.amount);
                savedStateHandle.set(KEY_TYPE, entity.type);
                savedStateHandle.set(KEY_CATEGORY_ID, entity.categoryId);
                savedStateHandle.set(KEY_OCCURRED_AT, entity.occurredAt);
                savedStateHandle.set(KEY_PAYMENT_METHOD, entity.paymentMethod);
                savedStateHandle.set(KEY_NOTE, entity.note != null ? entity.note : "");
                savedStateHandle.set(KEY_RECURRING, entity.isRecurring);
                savedStateHandle.set(KEY_RECURRING_DAY, parseRecurringDay(entity.recurrenceRule));
                if (entity.recurrenceParentId != null) {
                    loadAutoGeneratedSourceNote(entity.recurrenceParentId);
                }
                savedStateHandle.set(KEY_LOADED, true);
                formReady.setValue(true);
                updateFilteredCategories();
            } else {
                Result.Error<TransactionEntity> error = (Result.Error<TransactionEntity>) result;
                saveState.setValue(new UiState.Error<>(error.message));
            }
        });
    }

    private void updateFilteredCategories() {
        String currentType = getType();
        List<CategoryEntity> filtered = new ArrayList<>();
        for (CategoryEntity category : allCategories) {
            if (category.type.equals(currentType)) {
                filtered.add(category);
            }
        }
        filteredCategories.setValue(filtered);
    }

    private int parseRecurringDay(@Nullable String recurrenceRule) {
        if (recurrenceRule != null && recurrenceRule.startsWith(RECURRENCE_RULE_PREFIX)) {
            try {
                int day = Integer.parseInt(recurrenceRule.substring(RECURRENCE_RULE_PREFIX.length()));
                if (day >= 1 && day <= 31) {
                    return day;
                }
            } catch (NumberFormatException ignored) {
                //Rule hỏng: dùng ngày mặc định bên dưới
            }
        }
        return LocalDate.now().getDayOfMonth();
    }

    //Lấy ghi chú của mẫu định kỳ gốc để hiện trong banner của giao dịch tự tạo
    private void loadAutoGeneratedSourceNote(String parentId) {
        transactionRepository.getById(parentId, result -> {
            String note = "";
            if (result instanceof Result.Success) {
                TransactionEntity parent = ((Result.Success<TransactionEntity>) result).data;
                if (parent != null && parent.note != null) {
                    note = parent.note.trim();
                }
            }
            autoGeneratedSourceNote.setValue(note);
        });
    }

    public boolean isEditMode() {
        return editingTransactionId != null;
    }

    public LiveData<Boolean> getFormReady() {
        return formReady;
    }

    public LiveData<List<CategoryEntity>> getFilteredCategories() {
        return filteredCategories;
    }

    public LiveData<UiState<Void>> getSaveState() {
        return saveState;
    }

    public long getAmount() {
        Long value = savedStateHandle.get(KEY_AMOUNT);
        return value != null ? value : 0L;
    }

    public void setAmount(long amount) {
        savedStateHandle.set(KEY_AMOUNT, amount);
        refreshSimilarWarning();
    }

    public String getType() {
        String value = savedStateHandle.get(KEY_TYPE);
        return value != null ? value : "expense";
    }

    public void setType(String type) {
        savedStateHandle.set(KEY_TYPE, type);
        String currentCategoryId = getCategoryId();
        if (currentCategoryId != null) {
            boolean stillValid = false;
            for (CategoryEntity category : allCategories) {
                if (category.id.equals(currentCategoryId) && category.type.equals(type)) {
                    stillValid = true;
                    break;
                }
            }
            if (!stillValid) {
                setCategoryId(null);
            }
        }
        updateFilteredCategories();
    }

    @Nullable
    public String getCategoryId() {
        return savedStateHandle.get(KEY_CATEGORY_ID);
    }

    public void setCategoryId(@Nullable String categoryId) {
        savedStateHandle.set(KEY_CATEGORY_ID, categoryId);
        refreshSimilarWarning();
    }

    public long getOccurredAt() {
        Long value = savedStateHandle.get(KEY_OCCURRED_AT);
        return value != null ? value : System.currentTimeMillis();
    }

    public void setOccurredAt(long occurredAt) {
        savedStateHandle.set(KEY_OCCURRED_AT, occurredAt);
        refreshSimilarWarning();
    }

    @Nullable
    public String getPaymentMethod() {
        return savedStateHandle.get(KEY_PAYMENT_METHOD);
    }

    public void setPaymentMethod(@Nullable String paymentMethod) {
        savedStateHandle.set(KEY_PAYMENT_METHOD, paymentMethod);
    }

    public String getNote() {
        String value = savedStateHandle.get(KEY_NOTE);
        return value != null ? value : "";
    }

    public void setNote(String note) {
        savedStateHandle.set(KEY_NOTE, note);
        scheduleCategorize(note);
    }

    public boolean isRecurring() {
        Boolean value = savedStateHandle.get(KEY_RECURRING);
        return value != null && value;
    }

    public void setRecurring(boolean recurring) {
        savedStateHandle.set(KEY_RECURRING, recurring);
    }

    public int getRecurringDay() {
        Integer value = savedStateHandle.get(KEY_RECURRING_DAY);
        return value != null ? value : 1;
    }

    public void setRecurringDay(int day) {
        savedStateHandle.set(KEY_RECURRING_DAY, day);
    }

    //Giao dịch do RecurringTransactionWorker tự tạo (có recurrenceParentId): form không cho đổi cấu hình định kỳ
    public boolean isAutoGenerated() {
        return loadedEntity != null && loadedEntity.recurrenceParentId != null;
    }

    public LiveData<String> getAutoGeneratedSourceNote() {
        return autoGeneratedSourceNote;
    }

    public LiveData<UiState<SimilarWarningUiModel>> getSimilarWarningState() {
        return similarWarningState;
    }

    //Cảnh báo mềm: chỉ khi thêm mới, đã có số tiền > 0 và danh mục; không bao giờ chặn việc lưu
    private void refreshSimilarWarning() {
        int sequence = ++similarCheckSequence;
        long amount = getAmount();
        String categoryId = getCategoryId();
        if (isEditMode() || amount <= 0 || categoryId == null) {
            similarWarningState.setValue(new UiState.Empty<>());
            return;
        }
        findSimilarTransactionUseCase.execute(amount, categoryId, getOccurredAt(), result -> {
            if (sequence != similarCheckSequence) {
                return; //đã có thay đổi mới hơn trong lúc chờ truy vấn: bỏ kết quả cũ
            }
            TransactionEntity similar = result instanceof Result.Success
                    ? ((Result.Success<TransactionEntity>) result).data : null;
            if (similar == null) {
                similarWarningState.setValue(new UiState.Empty<>()); //không có giao dịch tương tự (hoặc lỗi đọc: bỏ qua, không chặn việc lưu)
                return;
            }
            similarWarningState.setValue(new UiState.Success<>(buildSimilarWarning(similar)));
        });
    }

    private SimilarWarningUiModel buildSimilarWarning(TransactionEntity similar) {
        String categoryName = UNKNOWN_CATEGORY_NAME;
        for (CategoryEntity category : allCategories) {
            if (category.id.equals(similar.categoryId)) {
                categoryName = category.name;
                break;
            }
        }
        LocalDate day = Instant.ofEpochMilli(similar.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate();
        String dayText = day.equals(LocalDate.now())
                ? "hôm nay"
                : "ngày " + day.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String money = NumberFormat.getInstance(new Locale("vi", "VN")).format(similar.amount) + "đ";
        return new SimilarWarningUiModel(SIMILAR_WARNING_TITLE,
                "Bạn đã ghi " + money + " cho " + categoryName + " " + dayText
                        + ". Vẫn có thể lưu thêm nếu đây là giao dịch thật khác.");
    }

    public Result<Void> validateAmountField(long amount) {
        return formValidator.validateAmount(amount);
    }

    public Result<Void> validateNoteField(String note) {
        return formValidator.validateNote(note);
    }

    public Result<Void> validateOccurredAtField(long occurredAt) {
        return formValidator.validateOccurredAt(occurredAt);
    }

    public void deleteCurrent() {
        if (loadedEntity == null || saveState.getValue() instanceof UiState.Loading
                || saveState.getValue() instanceof UiState.Success) {
            return;
        }
        if (!loadedEntity.userId.equals(authManager.getCurrentUserId())) {
            saveState.setValue(new UiState.Error<>("Phiên đăng nhập không hợp lệ, vui lòng đăng nhập lại"));
            return;
        }
        saveState.setValue(new UiState.Loading<>());
        deleteTransactionUseCase.execute(loadedEntity, result -> {
            if (result instanceof Result.Success) {
                closeScreen.setValue(true);
            } else {
                saveState.setValue(toUiState(result));
            }
        });
    }

    public void save() {
        if (saveState.getValue() instanceof UiState.Loading || saveState.getValue() instanceof UiState.Success
                || (isEditMode() && loadedEntity == null)) {
            return;
        }
        String userId = authManager.getCurrentUserId();
        if (userId == null || (isEditMode() && !userId.equals(loadedEntity.userId))) {
            saveState.setValue(new UiState.Error<>("Phiên đăng nhập không hợp lệ, vui lòng đăng nhập lại"));
            return;
        }

        String predictedCategoryIdSnapshot = suggestedCategoryId;

        TransactionEntity entity;
        if (isEditMode() && loadedEntity != null) {
            entity = loadedEntity;
        } else {
            entity = new TransactionEntity();
            entity.id = UUID.randomUUID().toString();
            entity.userId = userId;
            entity.recurrenceParentId = null;
            entity.isDeleted = false;
            entity.syncStatus = "pending";
            entity.updatedAt = System.currentTimeMillis();
        }

        entity.amount = getAmount();
        entity.type = getType();
        entity.categoryId = getCategoryId();
        entity.occurredAt = getOccurredAt();
        entity.paymentMethod = getPaymentMethod();
        entity.note = getNote();

        if (!isAutoGenerated()) {
            entity.isRecurring = isRecurring();
            entity.recurrenceRule = isRecurring() ? RECURRENCE_RULE_PREFIX + getRecurringDay() : null;
        }

        String transactionIdForCorrection = entity.id;
        String correctedCategoryIdForCorrection = entity.categoryId;
        String savedUserId = entity.userId;
        String savedType = entity.type;
        long savedAmount = entity.amount;

        saveState.setValue(new UiState.Loading<>());
        RepositoryCallback<Void> callback = result -> {
            saveState.setValue(toUiState(result));
            if (result instanceof Result.Success) {
                similarCheckSequence++; //bỏ kết quả kiểm tra tương tự đang chờ (nếu có)
                similarWarningState.setValue(new UiState.Empty<>()); //đã lưu xong thì không còn cảnh báo
                reportCorrectionIfNeeded(transactionIdForCorrection, predictedCategoryIdSnapshot, correctedCategoryIdForCorrection);
                startAnomalyCheckOrClose(transactionIdForCorrection, savedUserId, savedType, correctedCategoryIdForCorrection, savedAmount);
            }
        };

        if (isEditMode()) {
            updateTransactionUseCase.execute(entity, callback);
        } else {
            addTransactionUseCase.execute(entity, callback);
        }
    }

    private void reportCorrectionIfNeeded(String transactionId, @Nullable String predictedCategoryId, @Nullable String correctedCategoryId) {
        if (predictedCategoryId == null || correctedCategoryId == null || predictedCategoryId.equals(correctedCategoryId)) {
            return; //Không có gợi ý AI cho note hiện tại, hoặc user không sửa lại gợi ý -> không phải correction
        }
        aiRepository.submitCorrection(transactionId, predictedCategoryId, correctedCategoryId, result -> {
            //Best-effort, không cập nhật UI: đây là tín hiệu học cho AI, không ảnh hưởng tới giao dịch đã lưu thành công
        });
    }


    public LiveData<UiState<AnomalyBannerUiModel>> getAnomalyBannerState() {
        return anomalyBannerState;
    }

    public LiveData<String> getReceiptWarning() {
        return receiptWarning;
    }

    //Người dùng bấm "Đã kiểm tra": tắt banner và nhớ lại để xoay màn hình không hiện lại
    public void dismissReceiptWarning() {
        savedStateHandle.set(KEY_WARNING_DISMISSED, true);
        receiptWarning.setValue(null);
    }

    private void initReceiptWarning() {
        if (Boolean.TRUE.equals(savedStateHandle.get(KEY_WARNING_DISMISSED))) {
            return;
        }
        List<String> messages = new ArrayList<>();
        if (Boolean.TRUE.equals(savedStateHandle.get(TransactionPrefillArgs.KEY_AMOUNT_UNCERTAIN))) {
            messages.add(AMOUNT_UNCERTAIN_WARNING);
        }
        if (Boolean.TRUE.equals(savedStateHandle.get(TransactionPrefillArgs.KEY_DATE_ESTIMATED))) {
            messages.add(DATE_ESTIMATED_WARNING);
        }
        if (!messages.isEmpty()) {
            receiptWarning.setValue(String.join("\n", messages));
        }
    }

    public LiveData<Boolean> getCloseScreen() {
        return closeScreen;
    }

    //Người dùng đã đọc banner (bất thường / chưa đủ dữ liệu) và bấm "Xong" -> đóng màn hình, quay về màn hình trước
    public void finishAfterSave() {
        closeScreen.setValue(true);
    }

    private void startAnomalyCheckOrClose(String transactionId, @Nullable String userId, String type,
                                          @Nullable String categoryId, long amount) {
        boolean applicable = "expense".equals(type) && categoryId != null && userId != null;
        if (!applicable || isOffline()) {
            closeScreen.setValue(true); //thu nhập / chưa có danh mục / mất mạng -> không kiểm tra, đóng như cũ
            return;
        }
        anomalyBannerState.setValue(new UiState.Loading<>());
        checkTransactionAnomalyUseCase.execute(userId, transactionId, categoryId, amount, result -> {
            if (result instanceof Result.Success) {
                AnomalyCheckOutcome outcome = ((Result.Success<AnomalyCheckOutcome>) result).data;
                AnomalyResult.Level level = outcome.result.level;
                if (level == AnomalyResult.Level.HIGH || level == AnomalyResult.Level.LOW) {
                    anomalyBannerState.setValue(new UiState.Success<>(buildAnomalyBanner(outcome)));
                    return; //ở lại màn hình để người dùng đọc cảnh báo
                }
                if (level == AnomalyResult.Level.INSUFFICIENT_DATA) {
                    anomalyBannerState.setValue(new UiState.Success<>(buildInsufficientDataBanner()));
                    return; //ở lại màn hình để người dùng đọc lời nhắn (không phải cảnh báo, không phải lỗi)
                }
            }
            //Bình thường/lỗi: giao dịch đã lưu xong, lỗi AI không được chặn luồng -> đóng như cũ
            anomalyBannerState.setValue(new UiState.Empty<>());
            closeScreen.setValue(true);
        });
    }

    private AnomalyBannerUiModel buildAnomalyBanner(AnomalyCheckOutcome outcome) {
        boolean high = outcome.result.level == AnomalyResult.Level.HIGH;
        String explanation = outcome.result.explanation != null ? outcome.result.explanation : "";
        if (!high) {
            explanation = (explanation + ANOMALY_LOW_REMINDER).trim();
        }
        return new AnomalyBannerUiModel(
                high ? AnomalyBannerUiModel.Kind.HIGH : AnomalyBannerUiModel.Kind.LOW,
                high ? ANOMALY_TITLE_HIGH : ANOMALY_TITLE_LOW,
                explanation, outcome.hasOtherPendingInCategory);
    }

    private AnomalyBannerUiModel buildInsufficientDataBanner() {
        //Lời nhắn cố định, giọng tích cực: không dùng lời giải thích của máy chủ, không tiêu đề, không dòng chú thích đang chờ đồng bộ
        return new AnomalyBannerUiModel(AnomalyBannerUiModel.Kind.INSUFFICIENT_DATA, "",
                ANOMALY_INSUFFICIENT_DATA_MESSAGE, false);
    }

    public LiveData<UiState<CategorySuggestionUiModel>> getCategorySuggestionState() {
        return categorySuggestionState;
    }

    public void retryCategorize() {
        if (lastCategorizedNote == null) {
            return;
        }
        if (isOffline()) {
            hideSuggestionDueToOffline(); //AI-10: đang mất mạng thì không thử gọi lại API
            return;
        }
        requestCategorize(lastCategorizedNote);
    }
    public void applySuggestedCategory() {
        String id = suggestedCategoryId;
        if (id == null || suggestedCategoryLowConfidence) {
            return; //độ tin cậy thấp -> không tự động điền danh mục, để user chọn tay
        }
        String currentType = getType();
        for (CategoryEntity category : allCategories) {
            if (category.id.equals(id) && category.type.equals(currentType)) {
                setCategoryId(id);
                break;
            }
        }
    }

    //Người dùng bấm "Bỏ qua": chỉ ẩn thẻ gợi ý; vẫn giữ suggestedCategoryId để báo correction nếu sau đó họ chọn danh mục khác
    public void dismissCategorySuggestion() {
        categorySuggestionState.setValue(new UiState.Empty<>());
    }

    private void scheduleCategorize(String note) {
        if (pendingCategorizeTask != null) {
            pendingCategorizeTask.cancel(false);
        }
        aiRepository.cancelPendingCategorize();

        String trimmed = note == null ? "" : note.trim();
        if (trimmed.isEmpty()) {
            suggestedCategoryId = null;
            suggestedCategoryLowConfidence = false;
            categorySuggestionState.postValue(new UiState.Empty<>());
            return;
        }
        if (isOffline()) {
            hideSuggestionDueToOffline(); //AI-10: mất mạng -> không gọi AI, không lỗi, cho nhập tay
            return;
        }
        pendingCategorizeTask = categorizeDebounceExecutor.schedule(
                () -> requestCategorize(trimmed), CATEGORIZE_DEBOUNCE_MS, TimeUnit.MILLISECONDS);
    }

    private boolean isOffline() {
        return Boolean.FALSE.equals(aiRepository.observeConnectivity().getValue());
    }

    private void hideSuggestionDueToOffline() {
        if (pendingCategorizeTask != null) {
            pendingCategorizeTask.cancel(false);
        }
        aiRepository.cancelPendingCategorize();
        suggestedCategoryId = null;
        suggestedCategoryLowConfidence = false;
        categorySuggestionState.setValue(new UiState.Empty<>());
    }

    private void requestCategorize(String note) {
        lastCategorizedNote = note;
        suggestedCategoryId = null;
        suggestedCategoryLowConfidence = false;
        categorySuggestionState.postValue(new UiState.Loading<>());
        aiRepository.categorize(note, result -> {
            if (!note.equals(lastCategorizedNote)) {
                return; //Đã có note mới hơn được gõ trong lúc chờ phản hồi - bỏ kết quả cũ này
            }
            if (result instanceof Result.Success) {
                CategorySuggestion suggestion = ((Result.Success<CategorySuggestion>) result).data;
                boolean lowConfidence = suggestion.confidence < LOW_CONFIDENCE_THRESHOLD;
                suggestedCategoryId = suggestion.categoryId; //vẫn giữ id gốc để báo correction nếu user tự chọn khác, dù không auto-fill
                suggestedCategoryLowConfidence = lowConfidence;
                int confidencePercent = Math.round(suggestion.confidence * 100);
                String categoryName = suggestion.category != null ? suggestion.category.name : UNKNOWN_CATEGORY_NAME;
                categorySuggestionState.postValue(new UiState.Success<>(new CategorySuggestionUiModel(
                        formatSuggestionLabel(categoryName, confidencePercent, lowConfidence),
                        lowConfidence, categoryName, confidencePercent)));
            } else {
                categorySuggestionState.postValue(new UiState.Error<>("Không lấy được gợi ý, nhập tay"));
            }
        });
    }

    private String formatSuggestionLabel(String categoryName, int confidencePercent, boolean lowConfidence) {
        if (lowConfidence) {
            return "Gợi ý danh mục: độ tin cậy thấp · " + confidencePercent + "%"; //confidence<0.4 -> đổi hẳn nhãn, không hiện tên category đoán được
        }
        return categoryName + " · " + confidencePercent + "%";
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (pendingCategorizeTask != null) {
            pendingCategorizeTask.cancel(false);
        }
        aiRepository.cancelPendingCategorize();
        aiRepository.cancelPendingAnomalyCheck();
        categorizeDebounceExecutor.shutdownNow();
    }
    private UiState<Void> toUiState(Result<Void> result) {
        if (result instanceof Result.Success) {
            return new UiState.Success<>(null);
        }
        Result.Error<Void> error = (Result.Error<Void>) result;
        return new UiState.Error<>(error.message);
    }
}
