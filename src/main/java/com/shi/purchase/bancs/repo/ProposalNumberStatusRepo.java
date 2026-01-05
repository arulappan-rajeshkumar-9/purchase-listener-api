package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.ProposalNumberStatus;

public interface ProposalNumberStatusRepo extends JpaRepository<ProposalNumberStatus, Long>{
	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_proposal_number_status where proposal_number=:proposalNumber")
	ProposalNumberStatus findByProposalNumber(@Param("proposalNumber") String proposalNumber);
	
	List<ProposalNumberStatus> findByStatusAndCollectPremiumDateBetween(@Param("status") String status, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);
	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_proposal_number_status WHERE updated_date >=:startDate AND updated_date <:endDate")
	List<ProposalNumberStatus> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
