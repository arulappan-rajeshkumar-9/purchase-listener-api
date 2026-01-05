package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.shi.purchase.model.entity.PaymentRecipt;

public interface PaymentReciptRepo extends JpaRepository<PaymentRecipt, Long> {

	@Query(nativeQuery =true,value = "SELECT * FROM payment_recipt payment where payment.quote_id=:quoteId order by 1 desc LIMIT 1")
	PaymentRecipt findByquoteIdAll(@Param("quoteId") String quoteId);
	
	@Query(nativeQuery =true,value = "SELECT * FROM payment_recipt WHERE quote_id=:quoteId order by 1 desc LIMIT 1")
	public PaymentRecipt getAllquoteId(String quoteId);

	@Query(nativeQuery =true,value = "SELECT * FROM payment_recipt WHERE tran_id=:transId order by 1 desc LIMIT 1")
	public PaymentRecipt getfindTransId(String transId);


}
