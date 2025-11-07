package com.demopostgre.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demopostgre.demo.model.Wallpaper;
@Repository
public interface wallpaperRepo extends JpaRepository<Wallpaper,Integer> {
	List<Wallpaper> findByIsActiveTrue();
	List<Wallpaper> findByCategory(String category);
	List<Wallpaper> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2);
    List<Wallpaper> findByTitleContainingIgnoreCaseOrTagsContainingIgnoreCase(String title, String tags);
  
	List<Wallpaper>findByTitle(String title);
	List<Wallpaper>findById(int id);
	
}
