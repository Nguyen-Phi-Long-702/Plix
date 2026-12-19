package com.longvuong.plix.data.ocr;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.longvuong.plix.core.error.ErrorMapper;
import com.longvuong.plix.core.error.RepositoryCallback;
import com.longvuong.plix.core.error.Result;
import com.longvuong.plix.core.executor.AppExecutors;
import com.longvuong.plix.domain.usecase.ocr.ReceiptTextParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

//Đọc chữ trên hoá đơn bằng ML Kit Text Recognition, chạy trên thiết bị; không ghi log nội dung (SEC-10)
@Singleton
public class MlKitReceiptOcrEngine implements ReceiptOcrEngine {

    private final Context context;
    private final ErrorMapper errorMapper;
    private final AppExecutors executors;
    private final TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

    @Inject
    public MlKitReceiptOcrEngine(@ApplicationContext Context context, ErrorMapper errorMapper,
                                 AppExecutors executors) {
        this.executors = executors;
        this.context = context;
        this.errorMapper = errorMapper;
    }

    @Override
    public void recognize(String imageUriString, RepositoryCallback<List<String>> callback) {
        InputImage image;
        Uri uri = Uri.parse(imageUriString);
        try {
            image = InputImage.fromFilePath(context, uri);
        } catch (Exception e) {
            Result<List<String>> error = errorMapper.mapThrowable(e);
            callback.onResult(error);
            return;
        }
        recognizer.process(image)
                .addOnSuccessListener(executors.diskIO(), text -> {
                    List<Text.Line> lines = toLinesTopToBottom(text);
                    List<String> original = lineTexts(lines);
                    int index = ReceiptTextParser.damagedTotalLine(original);
                    Rect box = index < 0 ? null : lines.get(index).getBoundingBox();
                    if (box == null || Build.VERSION.SDK_INT < 28) {
                        callback.onResult(new Result.Success<>(original));
                        return;
                    }
                    readTotalRegion(uri, (float) box.centerY() / image.getHeight(), original, callback);
                })
                .addOnFailureListener(e -> {
                    Result<List<String>> error = errorMapper.mapThrowable(e);
                    callback.onResult(error);
                });
    }

    // Chỉ đọc lại một lần khi dòng tổng thiếu chữ số. Không ghi ảnh cắt ra đĩa.
    @androidx.annotation.RequiresApi(28)
    private void readTotalRegion(Uri uri, float centerY, List<String> original,
                                 RepositoryCallback<List<String>> callback) {
        try {
            Bitmap region = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.getContentResolver(), uri),
                    (decoder, info, source) -> {
                        int width = info.getSize().getWidth();
                        int height = info.getSize().getHeight();
                        float scale = Math.min(1f, 2400f / Math.max(width, height));
                        int w = Math.max(1, Math.round(width * scale));
                        int h = Math.max(2, Math.round(height * scale));
                        int top = Math.round(Math.min(0.5f, Math.max(0f, centerY - 0.16f)) * h);
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                        decoder.setTargetSize(w, h);
                        decoder.setCrop(new Rect(0, top, w, top + h / 2));
                    });
            recognizer.process(InputImage.fromBitmap(region, 0))
                    .addOnCompleteListener(executors.diskIO(), task -> {
                        if (task.isSuccessful()) {
                            // Dòng trống ngăn nhãn cuối lượt đầu ghép với số đầu lượt sau.
                            original.add("");
                            original.addAll(lineTexts(toLinesTopToBottom(task.getResult())));
                        }
                        callback.onResult(new Result.Success<>(original));
                    });
        } catch (IOException | RuntimeException ignored) {
            // Giữ dấu khuyết để bộ phân tích yêu cầu nhập tay nếu không mở lại được ảnh.
            callback.onResult(new Result.Success<>(original));
        }
    }

    //Gom mọi dòng của mọi khối rồi sắp theo toạ độ trên xuống (sắp xếp ổn định: dòng cùng toạ độ giữ thứ tự ML Kit trả về)
    private List<Text.Line> toLinesTopToBottom(Text text) {
        List<Text.Line> lines = new ArrayList<>();
        for (Text.TextBlock block : text.getTextBlocks()) {
            lines.addAll(block.getLines());
        }
        lines.sort(Comparator.comparingInt(MlKitReceiptOcrEngine::topOf));
        return lines;
    }

    private List<String> lineTexts(List<Text.Line> lines) {
        List<String> result = new ArrayList<>();
        for (Text.Line line : lines) {
            result.add(line.getText());
        }
        return result;
    }

    private static int topOf(Text.Line line) {
        Rect box = line.getBoundingBox();
        return box != null ? box.top : Integer.MAX_VALUE; //không có khung thì xếp cuối
    }
}