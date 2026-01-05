package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.PaymentEntity;

public interface BancsPaymentRepo extends JpaRepository<PaymentEntity, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_payment_receipt_mtb WHERE quote_id = :quoteId")

	PaymentEntity getQuoteId(@Param("quoteId") String quoteId);
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_payment_receipt_mtb WHERE created_date >=:startDate AND created_date <:endDate")
	List<PaymentEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
