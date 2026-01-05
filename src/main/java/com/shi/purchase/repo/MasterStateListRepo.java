package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.shi.purchase.model.entity.MasterStateList;

public interface MasterStateListRepo extends JpaRepository<MasterStateList, Long>{
	
	
	@Query(nativeQuery =true,value = "SELECT * FROM state_list where state_name=:stateName And is_active = 'TRUE' LIMIT 1")
	MasterStateList getStateName(String stateName);

}
