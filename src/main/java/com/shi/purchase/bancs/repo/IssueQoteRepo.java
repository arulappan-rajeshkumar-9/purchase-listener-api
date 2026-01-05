package com.shi.purchase.bancs.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.bancs.entity.IssueQuutoEntity;

public interface IssueQoteRepo extends JpaRepository<IssueQuutoEntity, Long> {
	@Query(nativeQuery = true, value = "SELECT * FROM shi_bancs_policy_issue_quote where lead_id=:LeadId")
	List<IssueQuutoEntity> getissqeQuoteLeadId(@Param("LeadId") String LeadId);

}
