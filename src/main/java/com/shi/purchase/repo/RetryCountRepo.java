package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.shi.purchase.model.entity.RetryCountInfo;

@Repository
public interface RetryCountRepo extends JpaRepository<RetryCountInfo, Long>{

	@Query(nativeQuery = true, value = "SELECT * FROM retry_count_info as e WHERE e.batch_name=:batch and status='1'")
	RetryCountInfo findByBatch(String batch);
	
}
