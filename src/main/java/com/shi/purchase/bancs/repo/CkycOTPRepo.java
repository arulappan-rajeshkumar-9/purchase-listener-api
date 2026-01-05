package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.CkycOtpEntity;

public interface CkycOTPRepo extends JpaRepository<CkycOtpEntity, Long>{
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_ckyc_otp WHERE create_date >=:startDate AND create_date <:endDate")
	List<CkycOtpEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

}
