package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.PaymentQuoteValidationEntity;

public interface PaymetQuoteDetailsRepo  extends JpaRepository<PaymentQuoteValidationEntity, Long> {
	@Query(nativeQuery =true,value = "SELECT * FROM shi_bancs_payment_quote_id_details where quote_id=:QuoteId ")
	PaymentQuoteValidationEntity getQuoteDetails(@Param("QuoteId") String QuoteId );
}
