package com.demopostgre.demo.ServiceImpl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.demopostgre.demo.model.UserDtl;
import com.demopostgre.demo.repo.UserRepo;
import com.demopostgre.demo.service.UserService;
@Service
public class UserServiceImpl implements UserService {
	@Autowired 
    private UserRepo repo;

    @Autowired
    private PasswordEncoder passwordEncode;

    @Override
    public UserDtl saveUser(UserDtl user) {
        user.setRole("ROLE_USER");
        String encodedPassword = passwordEncode.encode(user.getPassword());
        user.setPassword(encodedPassword);
        UserDtl savedUser = repo.save(user);
        return savedUser;
    }

	@Override
	public UserDtl getUserByEmail(String email) {
		// TODO Auto-generated method stub
		return repo.findByEmail(email);
	}

	@Override
	public UserDtl getUserByToken(String token) {
		return repo.findByResetToken(token);
	}
	@Override
	public void updateUserResetToken(String email, String resetToken) {
		UserDtl findByEmail = repo.findByEmail(email);
		findByEmail.setResetToken(resetToken);
		repo.save(findByEmail);
	}

	@Override
	public UserDtl updateUser(UserDtl user) {
		return repo.save(user);
	}

	@Override
	public UserDtl updateUserProfile(UserDtl user, MultipartFile img) {
		// TODO Auto-generated method stub
		UserDtl dbUser = repo.findById(user.getId()).get();

		if (!img.isEmpty()) {
			dbUser.setProfileImage(img.getOriginalFilename());
		}

		if (!ObjectUtils.isEmpty(dbUser)) {

			dbUser.setName(user.getName());
			dbUser.setMobileNumber(user.getMobileNumber());
			
			dbUser = repo.save(dbUser);
		}

		try {
			if (!img.isEmpty()) {
				File saveFile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
						+ img.getOriginalFilename());

//			System.out.println(path);
				Files.copy(img.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return dbUser;
	}

	@Override
	public UserDtl saveAdmin(UserDtl user) {
		user.setRole("ROLE_ADMIN");
		user.setIsEnable(true);
		user.setAccountNonLocked(true);
		user.setFailedAttempt(0);

		String encodePassword = passwordEncode.encode(user.getPassword());
		user.setPassword(encodePassword);
		UserDtl saveUser = repo.save(user);
		return saveUser;
		
	}

	@Override
	public List<UserDtl> getUsers(String role) {
		return repo.findByRole(role);
	}
}
