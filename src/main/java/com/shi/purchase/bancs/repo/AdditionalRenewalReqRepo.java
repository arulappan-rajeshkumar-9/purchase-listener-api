package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.shi.purchase.renewal.pojo.AdditionalRenewalReq;


@Repository
public interface AdditionalRenewalReqRepo extends JpaRepository<AdditionalRenewalReq, Long> {

	@Query(nativeQuery = true, value = "select * from shi_crm_renewal_additional_info where update_renewal_quotedetail_req is not null and proposal_number =:proposalNumber order by 1 desc limit 1")
	AdditionalRenewalReq getReqByProposalNumber(@Param("proposalNumber") String proposalNumber);
}
