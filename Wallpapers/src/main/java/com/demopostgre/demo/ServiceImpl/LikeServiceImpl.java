
package com.demopostgre.demo.ServiceImpl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.demopostgre.demo.model.Liked;
import com.demopostgre.demo.model.UserDtl;
import com.demopostgre.demo.model.Wallpaper;
import com.demopostgre.demo.repo.UserRepo;
import com.demopostgre.demo.repo.likedRepo;
import com.demopostgre.demo.repo.wallpaperRepo;
import com.demopostgre.demo.service.LikeService;
@Service
public class LikeServiceImpl implements LikeService{
	@Autowired
	private likedRepo LikeRepository;

	@Autowired
	private UserRepo userRepository;

	@Autowired
	private wallpaperRepo wallpaperRepository;

	@Override
	public Liked saveLiked(Integer wallpaperId, Integer userId) {
		UserDtl userDtls = userRepository.findById(userId).get();
		Wallpaper Wallpaper = wallpaperRepository.findById(wallpaperId).get();

		Liked cartStatus = LikeRepository.findByWallpaperIdAndUserId(wallpaperId, userId);

		Liked cart = null;

		if (ObjectUtils.isEmpty(cartStatus)) {
			cart = new Liked();
			cart.setWallpaper(Wallpaper);
			cart.setUser(userDtls);
			
		} else {
			cart = cartStatus;
			
		}
		Liked saveLikedWallpaper= LikeRepository.save(cart);

		return saveLikedWallpaper;
	}

	@Override
	public List<Liked> getLikesByUser(Integer userId) {
		// TODO Auto-generated method stub
		List<Liked> likes = LikeRepository.findByUserId(userId);

		List<Liked> updateCarts = new ArrayList<>();
		for (Liked c : likes) {
			updateCarts.add(c);
		}

		return updateCarts;
	}

	@Override
	public Integer getCountLike(Integer userId) {
		// TODO Auto-generated method stub
		Integer countByUserId = LikeRepository.countByUserId(userId);
		return countByUserId;
	}
	
}
