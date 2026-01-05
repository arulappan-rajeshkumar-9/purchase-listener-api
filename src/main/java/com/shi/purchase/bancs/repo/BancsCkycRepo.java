package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.BancsCkycDetails;

public interface BancsCkycRepo extends JpaRepository<BancsCkycDetails, Long> {
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_ckyc_details WHERE created_date >=:startDate AND created_date <:endDate")
	List<BancsCkycDetails> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
