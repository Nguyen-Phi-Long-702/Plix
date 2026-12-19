package com.longvuong.plix.presentation.budget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;

import com.google.android.material.progressindicator.LinearProgressIndicator;

/** Giữ đúng phần trăm cho TalkBack và vẽ tối thiểu một vạch ngang khi đã có chi tiêu. */
public final class BudgetProgressIndicator extends LinearProgressIndicator {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BudgetProgressIndicator(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (isIndeterminate() || getProgress() <= 0 || getMax() <= 0) return;

        int width = getWidth() - getPaddingLeft() - getPaddingRight();
        int thickness = getTrackThickness();
        int minimum = Math.min(width, 2 * thickness);
        if (width * getProgress() >= minimum * getMax()) return;

        float left = getLayoutDirection() == LAYOUT_DIRECTION_RTL
                ? getWidth() - getPaddingRight() - minimum : getPaddingLeft();
        float top = (getHeight() + getPaddingTop() - getPaddingBottom() - thickness) / 2f;
        float radius = thickness / 2f;
        fill.setColor(getIndicatorColor()[0]);
        canvas.drawRoundRect(left, top, left + minimum, top + thickness, radius, radius, fill);
    }
}
