package com.shi.purchase.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.model.entity.KafkaRetryMaster;


public interface KafkaRetryMasterRepo extends JpaRepository<KafkaRetryMaster, Long> {

	List<KafkaRetryMaster> findAllByerrDescLike(String errDesc);
	
//	public KafkaRetryMaster findAllByerrDesc(String errDesc);

}
