package com.demopostgre.demo.ServiceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.demopostgre.demo.model.Category;
import com.demopostgre.demo.repo.WallpapercategoryRepo;
import com.demopostgre.demo.service.WallpaperCategoryService;
@Service
public class WallpaperCategoryimpl implements WallpaperCategoryService{
	  @Autowired
	    private  WallpapercategoryRepo repo;
	@Override
	public Category saveCategory(Category category) {
		
		 return repo.save(category);
	}

	@Override
	public Boolean existCategory(String name) {
		// TODO Auto-generated method stub
		 return repo.existsByName(name);
	}

	@Override
	public List<Category> getAllCategory() {
		// TODO Auto-generated method stub
		return repo.findAll();
	}

	@Override
	public Boolean deleteCategory(int id) {
		// TODO Auto-generated method stub
		Category category=repo.findById(id).orElse(null);
		if(!ObjectUtils.isEmpty(category))
		{   repo.delete(category);
			return true;
		}
		return false;
	}

	@Override
	public Category getCategoryById(int id) {
		// TODO Auto-generated method stub
		Category category=repo.findById(id).orElse(null);
		
		return category;
	}

	@Override
	public List<Category> getAllActiveCategory() {
		// TODO Auto-generated method stub
		List<Category> categories = repo.findByIsActiveTrue();
		
		return categories;
	}
	}
