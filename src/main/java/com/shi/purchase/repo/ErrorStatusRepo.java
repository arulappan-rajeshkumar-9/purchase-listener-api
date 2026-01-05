package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.shi.purchase.model.entity.ErrorStatus;

@Repository
public interface ErrorStatusRepo extends JpaRepository<ErrorStatus, Long> {
	
	@Query(nativeQuery = true, value = "SELECT * FROM error_status_log as e WHERE e.lead_id=:leadId order by 1 desc LIMIT 1")
	ErrorStatus getByLeadID(String leadId);

}
