package com.shi.purchase.bancs.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;

@Repository
public interface GenerateProposalRepo extends JpaRepository<GenerateProposalEntity, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_generate_proposal where lead_id=:LeadId ")
	GenerateProposalEntity getProsalObject(@Param("LeadId") String LeadId);

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_generate_proposal where proposal_number=:proposalNumber ")
	GenerateProposalEntity getProsalbyPolicyNo(@Param("proposalNumber") String proposalNumber);

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_generate_proposal where proposer_code=:proposerCode")
	ArrayList<GenerateProposalEntity> getProsalObjectPartyId(@Param("proposerCode") String proposerCode);
	//checking policy is converted or not....
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_generate_proposal WHERE created_date>=:startDate AND created_date<=:todate AND COALESCE(policy_number, '') = '';")
	List<GenerateProposalEntity> getDaysBetween(@Param("startDate") LocalDate startDate, @Param("todate") LocalDate endDate);

	List<GenerateProposalEntity> findByProposalNumberIsNotNullAndSourceSystemNotAndLeadIdIn(@Param("sourceSystem") String sourceSystem, List<String> leadIds);
	
	List<GenerateProposalEntity> findBySourceSystemAndLeadIdIn(@Param("sourceSystem") String sourceSystem, List<String> leadIds);
	
	List<GenerateProposalEntity> findByUpdateDateBetweenAndSourceSystem(@Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("sourceSystem") String sourceSystem);
	
	List<GenerateProposalEntity> findByLeadIdIn(List<String> leadIds);
	
	@Query(nativeQuery = true, value="select * from shi_bancs_generate_proposal where lead_id in("
			+ "SELECT distinct(lead_id) FROM shi_bancs_payment_receipt_ttb WHERE "
			+ "json_extract(client_request , '$.productCode') = 'HSSSSTD1'"
			+ "and cast(created_date as date) >=:startDate and cast(created_date as date) <=:endDate)")
	List<GenerateProposalEntity> findByLeadList(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
	
	@Query(nativeQuery = true, value="select * from shi_bancs_generate_proposal where lead_id in("
			+ "SELECT distinct(lead_id) FROM shi_bancs_payment_receipt_ttb WHERE "
			+ "json_extract(client_request , '$.productCode') = 'HSSSSTD1'"
			+ "and json_extract(client_request, '$.divnCode')=:divisionCode "
			+ "and cast(created_date as date) >=:startDate and cast(created_date as date) <=:endDate)")
	List<GenerateProposalEntity> findByLeadList(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, String divisionCode);

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_generate_proposal WHERE update_date >=:startDate AND update_date <:endDate")
	List<GenerateProposalEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
