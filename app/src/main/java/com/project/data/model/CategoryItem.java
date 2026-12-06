package com.project.data.model;


public class CategoryItem {

    public final Category category;
    public final boolean income;
    public CategoryItem(Category category, boolean income) {
        this.category = category;
        this.income = income;
    }
}