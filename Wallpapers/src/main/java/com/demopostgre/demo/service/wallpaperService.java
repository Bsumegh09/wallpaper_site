package com.demopostgre.demo.service;
import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.demopostgre.demo.model.Wallpaper;
public interface wallpaperService {
   public List<Wallpaper> findByResolution(String resoltion);
   public List<Wallpaper>findAll();
   public Wallpaper saveWallpaper(Wallpaper product);
	public List<Wallpaper> getAllWallpaper();
//
	public Boolean deleteWallpaper(Integer id);
//
public Wallpaper getWallpaperById(Integer id);

public Wallpaper updateWallpaper(Wallpaper Wallpaper, MultipartFile file);
//
	public List<Wallpaper> getAllActiveWallpapers(String category);
	public List<Wallpaper> searchWallpaper(String title,String category);
	public List<Wallpaper> searchWallpaper(String keyword);
	public Optional<Wallpaper> getWallpaperById1(Integer id);

   }
