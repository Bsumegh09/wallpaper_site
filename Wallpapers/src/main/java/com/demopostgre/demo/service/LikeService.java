package com.demopostgre.demo.service;

import java.util.List;

import com.demopostgre.demo.model.Liked;

public interface LikeService {
	public Liked saveLiked(Integer wallpaperId, Integer userId);

	public List<Liked> getLikesByUser(Integer userId);
	
	public Integer getCountLike(Integer userId);

	
}
