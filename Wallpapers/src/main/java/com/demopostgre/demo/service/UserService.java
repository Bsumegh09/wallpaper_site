package com.demopostgre.demo.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.demopostgre.demo.model.UserDtl;


public interface UserService {
	public UserDtl saveUser(UserDtl user);

	public UserDtl getUserByEmail(String email);

	public List<UserDtl> getUsers(String role);

	public void updateUserResetToken(String email, String resetToken);
//	
	public UserDtl getUserByToken(String token);
//	
	public UserDtl updateUser(UserDtl user);

	
	public UserDtl updateUserProfile(UserDtl user,MultipartFile img);
	
	public UserDtl saveAdmin(UserDtl user);
}
