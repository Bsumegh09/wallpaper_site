package com.demopostgre.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demopostgre.demo.model.Liked;



@Repository
public interface likedRepo extends JpaRepository<Liked, Integer> {

	public Liked findByWallpaperIdAndUserId(Integer WallpaperId, Integer userId);


	public Integer countByUserId(Integer userId);

	public List<Liked> findByUserId(Integer userId);

}