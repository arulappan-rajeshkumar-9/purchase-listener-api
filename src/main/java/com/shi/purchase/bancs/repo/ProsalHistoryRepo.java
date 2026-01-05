package com.shi.purchase.bancs.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.ProsalHistoryEntity;

public interface ProsalHistoryRepo extends JpaRepository<ProsalHistoryEntity, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_prosal_request_history WHERE created_date >=:daysAgoDate")
	List<ProsalHistoryEntity> getAllLeadids(@Param("daysAgoDate") LocalDate daysAgoDate);

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_prosal_request_history WHERE lead_id=:LeadId")
	List<ProsalHistoryEntity> getAllFailedLeadids(@Param("LeadId") String LeadId);
	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_prosal_request_history WHERE created_date >=:startDate AND created_date <:endDate")
	List<ProsalHistoryEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
