package com.longvuong.plix.core.di;

import com.longvuong.plix.core.auth.UserSessionCleaner;
import com.longvuong.plix.data.recurring.RecurringSuggestionPreferences;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoSet;

//Đăng ký RecurringSuggestionPreferences vào tập UserSessionCleaner để danh sách gợi ý đã bỏ qua bị xoá khi đăng xuất (NF-11, FIN-19);
//RecurringSuggestionPreferences không implements UserSessionCleaner nên nối bằng method reference theo hợp đồng C1
@Module
@InstallIn(SingletonComponent.class)
public class RecurringSuggestionModule {

    @Provides
    @IntoSet
    static UserSessionCleaner provideRecurringSuggestionCleaner(RecurringSuggestionPreferences prefs) {
        return prefs::clearForUser;
    }
}