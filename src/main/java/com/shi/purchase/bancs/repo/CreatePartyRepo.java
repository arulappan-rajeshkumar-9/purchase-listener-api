package com.shi.purchase.bancs.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.CreatParyEntity;

public interface CreatePartyRepo extends JpaRepository<CreatParyEntity, Long> {
	@Query(nativeQuery =true,value = "SELECT * FROM shi_bancs_partydetails where lead_id=:LeadId ")
	CreatParyEntity getdataByLeadId(@Param("LeadId") String LeadId );
	
	@Query(nativeQuery = true, value="SELECT * FROM shi_bancs_partydetails WHERE created_date >=:startDate AND created_date <:endDate")
	List<CreatParyEntity> findByBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
