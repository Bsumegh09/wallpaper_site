package com.demopostgre.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demopostgre.demo.model.Category;

@Repository
public interface WallpapercategoryRepo extends JpaRepository<Category, Integer>{
	public Boolean existsByName(String name);

	public List<Category> findByIsActiveTrue();

}
