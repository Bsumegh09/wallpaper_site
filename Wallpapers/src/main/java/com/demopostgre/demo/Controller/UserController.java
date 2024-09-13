package com.demopostgre.demo.Controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.demopostgre.demo.model.Category;
import com.demopostgre.demo.model.Liked;
import com.demopostgre.demo.model.UserDtl;
import com.demopostgre.demo.model.Wallpaper;
import com.demopostgre.demo.service.LikeService;
import com.demopostgre.demo.service.UserService;
import com.demopostgre.demo.service.WallpaperCategoryService;
import com.demopostgre.demo.service.wallpaperService;

import jakarta.servlet.http.HttpSession;

@Controller                                                                                                          
@RequestMapping("/user")
public class UserController {
	@Autowired
	private UserService userService;
	@Autowired
	private WallpaperCategoryService categoryService;
    @Autowired
    private wallpaperService WService;
    
	@Autowired
	private LikeService likeService;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@GetMapping("/")
	public String home() {
		return "Home";
	}
	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtl userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countLike = likeService.getCountLike(userDtls.getId());
			m.addAttribute("countLike", countLike);
		}

		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
		m.addAttribute("categorys", allActiveCategory);
	}

	@GetMapping("/addcart")
	public String addToCart(@RequestParam Integer pid, @RequestParam Integer uid, HttpSession session) {
        Liked saveLike=likeService.saveLiked(pid, uid);
		if (ObjectUtils.isEmpty(saveLike)) {
			session.setAttribute("errormsg", "ERROR");
		} else {
			session.setAttribute("successmsg", "Wallpaper added to Favorite");
		}
		return "Home";
	}
	@GetMapping("/share/{id}")
	public String shareWallpaper(@PathVariable("id") Integer id, Model model) {
	    Wallpaper wallpaper = WService.getWallpaperById(id);
	    model.addAttribute("wallpaper", wallpaper);
	    return "wallpaper-detail";  // The name of your Thymeleaf template for displaying a single wallpaper
	}

	@GetMapping("/cart")
	public String loadCartPage(Principal p, Model m) {

		UserDtl user = getLoggedInUserDetails(p);
		List<Liked> carts = likeService.getLikesByUser(user.getId());
		m.addAttribute("carts", carts);
		
		return "/user/cart";
	}

	

	private UserDtl getLoggedInUserDetails(Principal p) {
		String email = p.getName();
		UserDtl userDtls = userService.getUserByEmail(email);
		return userDtls;
	}

	@GetMapping("/orders")
	public String orderPage(Principal p, Model m) {
		UserDtl user = getLoggedInUserDetails(p);
		List<Liked> carts = likeService.getLikesByUser(user.getId());
		m.addAttribute("carts", carts);
		return "/user/order";
	}

	

	@GetMapping("/success")
	public String loadSuccess() {
		return "/user/success";
	}

	



	@GetMapping("/profile")
	public String profile() {
		return "/user/profile";
	}

	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute UserDtl user, @RequestParam MultipartFile img, HttpSession session) {
		UserDtl updateUserProfile = userService.updateUserProfile(user, img);
		if (ObjectUtils.isEmpty(updateUserProfile)) {
			session.setAttribute("errorMsg", "Profile not updated");
		} else {
			session.setAttribute("succMsg", "Profile Updated");
		}
		return "redirect:/user/profile";
	}

	@PostMapping("/change-password")
	public String changePassword(@RequestParam String newPassword, @RequestParam String currentPassword, Principal p,
			HttpSession session) {
		UserDtl loggedInUserDetails = getLoggedInUserDetails(p);

		boolean matches = passwordEncoder.matches(currentPassword, loggedInUserDetails.getPassword());

		if (matches) {
			String encodePassword = passwordEncoder.encode(newPassword);
			loggedInUserDetails.setPassword(encodePassword);
			UserDtl updateUser = userService.updateUser(loggedInUserDetails);
			if (ObjectUtils.isEmpty(updateUser)) {
				session.setAttribute("errorMsg", "Password not updated !! Error in server");
			} else {
				session.setAttribute("succMsg", "Password Updated sucessfully");
			}
		} else {
			session.setAttribute("errorMsg", "Current Password incorrect");
		}

		return "redirect:/user/profile";
	}
}
