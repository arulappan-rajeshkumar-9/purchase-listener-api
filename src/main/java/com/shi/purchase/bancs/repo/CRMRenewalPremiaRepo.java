/**
 * 
 */
package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.shi.purchase.renewal.pojo.CRMRenewalPremiaVO;



/**
 * @author suman.raju
 *
 */

@Repository
public interface CRMRenewalPremiaRepo extends JpaRepository<CRMRenewalPremiaVO, Long>{

	@Query(nativeQuery = true, value = "SELECT * FROM shi_crm_renewal_premia WHERE proposal_number = :proposalNumber and payment_status = 'PAYMENT_RES' and payment_message like '%Payment Details Captured%'")
	CRMRenewalPremiaVO getPolicyByProposalNumber(String proposalNumber);

	@Query(nativeQuery = true, value = "SELECT * FROM shi_crm_renewal_premia WHERE id = :renewalId")
	CRMRenewalPremiaVO getRenewalRequest(Long renewalId);

	@Query(nativeQuery = true ,value = "select * from shi_crm_renewal_premia where flag = :flag")
	List<CRMRenewalPremiaVO> findByFlag(String flag);
	
	@Query(nativeQuery = true, value="select * from shi_crm_renewal_premia WHERE created_time >=:startDate AND created_time <:endDate")
	List<CRMRenewalPremiaVO> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

}

