package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.shi.purchase.model.entity.RenewalHistory;

public interface RenewalRepo extends JpaRepository<RenewalHistory, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM renewal_history renewal where renewal.lead_id=:leadId order by 1 desc LIMIT 1")
	RenewalHistory findByAllleadId(@Param("leadId") String leadId);

	@Query(nativeQuery = true, value = "SELECT * FROM renewal_history renewal where renewal.quote_id=:quoteId order by 1 desc LIMIT 1")
	RenewalHistory findByAllQuoteId(@Param("quoteId") String quoteId);

}
