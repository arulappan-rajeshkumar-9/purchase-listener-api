package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.model.entity.PropCkycDetails;

public interface CkycRepo  extends JpaRepository<PropCkycDetails, Long>{
	

}
