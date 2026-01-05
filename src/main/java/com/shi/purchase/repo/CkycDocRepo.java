package com.shi.purchase.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.shi.purchase.model.entity.PropCkycDocDetails;

public interface CkycDocRepo  extends JpaRepository<PropCkycDocDetails, Long>{
	
	@Query(nativeQuery =true,value = "SELECT * FROM proposer_ckyc_doc_details as e WHERE e.ckyc_ref_id=:ckycRefId")
	List<PropCkycDocDetails> findAllByCkycRefId(@Param("ckycRefId") Long ckycRefId);
}
