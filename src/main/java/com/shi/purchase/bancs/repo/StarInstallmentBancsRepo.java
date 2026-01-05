package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.StarEmiBancsEntity;

public interface StarInstallmentBancsRepo extends JpaRepository<StarEmiBancsEntity, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_bancs WHERE mandate_id = :mandateId and status='Mandate Sent Successfully' limit 1")
	Optional<StarEmiBancsEntity> findByMandateId(@Param("mandateId") String mandateId);
	
	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_bancs WHERE retry='Y' limit :count")
	List<StarEmiBancsEntity> findByRetryY(int count);
	
	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_bancs WHERE status=:status and mandate_res_date < (now() - INTERVAL 6 HOUR) limit :count")
	List<StarEmiBancsEntity> findByStatus(String status,int count);
	
	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_bancs WHERE request_date >=:startDate AND request_date <:endDate")
	List<StarEmiBancsEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
