package com.shi.purchase.repo;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.shi.purchase.model.entity.ProposalHistory;

public interface ProposalRepo extends JpaRepository<ProposalHistory, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log as e WHERE e.prop_number=:proposalNumber and e.source_system=:sourceSystem order by 1 desc LIMIT 1")
	public ProposalHistory findAllProposalNumber(String proposalNumber, String sourceSystem);

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log as e WHERE e.err_description='NSTP Flow Initiated' and e.nstp_status='pending' ")
	List<ProposalHistory> findByProposalHistories();

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log as e WHERE e.prop_number=:proposalNumber order by 1 desc LIMIT 1")
	public ProposalHistory getquoteId(String proposalNumber);

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log as e WHERE e.lead_id=:leadId order by 1 desc LIMIT 1")
	public ProposalHistory findAllleadId(String leadId);

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log as e WHERE e.lead_id=:leadId and e.source_system=:sourceSystem order by 1 desc LIMIT 1")
	public ProposalHistory findAllleadIdRenewal(String leadId, String sourceSystem);

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log as e WHERE e.kafka_retry='Y' and (e.err_description not like '%Proposal created%' and e.err_description not like '%NSTP%') order by 1 limit :count")
	List<ProposalHistory> findByProposalRetry(int count);

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log as e WHERE e.eligibility_retry='Y' order by 1 limit :count")
	List<ProposalHistory> findByEligibilityRetry(int count);

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log  WHERE (pol_number='' or pol_number is null) and prop_number is not null and source_system in('STAR_PURCHASE','STAR_VENDOR_PURCHASE') and requested_date >= CURDATE() - INTERVAL 7 DAY  AND requested_date < CURDATE() order by 1 asc")
	List<ProposalHistory> findByPolicyNotUpdatedRecords();

	@Modifying
	@Query(value = "update proposal_history_log set pol_number=:polnum where id=:reqid ", nativeQuery = true)
	@Transactional
	void updatepolicyResponse(@Param("polnum") String polnum, @Param("reqid") Long reqid);

	@Query(nativeQuery = true, value = "SELECT * FROM proposal_history_log WHERE requested_date >=:startDate AND requested_date <:endDate")
	List<ProposalHistory> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
