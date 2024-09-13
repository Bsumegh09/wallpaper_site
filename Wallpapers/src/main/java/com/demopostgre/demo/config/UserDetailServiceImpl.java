package com.demopostgre.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.demopostgre.demo.model.UserDtl;
import com.demopostgre.demo.repo.UserRepo;



public class UserDetailServiceImpl implements UserDetailsService{

	@Autowired
    private UserRepo repo;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserDtl user = repo.findByEmail(username);

		if (user == null) {
			throw new UsernameNotFoundException("USER NOT FOUND");
		}
		return new  CustomeUser(user);
		
	}

}
