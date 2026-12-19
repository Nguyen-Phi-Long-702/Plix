package com.longvuong.plix.presentation.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.OnBackPressedDispatcherOwner;
import androidx.activity.ViewTreeOnBackPressedDispatcherOwner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.longvuong.plix.R;

//FAB mở rộng dùng chung: nút chính (+) mở menu "Nhập nhanh (AI)" / "Thêm giao dịch" / "Quét hoá đơn" kèm lớp phủ. Chỉ giữ trạng thái đóng/mở của giao diện; hành động bấm do Fragment gắn listener
public class ExpandableFabView extends FrameLayout {
    private final OnBackPressedCallback closeMenu = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            collapse();
        }
    };
    private View topShade;
    private View bottomShade;

    private final View scrim;
    private final View menu;
    private final View cardQuickAdd;
    private final View cardAddTransaction;
    private final View cardScanReceipt;
    private final FloatingActionButton fabMain;
    private boolean expanded = false;

    public ExpandableFabView(@NonNull Context context) {
        this(context, null);
    }

    public ExpandableFabView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ExpandableFabView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        LayoutInflater.from(context).inflate(R.layout.view_expandable_fab, this, true);

        scrim = findViewById(R.id.viewFabScrim);
        menu = findViewById(R.id.layoutFabMenu);
        cardQuickAdd = findViewById(R.id.cardFabQuickAdd);
        cardAddTransaction = findViewById(R.id.cardFabAddTransaction);
        cardScanReceipt = findViewById(R.id.cardFabScanReceipt);
        fabMain = findViewById(R.id.fabMain);

        //Thiết kế: FAB bo góc vuông-tròn thay vì tròn hẳn; lấy cỡ bo từ token radius_large
        fabMain.setShapeAppearanceModel(fabMain.getShapeAppearanceModel().toBuilder()
                .setAllCornerSizes(getResources().getDimension(R.dimen.radius_large))
                .build());

        fabMain.setOnClickListener(v -> setExpanded(!expanded));
        scrim.setOnClickListener(v -> setExpanded(false));
    }

    //Ẩn/hiện mục "Nhập nhanh (AI)" (Home dùng giá trị quickAddVisible của ViewModel)
    public void setQuickAddVisible(boolean visible) {
        cardQuickAdd.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public void setOnQuickAddClickListener(@Nullable View.OnClickListener listener) {
        cardQuickAdd.setOnClickListener(v -> onItemClicked(v, listener));
    }

    public void setOnAddTransactionClickListener(@Nullable View.OnClickListener listener) {
        cardAddTransaction.setOnClickListener(v -> onItemClicked(v, listener));
    }

    //Mục "Quét hoá đơn" luôn hiện kể cả khi offline (đọc chữ chạy trên máy) nên không có hàm ẩn/hiện riêng
    public void setOnScanReceiptClickListener(@Nullable View.OnClickListener listener) {
        cardScanReceipt.setOnClickListener(v -> onItemClicked(v, listener));
    }

    public void collapse() {
        setExpanded(false);
    }

    public boolean isExpanded() {
        return expanded;
    }

    private void onItemClicked(View view, @Nullable View.OnClickListener listener) {
        collapse();
        if (listener != null) {
            listener.onClick(view);
        }
    }

    private void setExpanded(boolean expand) {
        if (expanded == expand) {
            return;
        }
        expanded = expand;
        scrim.setVisibility(expand ? View.VISIBLE : View.GONE);
        menu.setVisibility(expand ? View.VISIBLE : View.GONE);
        fabMain.setImageResource(expand ? R.drawable.ic_close : R.drawable.ic_plus);
        fabMain.setContentDescription(getContext().getString(expand ? R.string.close_menu : R.string.add));
        if (expand) {
            OnBackPressedDispatcherOwner owner = ViewTreeOnBackPressedDispatcherOwner.get(this);
            if (owner != null) {
                owner.getOnBackPressedDispatcher().addCallback(closeMenu);
            }
            // Phần scrim trong Fragment không bao phủ ActionBar và thanh điều hướng.
            if (getRootView() instanceof FrameLayout) {
                FrameLayout root = (FrameLayout) getRootView();
                int[] position = new int[2];
                getLocationInWindow(position);
                topShade = shade(root, Gravity.TOP, position[1]);
                bottomShade = shade(root, Gravity.BOTTOM, root.getHeight() - position[1] - getHeight());
            }
        } else {
            closeMenu.remove();
            removeShade(topShade);
            removeShade(bottomShade);
            topShade = bottomShade = null;
        }
    }

    private View shade(FrameLayout root, int gravity, int height) {
        if (height <= 0) {
            return null;
        }
        View shade = new View(getContext());
        shade.setBackgroundResource(R.color.black);
        shade.setAlpha(scrim.getAlpha());
        shade.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        shade.setOnClickListener(v -> collapse());
        root.addView(shade, new LayoutParams(LayoutParams.MATCH_PARENT, height, gravity));
        return shade;
    }

    private void removeShade(View shade) {
        if (shade != null && shade.getParent() instanceof FrameLayout) {
            ((FrameLayout) shade.getParent()).removeView(shade);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        collapse();
        super.onDetachedFromWindow();
    }
}
