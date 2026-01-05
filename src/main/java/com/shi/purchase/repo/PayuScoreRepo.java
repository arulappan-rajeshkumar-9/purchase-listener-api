package com.shi.purchase.repo;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.shi.purchase.model.entity.PayuScoreApiEntity;

public interface PayuScoreRepo extends JpaRepository<PayuScoreApiEntity, Long> {
	
	@Modifying
	@Query(value = "update payuscore_history set affluence_index=:affluence_index,engagement_bucket=:engagement_bucket,gi_propensity_tier=:gi_propensity_tier,response_payload=:response_payload,updated_date=now() where req_id=:req_id ", nativeQuery = true)
	@Transactional
	void updateResponse(@Param("affluence_index") int affluence_index,@Param("engagement_bucket") int engagement_bucket,@Param("gi_propensity_tier") int gi_propensity_tier,@Param("response_payload") String response_payload, @Param("req_id") Long req_id);
	
	@Modifying
	@Query(value = "update payuscore_history set response_payload=:response_payload,updated_date=now() where req_id=:req_id ", nativeQuery = true)
	@Transactional
	void updateResponse(@Param("response_payload") String response_payload, @Param("req_id") Long req_id);
	

}
