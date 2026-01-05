package com.shi.purchase.bancs.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.StarEmiBancsStatus;

public interface StarEmiBancsStatusRepo extends JpaRepository<StarEmiBancsStatus,Long> {

	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_bancs_status WHERE trans_id=:transId")
	StarEmiBancsStatus checkTransactionIsPresent(@Param("transId") String transId);
	
//	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_bancs_status WHERE req_id=:req_id limit 1")
//	StarEmiBancsStatus getByReqId(@Param("id") Long req_id);

	@Query(nativeQuery = true, value = "SELECT * FROM installment_collection_bancs_status WHERE mandate_id = :mandateId and status='Success' limit 1")
	Optional<StarEmiBancsStatus> findByMandateId(@Param("mandateId") String mandateId);
}
