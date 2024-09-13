package com.demopostgre.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.demopostgre.demo.model.Category;



public interface WallpaperCategoryService {
	public Category saveCategory(Category category);

    public Boolean existCategory(String name);

    public List<Category> getAllCategory();
	public Boolean deleteCategory(int id);
//
   public Category getCategoryById(int id);
//
	public List<Category> getAllActiveCategory();
}
