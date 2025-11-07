package com.demopostgre.demo.ServiceImpl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.demopostgre.demo.model.Wallpaper;
import com.demopostgre.demo.repo.wallpaperRepo;
import com.demopostgre.demo.service.wallpaperService;
@Service
public class wallpaperServiceimpl implements wallpaperService {
	 @Autowired 
	private wallpaperRepo repo;
	@Override
	public List<Wallpaper> findByResolution(String resoltion) {
		// TODO Auto-generated method stub
		return null;
	}
    @Override 
    public Optional<Wallpaper> getWallpaperById1(Integer id) {
        return repo.findById(id) ; // Assuming wallpaperRepo extends JpaRepository
    }

	@Override
	public List<Wallpaper> findAll() {
		// TODO Auto-generated method stub
		return repo.findAll();
	}

	@Override
	public Wallpaper saveWallpaper(Wallpaper Wallpaper) {
		// TODO Auto-generated method stub
		return repo.save(Wallpaper);
	}

	@Override
	public List<Wallpaper> getAllWallpaper() {
		// TODO Auto-generated method stub
		return repo.findAll();
	}

	@Override
	public Boolean deleteWallpaper(Integer id) {
		// TODO Auto-generated method stub
		Wallpaper Wallpaper =repo.findById(id).orElse(null);
		if(!ObjectUtils.isEmpty(Wallpaper)) {
			repo.delete(Wallpaper);
			return true;
		}
		return false;
	}

	@Override
	public Wallpaper getWallpaperById(Integer id) {
		// TODO Auto-generated method stub
		Wallpaper Wallpaper = repo.findById(id).orElse(null);
		return Wallpaper;
	
	}

	@Override
	public Wallpaper updateWallpaper(Wallpaper wallpaper, MultipartFile image) {
		// TODO Auto-generated method stub
		Wallpaper dbWallpaper=getWallpaperById(wallpaper.getId());
		String imageName = image.isEmpty() ? dbWallpaper.getImgfile() : image.getOriginalFilename();
		dbWallpaper.setTitle(wallpaper.getTitle());
		dbWallpaper.setDescription(wallpaper.getDescription());
		dbWallpaper.setTags(wallpaper.getTags());;
		dbWallpaper.setImgfile(imageName);
		dbWallpaper.setIsActive(wallpaper.getIsActive());
		Wallpaper updateWallpaper=repo.save(dbWallpaper);
		if (!ObjectUtils.isEmpty(updateWallpaper)) {

			if (!image.isEmpty()) {

				try {
					File saveFile = new ClassPathResource("static/images").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "wallpaper_img" + File.separator
							+ image.getOriginalFilename());
					Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return wallpaper;
		}
		return null;
	}

	@Override
	public List<Wallpaper> getAllActiveWallpapers(String category) {
		// TODO Auto-generated method stub
		List<Wallpaper> Wallpapers = null;
		if (ObjectUtils.isEmpty(category)) {
			Wallpapers = repo.findByIsActiveTrue();
		}else {
			Wallpapers=repo.findByCategory(category);
			
		}

		return Wallpapers;
	}

	@Override
	public List<Wallpaper> searchWallpaper(String title, String category) {
	    if (!title.isEmpty() && !category.isEmpty()) {
	        return repo.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(title, category);
	    } else if (!title.isEmpty()) {
	        return repo.findByTitle(title);
	    } else if (!category.isEmpty()) {
	        return repo.findByCategory(category);
	    } else {
	        return repo.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(title, category);
	    }
	}

	@Override
	public List<Wallpaper> searchWallpaper(String keyword) {
		// TODO Auto-generated method stub
		        return repo.findByTitleContainingIgnoreCaseOrTagsContainingIgnoreCase(keyword, keyword);

	}


}
