package com.longvuong.plix.data.repository;

import static org.junit.Assert.assertEquals;

import com.longvuong.plix.data.local.entity.CategoryEntity;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class CategoryRepositoryImplOrderTest {
    @Test
    public void sortsVietnameseWithinEachTypeWithoutChangingRoomList() {
        CategoryEntity food = category("expense", "Ăn uống");
        CategoryEntity health = category("expense", "Sức khoẻ");
        CategoryEntity salary = category("income", "Lương");
        CategoryEntity travel = category("expense", "Di chuyển");
        List<CategoryEntity> input = Arrays.asList(salary, travel, health, food);
        assertEquals(Arrays.asList(food, travel, health, salary), CategoryRepositoryImpl.sortCategories(input));
        assertEquals(salary, input.get(0));
    }

    private CategoryEntity category(String type, String name) {
        CategoryEntity category = new CategoryEntity();
        category.type = type;
        category.name = name;
        return category;
    }
}
