package com.demopostgre.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demopostgre.demo.model.UserDtl;

@Repository
public interface UserRepo extends JpaRepository<UserDtl, Integer> {
	public UserDtl findByEmail(String email);
	//
		public List<UserDtl> findByRole(String role);
	//
		public UserDtl findByResetToken(String token);
}
