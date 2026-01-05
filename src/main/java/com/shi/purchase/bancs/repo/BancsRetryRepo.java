package com.shi.purchase.bancs.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.shi.purchase.bancs.entity.BancsRetryEntity;

public interface BancsRetryRepo extends JpaRepository<BancsRetryEntity, Long> {

	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_retry_policy WHERE (is_retry_done='N' OR is_retry_done='I');")
	 List<BancsRetryEntity> getRetryList();
	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_retry_policy where lead_id=:LeadId")
	 List<BancsRetryEntity> getRetryList(String LeadId);
	
	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_retry_policy where lead_id=:LeadId")
	 BancsRetryEntity getRetryobj(String LeadId);
}
