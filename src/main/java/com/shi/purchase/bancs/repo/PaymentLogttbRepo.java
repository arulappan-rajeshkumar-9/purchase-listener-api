package com.shi.purchase.bancs.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.PaymentLogttbEntity;

public interface PaymentLogttbRepo extends JpaRepository<PaymentLogttbEntity, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_payment_receipt_ttb where lead_id=:leadId")
	List<PaymentLogttbEntity> getAllLead(@Param("leadId") String leadId);
	
	
	
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_payment_receipt_ttb WHERE created_date >=:daysAgoDate")
	List<PaymentLogttbEntity> getdateWiseLeadId(@Param("daysAgoDate") LocalDate daysAgoDate);
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_payment_receipt_ttb WHERE  cast(created_date as date) >=:startDate and cast(created_date as date) <=:todate")
	List<PaymentLogttbEntity> getDaysBetween(@Param("startDate") LocalDate startDate, @Param("todate") LocalDate endDate);
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_payment_receipt_ttb WHERE json_extract(client_request , '$.productCode') = 'HSSSSTD1' and cast(created_date as date) >=:startDate and cast(created_date as date) <=:endDate")
	List<PaymentLogttbEntity> getAllBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_payment_receipt_ttb WHERE json_extract(client_request , '$.productCode') = 'HSSSSTD1' AND json_extract(client_request, '$.divnCode')=:divisionCode AND cast(created_date as date) >=:startDate AND cast(created_date as date) <=:endDate")
	List<PaymentLogttbEntity> getAllBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, String divisionCode);
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_payment_receipt_ttb WHERE created_date >=:startDate AND created_date <:endDate")
	List<PaymentLogttbEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
