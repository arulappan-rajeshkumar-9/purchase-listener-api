package com.shi.purchase.bancs.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.NSTPEntityData;

public interface NSTPRepo extends JpaRepository<NSTPEntityData, Long> {
	// @Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_nstp where
	// is_patch_completed=:patchCompleted")

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_nstp WHERE created_date >= (CURDATE() - INTERVAL 2 DAY )")
	List<NSTPEntityData> getNSTPData(@Param("patchCompleted") String patchCompleted);
}
