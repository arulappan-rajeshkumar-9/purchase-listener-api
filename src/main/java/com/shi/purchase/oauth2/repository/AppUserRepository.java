package com.shi.purchase.oauth2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.oauth2.entity.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, String> {

	@Query(nativeQuery = true, value = "SELECT * FROM app_user where username=:username")
	Optional<AppUser> findByUserName(@Param("username") String username);
}
