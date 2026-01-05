package com.shi.purchase.bancs.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.IssuePolicyEntity;

public interface IsuePolicyRepo extends JpaRepository<IssuePolicyEntity, Long> {
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_policy_issue_policy where lead_id=:LeadId")
	List<IssuePolicyEntity> getListOfLeadId(@Param("LeadId") String LeadId);
}
