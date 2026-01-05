package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.model.entity.ProposalRiskScoreEntity;

public interface ProposalRiskScoreEntityRepo extends JpaRepository<ProposalRiskScoreEntity, Long>{
	
	@Query(nativeQuery = true, value = "SELECT * FROM proposalriskscore WHERE lead_id=:leadId AND endpoint_status='FAIL'")
	ProposalRiskScoreEntity getProsalbyPolicyNo(@Param("leadId") String leadId);
	
	@Query(nativeQuery = true , value = "SELECT * FROM proposalriskscore WHERE created_date >= DATE_SUB(CURDATE(), INTERVAL :noOfDays DAY) AND endpoint_status = 'SUCCESS'")
	List<ProposalRiskScoreEntity> getOrdersFromLast1Days(@Param("noOfDays") String noOfDays);
	
	@Query(nativeQuery = true, value = "SELECT * FROM proposalriskscore WHERE created_date >=:startDate AND created_date <:endDate")
	List<ProposalRiskScoreEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
