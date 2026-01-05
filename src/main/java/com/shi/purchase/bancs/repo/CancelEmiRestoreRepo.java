package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.bancs.entity.StarEmiBancsEntity;

@Repository
public interface CancelEmiRestoreRepo extends JpaRepository<CancelEmiEntity, Long> {
	
	@Query(nativeQuery = true, value = "SELECT * FROM cancel_emi_restore WHERE original_trans_id = :transId and installment_no = :instNo limit 1")
	CancelEmiEntity findbyTransIdAndInstNo(String transId, String instNo);
	
	@Query(nativeQuery = true, value = "SELECT * FROM cancel_emi_restore WHERE request_date >=:startDate AND request_date <:endDate")
	List<CancelEmiEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
