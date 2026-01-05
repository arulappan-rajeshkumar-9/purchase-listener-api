/**
 * 
 */
package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.shi.purchase.renewal.pojo.CRMRenewalBaNCSVO;

import java.time.LocalDateTime;
import java.util.List;


/**
 * @author suman.raju
 *
 */

@Repository
public interface CRMRenewalBaNCSRepo extends JpaRepository<CRMRenewalBaNCSVO, Long>{

	@Query(nativeQuery = true, value = "SELECT * FROM shi_crm_renewal_bancs WHERE id = :renewalId")
	CRMRenewalBaNCSVO getRenewalRequest(Long renewalId);
	
	@Query(nativeQuery = true ,value = "select * from shi_crm_renewal_bancs where complete_retry = :retry")
	List<CRMRenewalBaNCSVO> findByCompleteRetry(String retry);
	
	@Query(nativeQuery = true , value = "select * form shi_crm_renewal_bancs where partial_retry = :retry")
	List<CRMRenewalBaNCSVO> findByPartialRetry(String retry);
	
	@Query(nativeQuery = true , value = "select * from shi_crm_renewal_bancs where source_system like '%STAR_RENEWAL%' and current_policy_number is null and api_message not like '%Retry done%'  order by 1 desc")
	List<CRMRenewalBaNCSVO> getAllRenewalId();
	
	@Query(nativeQuery = true , value = "select * from shi_crm_renewal_bancs where api_message is null")
	List<CRMRenewalBaNCSVO> getAllFailedCases();
	
	@Query(nativeQuery = true, value="select * from shi_crm_renewal_bancs WHERE created_time >=:startDate AND created_time <:endDate")
	List<CRMRenewalBaNCSVO> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

}

