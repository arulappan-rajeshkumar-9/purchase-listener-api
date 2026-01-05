package com.shi.purchase.repo;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.shi.purchase.model.entity.WhatsappAndEmailDetails;

@Repository
public interface WhatsappAndEmailDetailsRepo extends JpaRepository<WhatsappAndEmailDetails, Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM whatsapp_email_details where retry_count is not null and retry_count!='' and retry_count!='Completed' and retry_count!='Failed' limit :count")
	public List<WhatsappAndEmailDetails> findByRetryCount(int count);

	@Query(nativeQuery = true, value = "SELECT * FROM whatsapp_email_details where pol_number=:polNumber")
	public WhatsappAndEmailDetails findByPolNumber(String polNumber);

	@Modifying
	@Query(nativeQuery = true, value = "UPDATE whatsapp_email_details SET retry_count = '0' WHERE retry_count='Failed' limit :count")
	@Transactional
	void updateFailedRecordsStatus(int count);
	
	@Query(nativeQuery = true, value = "SELECT * FROM whatsapp_email_details WHERE created_date >=:startDate AND created_date <:endDate")
	List<WhatsappAndEmailDetails> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
