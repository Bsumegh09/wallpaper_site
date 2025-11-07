package com.demopostgre.demo.Controller;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.demopostgre.demo.model.Category;
import com.demopostgre.demo.model.UserDtl;
import com.demopostgre.demo.model.Wallpaper;
import com.demopostgre.demo.service.UserService;
import com.demopostgre.demo.service.WallpaperCategoryService;
import com.demopostgre.demo.service.wallpaperService;
import com.demopostgre.demo.util.Commonutil;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {
	
	    @Autowired
	    private wallpaperService wService;
        @Autowired
        private UserService uservice;
        @Autowired 
        private WallpaperCategoryService cservice;
        @Autowired
        private Commonutil commountil;
        @Autowired
    	private PasswordEncoder passwordEncoder;
	    @GetMapping("/")
	    public String home(Model m, @RequestParam(required = false) String resolution) {
	        List<Wallpaper> wallpapers;
	        if (resolution != null) {
	            wallpapers = wService.findByResolution(resolution);
	        } else {
	            wallpapers = wService.findAll();
	        }
	        m.addAttribute("wallpapers", wallpapers);
	        return "Home";
	    }
	    @ModelAttribute
		public void getUserDetails(Principal p, Model m) {
			if (p != null) {
				String email = p.getName();
				UserDtl userDtls = uservice.getUserByEmail(email);
				m.addAttribute("user", userDtls);
//				Integer countCart = cartService.getCountCart(userDtls.getId());
//				m.addAttribute("countCart", countCart);
			}
			

			List<Category> allActiveCategory = cservice.getAllActiveCategory();
			m.addAttribute("categories", allActiveCategory);
		}
	    @GetMapping("/signin")
	    public String login()
	    {
	    	return"login";
	    }
	    @GetMapping("/register")
	    public String register()
	    {
	    	return "register";
	    }
	    @GetMapping("/wallpaper")
	    public String product(Model m,@RequestParam(value = "category", defaultValue = "") String category)
	    {   List<Category>categories=cservice.getAllActiveCategory();
	      List<Wallpaper>wallpapers= wService.getAllActiveWallpapers(category);
	      m.addAttribute("categories", categories);
			m.addAttribute("wallpapers", wallpapers);
			m.addAttribute("paramValue", category);
	    	return"wallpaper";
//			return "register";
	    }
	    @GetMapping("/view")
	    public String view()
	    {
	    	return "view";
	    }
	    @GetMapping("/product/{id}")
		public String product(@PathVariable int id, Model m) {
			Wallpaper productById = wService.getWallpaperById(id);
			m.addAttribute("product", productById);
			return "view";
		}
	    @PostMapping("/saveUser")
	    public String saveUser(@ModelAttribute UserDtl user, @RequestParam("img") MultipartFile file, HttpSession session)
	            throws IOException {

	        String imageName = file.isEmpty() ? "default.jpg" : UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
	        user.setProfileImage(imageName);
	        UserDtl saveUser = uservice.saveUser(user);

	        if (!ObjectUtils.isEmpty(saveUser)) {
	            if (!file.isEmpty()) {
	                File saveFile = new File("/home/ubuntu/project/static/images");
	                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator + imageName);
	                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
	            }
	            session.setAttribute("successmsg", "Registered successfully");
	            return "redirect:/signin"; // Redirect to the login page
	        } else {
	            session.setAttribute("errormsg", "Something went wrong on the server");
	            return "redirect:/register"; // Redirect back to the registration page
	        }
	    }

	    // Other CRUD methods can be implemented similarly
	    @GetMapping("/searchwallpaper")
	    public String searchWallpapers(@RequestParam("title") String keyword, Model model) {
	        List<Wallpaper> wallpapers = wService.searchWallpaper(keyword);
	        model.addAttribute("wallpapers", wallpapers);
	        return "search"; // Your Thymeleaf view
	    }
	    @GetMapping("/forgot-password")
	    public String showforgot()
	    {
	    	return "forgot_password.html";
	    }
	    

		@PostMapping("/forgot-password")
		public String processForgotPassword(@RequestParam String email, HttpSession session, HttpServletRequest request)
				throws UnsupportedEncodingException, MessagingException {

			UserDtl userByEmail = uservice.getUserByEmail(email);

			if (ObjectUtils.isEmpty(userByEmail)) {
				session.setAttribute("errormsg", "Invalid Email");
			} else {

				String resetToken = UUID.randomUUID().toString();
				uservice.updateUserResetToken(email, resetToken);

				// Generate URL :
				// http://localhost:8080/reset-password?token=sfgdbgfswegfbdgfewgvsrg

				String url = commountil.generateUrl(request) + "/reset-password?token=" + resetToken;

				Boolean sendMail =commountil.sendMail(url, email);

				if (sendMail) {
					session.setAttribute("successmsg", "Please check your email..Password Reset link sent");
				} else {
					session.setAttribute("errormsg", "Somethong wrong on server ! Email not send");
				}
			}

			return "redirect:/forgot-password";
		}
	    @GetMapping("/reset-password")
		public String showResetPassword(@RequestParam String token, HttpSession session, Model m) {

			UserDtl userByToken = uservice.getUserByToken(token);

			if (userByToken == null) {
				m.addAttribute("msg", "Your link is invalid or expired !!");
				return "message";
			}
			m.addAttribute("token", token);
			return "reset_password.html";
		}
		@PostMapping("/reset-password")
		public String resetPassword(@RequestParam String token, @RequestParam String password, HttpSession session,
				Model m) {

			UserDtl userByToken = uservice.getUserByToken(token);
			if (userByToken == null) {
				m.addAttribute("errormsg", "Your link is invalid or expired !!");
				return "message";
			} else {
				userByToken.setPassword(passwordEncoder.encode(password));
				userByToken.setResetToken(null);
				uservice.updateUser(userByToken);
				// session.setAttribute("succMsg", "Password change successfully");
				m.addAttribute("msg", "Password change Successfully");

				return "message";
			}

		}
		@GetMapping("/share/{id}")
	    public String generateShareableLink(@PathVariable("id") int id, Model model) {
	        Optional<Wallpaper> wallpaper = wService.getWallpaperById1(id);
	        
	        if (wallpaper.isPresent()) {
	            model.addAttribute("wallpaper", wallpaper.get());
	            return "share";  // A view where you display the wallpaper details
	        } else {
	            return "error/404";  // Handle not found cases
	        }
	    }


}
	
	

