package com.shi.purchase.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.model.document.DocumentDetails;

public interface DocumentRepo extends JpaRepository<DocumentDetails, Long> {

	@Query(nativeQuery =true,value = "SELECT * FROM document_details as e WHERE e.prop_req_id=:propId")
	List<DocumentDetails> findAllBypropId(@Param("propId") String propId);

}
