package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.CollectPremiumEntity;

public interface CollectPremiunRepo extends JpaRepository<CollectPremiumEntity, Long> {
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_collect_premium WHERE lead_id = :leadId")

	CollectPremiumEntity getbyLeadid(@Param("leadId") String leadId);
	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_collect_premium WHERE lead_id = :leadId")

	List <CollectPremiumEntity> getbyAllLeadid(@Param("leadId") String leadId);

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_collect_premium WHERE quote_id = :quoteId")
	CollectPremiumEntity getbyQuoteId(@Param("quoteId") String quoteId);
	
	List<CollectPremiumEntity> findByLeadIdIn(List<String> leadId);
	
	List<CollectPremiumEntity> findByUpdateDateBetween(@Param("fromDate") Date fromDate, @Param("toDate") Date toDate);
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_collect_premium WHERE created_date >=:startDate AND created_date <:endDate")
	List<CollectPremiumEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
