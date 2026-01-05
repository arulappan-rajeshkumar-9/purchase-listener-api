package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.CKYResponseEntity;

public interface CkycResponseRepo extends JpaRepository<CKYResponseEntity, Long> {
	
	@Query(nativeQuery = true, value = "SELECT  * FROM shi_bancs_ckyc_response where ckyc_number=:CkycNumber")	
	List< CKYResponseEntity> getCkycResponse(String CkycNumber);
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_ckyc_response WHERE create_date >=:startDate AND create_date <:endDate")
	List<CKYResponseEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
