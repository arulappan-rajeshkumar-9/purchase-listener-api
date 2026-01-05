package com.shi.purchase.repo;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;

public interface PayURLRepo extends JpaRepository<PaymentRequestURLGenerate, Long> {

	PaymentRequestURLGenerate findByquoteId(String quoteId);

	@Query(nativeQuery = true, value = "SELECT * FROM payment_request_det WHERE proposal_number=:proposalNumber order by 1 desc LIMIT 1")
	public PaymentRequestURLGenerate getAllquoteId(String proposalNumber);

	@Query(nativeQuery = true, value = "SELECT * FROM payment_request_det payment where payment.lead_id=:leadId and payment.source_system=:sourceSystem order by 1 desc LIMIT 1")
	PaymentRequestURLGenerate findByAllleadId(String leadId, String sourceSystem);

	@Query(nativeQuery = true, value = "SELECT * FROM payment_request_det payment where payment.quote_id=:quoteId order by 1 desc LIMIT 1")
	PaymentRequestURLGenerate findByAllquoteId(@Param("quoteId") String quoteId);

	@Query(nativeQuery = true, value = "SELECT * FROM payment_request_det payment where payment.lead_id=:leadId and source_system='STAR_RENEWAL' order by 1 desc LIMIT 1")
	PaymentRequestURLGenerate findByAllleadIdRenewal(@Param("leadId") String leadId);
	
	@Query(nativeQuery = true, value = "SELECT * FROM payment_request_det WHERE requested_date >=:startDate AND requested_date <:endDate")
	List<PaymentRequestURLGenerate> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);
}
