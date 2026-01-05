package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.shi.purchase.model.entity.PaymentRequestURLGenerate;

public interface PaymentRequestRepo extends JpaRepository<PaymentRequestURLGenerate, Long> {
	@Query(nativeQuery =true,value = "SELECT * FROM payment_request_det where proposal_number=:proposalNumber order by 1 desc LIMIT 1")
	PaymentRequestURLGenerate getproposalNumber(String proposalNumber);

	@Query(nativeQuery =true,value = "SELECT * FROM payment_request_det where quote_id=:quoteId order by 1 desc LIMIT 1")
	PaymentRequestURLGenerate getquoteId(String quoteId); // There is not used by Arun

}
