package com.shi.purchase.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.model.entity.ProposalHistory;

public interface ApprovalRepo extends JpaRepository<ApprovalHistory, Long> {

	List<ApprovalHistory> findAllByisNstpAndNstpStatus(String isNstp, String status);

	List<ApprovalHistory> findAllBykafkaRetryAndKafkaRetryStatus(String kafkaRetry, String status);

	@Query(nativeQuery = true, value = "SELECT * FROM approval_history_log as e WHERE e.prop_number=:propnumber and e.is_nstp='Y' and e.nstp_status='Pending'")
	ApprovalHistory findBypropnumber(@Param("propnumber") String proposarNumber);

	@Query(nativeQuery = true, value = "SELECT * FROM approval_history_log as e WHERE e.prop_number=:propnumber and e.is_nstp='Y' and e.nstp_status='NSTP'")
	ApprovalHistory findBypropnumberSmart(@Param("propnumber") String proposarNumber);

	@Query(nativeQuery = true, value = "SELECT * FROM approval_history_log as e WHERE e.lead_id=:leadId order by 1 desc LIMIT 1")
	public ApprovalHistory findAllleadId(String leadId);

	@Query(nativeQuery = true, value = "SELECT * FROM  approval_history_log  where is_nstp='Y' and nstp_status='Pending' and requested_date >= (CURDATE() - INTERVAL 2 DAY )")
	List<ApprovalHistory> findAllByisNstpAndNstpStatusLastTwoDays();

	@Query(nativeQuery = true, value = "SELECT * FROM approval_history_log where err_description in('Proposal approved successfully ......','Online Conversion') and whats_app_status is null and requested_date >= (CURDATE() - INTERVAL 1 DAY ) order by 1 asc")
	List<ApprovalHistory> findAllApprovedList();

	@Query(nativeQuery = true, value = "SELECT a.aproval_reqid,a.polnumber,a.appr_polsysid,b.mobile_no,b.mail_id FROM approval_history_log a inner join proposal_history_log b on  a.prop_number=b.prop_number where  a.err_description in('Proposal approved successfully ......','Online Conversion') and polnumber=:p order by 1 desc limit 1")
	String getPolicyDet(@Param("p") String policyNo);

	@Modifying
	@Query(value = "Update approval_history_log set whats_app_request=:request where aproval_reqid=:apprid", nativeQuery = true)
	@Transactional
	void updateRequst(@Param("request") String request, @Param("apprid") Long apprid);

	@Modifying
	@Query(value = "Update approval_history_log set whats_app_status=:whatsappstatus,whats_app_status_id=:statusid where aproval_reqid=:apprid", nativeQuery = true)
	@Transactional
	void updateProposalStatus(@Param("whatsappstatus") String whatsappstatus, @Param("statusid") Long statusid,
			@Param("apprid") Long apprid);

	@Modifying
	@Query(value = "Update approval_history_log set whats_app_status=:whatsappstatus where aproval_reqid=:apprid", nativeQuery = true)
	@Transactional
	void updateProposalEmailStatus(@Param("whatsappstatus") String whatsappstatus, @Param("apprid") Long apprid);

	@Modifying
	@Query(value = "update approval_history_log set receive_frontent_res=:respone where aproval_reqid=:apprId ", nativeQuery = true)
	@Transactional
	void updateResponse(@Param("respone") String respone, @Param("apprId") Long apprId);
	
	@Query(nativeQuery = true, value = "SELECT * FROM approval_history_log WHERE requested_date >=:startDate AND requested_date <:endDate")
	List<ApprovalHistory> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
