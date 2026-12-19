package com.longvuong.plix.presentation.common;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

//Đặt tiêu đề thanh trên cùng cho màn hiện tại. Activity.setTitle không có tác dụng vì NavigationUI đã gán tiêu đề trực tiếp
//cho ActionBar theo nhãn trong nav_graph.xml, nên các màn thêm/sửa phải đổi qua ActionBar (GD02)
public final class ActionBarTitle {
    private ActionBarTitle() {
    }

    public static void set(Fragment fragment, String title) {
        ActionBar actionBar = ((AppCompatActivity) fragment.requireActivity()).getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(title);
        }
    }
}
