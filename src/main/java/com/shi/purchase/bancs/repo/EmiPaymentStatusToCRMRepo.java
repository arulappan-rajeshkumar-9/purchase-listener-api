package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.EmiPaymentStatusToCRM;

public interface EmiPaymentStatusToCRMRepo extends JpaRepository<EmiPaymentStatusToCRM, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_status_to_crm WHERE trans_id=:transId")
	EmiPaymentStatusToCRM checkTransId(@Param("transId") String transId);

	@Query(nativeQuery = true, value = "Select * from installment_collection_status_to_crm where policy_no=:policyNo and trans_id=:transId and inst_no=:installmentNo and error_desc='Success' order by 1 desc")
	EmiPaymentStatusToCRM getRequest(@Param("policyNo") String policyNo, @Param("transId") String transId,
			@Param("installmentNo") String installmentNo);
	
	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_status_to_crm WHERE req_date >=:startDate AND req_date <:endDate")
	List<EmiPaymentStatusToCRM> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
