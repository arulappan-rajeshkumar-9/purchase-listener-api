package com.shi.purchase.repo;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.shi.purchase.model.entity.PaymentHistory;

public interface PaymentRepo extends JpaRepository<PaymentHistory, Long> {
	@Query(nativeQuery = true, value = "SELECT * FROM payment_history_log payment where payment.err_description='Payment Details Captured' and payment.quote_id=:quoteId")
	PaymentHistory findByquoteId(@Param("quoteId") String quoteId);

	@Query(nativeQuery = true, value = "SELECT * FROM payment_history_log payment where payment.quote_id=:quoteId order by 1 asc LIMIT 1")
	PaymentHistory findByquoteIdAll(@Param("quoteId") String quoteId);

	@Query(nativeQuery = true, value = "SELECT * FROM payment_history_log payment where payment.err_description!='Payment Details Captured' and payment.err_description!='DUPLICATE TRANSACTION DETAILS FOUND.' and payment.kafka_retry=:kafkaRetry and payment.kafka_retry_status=:status")
	List<PaymentHistory> findAllBykafkaRetryAndKafkaRetryStatus(String kafkaRetry, String status);

	@Query(nativeQuery = true, value = "SELECT * FROM payment_history_log WHERE requested_date >=:startDate AND requested_date <:endDate")
	List<PaymentHistory> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
