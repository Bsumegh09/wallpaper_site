package com.demopostgre.demo.Controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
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
import com.demopostgre.demo.model.UserDtl;
import com.demopostgre.demo.model.Wallpaper;
import com.demopostgre.demo.service.UserService;
import com.demopostgre.demo.service.WallpaperCategoryService;
import com.demopostgre.demo.service.wallpaperService;
import com.demopostgre.demo.util.Commonutil;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {
	@Autowired 
	private wallpaperService wService;
	@Autowired  //we have to remove it 
	private WallpaperCategoryService Cservice;
	@Autowired
	private UserService userService;
	 @Autowired
     private Commonutil commonUtil;
     @Autowired
 	private PasswordEncoder passwordEncoder;
	@GetMapping("/")
	public String index()
	{
		return "admin/index";        
	}
	@GetMapping("/addWallpaper")
    public String addWallpaper(Model m)
   {     List<Category>categories=Cservice.getAllCategory();
         m.addAttribute("categories",categories);
         return "admin/add_wallpaper";
    }
	 @GetMapping("/Addcategory")
     public String category(Model m)
        {   m.addAttribute("categories",Cservice.getAllCategory());
           return "admin/add_category";
        }
	    @PostMapping("/saveCategory")
        public String saveCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file, HttpSession session) throws IOException {
            // Checking for file empty or not
            String imagefile = (file != null && !file.isEmpty()) ? file.getOriginalFilename() : "default.jpg";
            category.setImgFile(imagefile);

            // Saving response
            Boolean categoryExists = Cservice.existCategory(category.getName());
            if (categoryExists) {
                session.setAttribute("errormsg", "This Category  Already Exists");
            } else {
                Category savedCategory = Cservice.saveCategory(category);
                if (ObjectUtils.isEmpty(savedCategory)) {
                    session.setAttribute("errormsg", "INTERNAL  ERROR !!!");
                } else {
             	   //Store image at Ubuntu projcet directory -> static / images beacause we upload the project on ec2 Ubuntu image 
             	   File savefile=new ClassPathResource("/home/ubuntu/project/static/images").getFile();
             	  Path path= Paths.get(savefile.getAbsolutePath()+File.separator+"category_img"+File.separator+file.getOriginalFilename());
             	   System.out.print(path);
             	   Files.copy(file.getInputStream(), path,StandardCopyOption.REPLACE_EXISTING);
                    session.setAttribute("successmsg", "Saved SUCCESSFULLY");
                }
            }
            return "redirect:/admin/Addcategory";
        }
	    @GetMapping("/deleteCategory/{id}")
        public String deleteCategory(@PathVariable int id ,HttpSession session)
        {
     	   Boolean b=Cservice.deleteCategory(id);
     	   if(b)
     	   {
     		   session.setAttribute("successmsg", "Deleted Category SuccessFully");
     	   }
     	   else {
     		   session.setAttribute("errormsg","SOMETHING WENT WRONG");
     	   }
     	   return "redirect:/admin/Addcategory";
        }
        @GetMapping("/editcategory/{id}")
        public String editcategoty(@PathVariable int id ,Model m )
        {   m.addAttribute("category",Cservice.getCategoryById(id));
     	   return "admin/edit_category";
        }
        
        @PostMapping("/updateCategory")
    	public String updateCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
    			HttpSession session) throws IOException {

    		Category oldCategory = Cservice.getCategoryById(category.getId());
    		String imageName = file.isEmpty() ? oldCategory.getImgFile() : file.getOriginalFilename();

    		if (!ObjectUtils.isEmpty(category)) {

    		  
    		    oldCategory.setName(category.getName());
    			oldCategory.setIsActive(category.getIsActive());
    			oldCategory.setImgFile(imageName);
    		}

    		Category updateCategory = Cservice.saveCategory(oldCategory);

    		if (!ObjectUtils.isEmpty(updateCategory)) {

    			if (!file.isEmpty()) {
    				File saveFile = new ClassPathResource("/home/ubuntu/project/static/images").getFile();

    				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img" + File.separator
    						+ file.getOriginalFilename());

    				// System.out.println(path);
    				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
    			}

    			session.setAttribute("successmsg", "Category update success");
    		} else {
    			
    			session.setAttribute("errormsg", "something wrong on server");
    		}

    		return "redirect:/admin/editcategory/" + category.getId();
    	}
        // Saving the wallpapers 
         @PostMapping("/saveWallpaper")
        public String saveWallpaper(@ModelAttribute Wallpaper product,@RequestParam("file") MultipartFile image,HttpSession session) throws IOException
        {    
          String imageName = image.isEmpty() ? "default.jpg" : image.getOriginalFilename();
         // product.setCategory(product.getCategory());
  		product.setImgfile(imageName);
  		
   
  		Wallpaper saveProduct = wService.saveWallpaper(product);

  		if (!ObjectUtils.isEmpty(saveProduct)) {

  			File saveFile = new ClassPathResource("/home/ubuntu/project/static/images").getFile();

  			Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "wallpaper_img" + File.separator
  					+ image.getOriginalFilename());

  			// System.out.println(path);
  			Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

  			session.setAttribute("successmsg", "Product Saved Successfully");
  		} else {
  			session.setAttribute("errormsg", "something wrong on server");
  		}
      	  return "redirect:/admin/addWallpaper";
        }
	 @GetMapping("/Wallpapers")
     public String viewproduct(Model m)
     {     m.addAttribute("wallpapers", wService.getAllWallpaper());
     	return "admin/wallpapers";
     }
	 @GetMapping("/deleteWallpaper/{id}")
 	public String deleteWallpaper(@PathVariable int id, HttpSession session) {
 		Boolean deleteWallpaper = wService.deleteWallpaper(id);
 		if (deleteWallpaper) {
 			session.setAttribute("successmsg", "WALLPAPER REMOVED");
 		} else {
 			session.setAttribute("errormsg", "ERROR HAPPENED");
 		}
 		return "redirect:/admin/Wallpapers";
 	}
	    @PostMapping("/updateWallpaper")
	 	public String updateWallpaper(@ModelAttribute Wallpaper wallpaper, @RequestParam("file") MultipartFile image,
	 			HttpSession session, Model m) {
	 			Wallpaper updateWallpaper = wService.updateWallpaper(wallpaper, image);
	 			
	 			
	 		  {if (!ObjectUtils.isEmpty(updateWallpaper)) {
	 				session.setAttribute("successmsg", "Wallpaper Updates Successfully");
	 			} else {
	 				session.setAttribute("errormsg", "something wrong on server");
	 			}
	 			}
	 		
	 		return "redirect:/admin/editWallpaper/" + wallpaper.getId();
	 	}
	 
	 @GetMapping("/editWallpaper/{id}")
 	public String editWallpaper(@PathVariable int id, Model m) {
 		m.addAttribute("wallpapers", wService.getWallpaperById(id));
 		m.addAttribute("categories",Cservice.getAllCategory());
 		return "admin/edit_wallpaper";
 	}
	 @GetMapping("/add-admin")
 	public String loadAdminAdd() {
 		return "/admin/add_admin";
 	}

 	@PostMapping("/save-admin")
 	public String saveAdmin(@ModelAttribute UserDtl user, @RequestParam("img") MultipartFile file, HttpSession session)
 			throws IOException {

 		String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
 		user.setProfileImage(imageName);
 		UserDtl saveUser = userService.saveAdmin(user);
 		

 		if (!ObjectUtils.isEmpty(saveUser)) {
 			if (!file.isEmpty()) {
 				File saveFile = new ClassPathResource("/home/ubuntu/project/static/images").getFile();

 				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
 						+ file.getOriginalFilename());


 				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
 			}
 			session.setAttribute("succMsg", "Register successfully");
 		} else {
 			session.setAttribute("errorMsg", "something wrong on server");
 		}

 		return "redirect:/admin/add-admin";
 	}

 	@GetMapping("/profile")
 	public String profile() {
 		return "/admin/profile";
 	}
 	 @ModelAttribute
		public void getUserDetails(Principal p, Model m) {
			if (p != null) {
				String email = p.getName();
				UserDtl userDtls = userService.getUserByEmail(email);
				m.addAttribute("user", userDtls);
//				Integer countCart = cartService.getCountCart(userDtls.getId());
//				m.addAttribute("countCart", countCart);
			}
 	 }


 	@PostMapping("/update-profile")
 	public String updateProfile(@ModelAttribute UserDtl user, @RequestParam MultipartFile img, HttpSession session) {
 		UserDtl updateUserProfile = userService.updateUserProfile(user, img);
 		if (ObjectUtils.isEmpty(updateUserProfile)) {
 			session.setAttribute("errorMsg", "Profile not updated");
 		} else {
 			session.setAttribute("succMsg", "Profile Updated");
 		}
 		return "redirect:/admin/profile";
 	}

 	@PostMapping("/change-password")
 	public String changePassword(@RequestParam String newPassword, @RequestParam String currentPassword, Principal p,
 			HttpSession session) {
 		UserDtl loggedInUserDetails = commonUtil.getLoggedInUserDetails(p);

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

 		return "redirect:/admin/profile";
 	}

 	@GetMapping("/users")
 	public String getAllUsers(Model m, @RequestParam Integer type) {
 		List<UserDtl> users = null;
 		if (type == 1) {
 			users = userService.getUsers("ROLE_USER");
 		} else {
 			users = userService.getUsers("ROLE_ADMIN");
 		}
 		m.addAttribute("userType",type);
 		m.addAttribute("users", users);
 		return "/admin/users";
 	}
}
